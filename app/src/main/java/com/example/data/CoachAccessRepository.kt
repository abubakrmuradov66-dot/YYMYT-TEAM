package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

object CoachAccessConstants {
    const val PRIMARY_COACH_EMAIL = "abubakr.muradov66@gmail.com"
    const val COLLECTION_COACH_CONFIG = "coach_config"
    const val DOC_ACCESS = "access"
    const val MAX_COACHES = 2L
    val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
}

@Keep
@IgnoreExtraProperties
data class CoachAccessConfig(
    @DocumentId val id: String = "",
    val primaryCoachEmail: String = CoachAccessConstants.PRIMARY_COACH_EMAIL,
    val secondCoachEmail: String = "",
    val maxCoaches: Long = CoachAccessConstants.MAX_COACHES,
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface CoachVerificationResult {
    data class Authorized(
        val email: String,
        val slotNumber: Int,
        val isPrimary: Boolean,
        val config: CoachAccessConfig
    ) : CoachVerificationResult

    data class Denied(val email: String, val reason: String) : CoachVerificationResult
    data class Error(val message: String) : CoachVerificationResult
}

class CoachAccessRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Требуется вход через Google аккаунт.")
    }

    fun observeCoachAccess(userId: String): Flow<CoachAccessConfig?> = flow {
        if (userId.isBlank() || auth.currentUser?.uid != userId) {
            emit(null)
            return@flow
        }
        val path = "${CoachAccessConstants.COLLECTION_COACH_CONFIG}/${CoachAccessConstants.DOC_ACCESS}"
        emitAll(
            db.collection(CoachAccessConstants.COLLECTION_COACH_CONFIG)
                .document(CoachAccessConstants.DOC_ACCESS)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            CoachAccessConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun verifyAndBootstrapCoachAccess(): CoachVerificationResult {
        val docPath = "${CoachAccessConstants.COLLECTION_COACH_CONFIG}/${CoachAccessConstants.DOC_ACCESS}"
        val user = auth.currentUser
            ?: return CoachVerificationResult.Denied("", "Сначала выполните вход через Google.")
        val email = user.email?.trim()?.lowercase().orEmpty()
        if (email.isBlank() || !user.isEmailVerified) {
            return CoachVerificationResult.Denied(
                email = email,
                reason = "Email Google-аккаунта не подтверждён."
            )
        }

        return try {
            val docRef = db.collection(CoachAccessConstants.COLLECTION_COACH_CONFIG)
                .document(CoachAccessConstants.DOC_ACCESS)
            val snapshot = docRef.get().await()

            if (!snapshot.exists()) {
                if (email == CoachAccessConstants.PRIMARY_COACH_EMAIL) {
                    val payload = mapOf(
                        "primaryCoachEmail" to CoachAccessConstants.PRIMARY_COACH_EMAIL,
                        "secondCoachEmail" to "",
                        "maxCoaches" to CoachAccessConstants.MAX_COACHES,
                        "updatedByUid" to user.uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(payload).await()
                    val config = CoachAccessConfig(
                        id = CoachAccessConstants.DOC_ACCESS,
                        primaryCoachEmail = CoachAccessConstants.PRIMARY_COACH_EMAIL,
                        secondCoachEmail = "",
                        maxCoaches = CoachAccessConstants.MAX_COACHES,
                        updatedByUid = user.uid
                    )
                    CoachVerificationResult.Authorized(
                        email = email,
                        slotNumber = 1,
                        isPrimary = true,
                        config = config
                    )
                } else {
                    CoachVerificationResult.Denied(
                        email = email,
                        reason = "Доступ запрещён: аккаунт $email не добавлен главным тренером."
                    )
                }
            } else {
                val config = snapshot.toObject(
                    CoachAccessConfig::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: CoachAccessConfig()

                val primaryLower = config.primaryCoachEmail.trim().lowercase()
                val secondLower = config.secondCoachEmail.trim().lowercase()

                when {
                    email == primaryLower -> CoachVerificationResult.Authorized(
                        email = email,
                        slotNumber = 1,
                        isPrimary = true,
                        config = config
                    )
                    secondLower.isNotBlank() && email == secondLower -> CoachVerificationResult.Authorized(
                        email = email,
                        slotNumber = 2,
                        isPrimary = false,
                        config = config
                    )
                    else -> CoachVerificationResult.Denied(
                        email = email,
                        reason = "Доступ запрещён: аккаунт $email не входит в список 2 тренеров клуба YMYT."
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.GET, docPath)
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                CoachVerificationResult.Denied(
                    email = email,
                    reason = "Доступ запрещён: аккаунт $email не входит в список 2 тренеров клуба YMYT."
                )
            } else {
                CoachVerificationResult.Error(
                    "Не удалось проверить права тренера. Проверьте интернет и попробуйте снова."
                )
            }
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            CoachVerificationResult.Error(e.localizedMessage ?: "Ошибка проверки доступа тренера")
        }
    }

    suspend fun updateSecondCoachEmail(newEmail: String): Result<Unit> {
        val docPath = "${CoachAccessConstants.COLLECTION_COACH_CONFIG}/${CoachAccessConstants.DOC_ACCESS}"
        return try {
            val uid = requireUserId()
            val callerEmail = auth.currentUser?.email?.trim()?.lowercase().orEmpty()
            require(callerEmail == CoachAccessConstants.PRIMARY_COACH_EMAIL) {
                "Только главный тренер может назначать второго тренера."
            }

            val normalized = newEmail.trim().lowercase()
            require(normalized.length <= 120) { "Email слишком длинный" }
            require(normalized != CoachAccessConstants.PRIMARY_COACH_EMAIL) {
                "Этот аккаунт уже является главным тренером (слот 1)."
            }
            if (normalized.isNotEmpty()) {
                require(CoachAccessConstants.EMAIL_REGEX.matches(normalized)) {
                    "Введите корректный Google email (например: coach2@gmail.com)"
                }
            }

            val docRef = db.collection(CoachAccessConstants.COLLECTION_COACH_CONFIG)
                .document(CoachAccessConstants.DOC_ACCESS)
            val existingSnap = docRef.get().await()
            if (!existingSnap.exists()) {
                docRef.set(
                    mapOf(
                        "primaryCoachEmail" to CoachAccessConstants.PRIMARY_COACH_EMAIL,
                        "secondCoachEmail" to normalized,
                        "maxCoaches" to CoachAccessConstants.MAX_COACHES,
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "secondCoachEmail" to normalized,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
