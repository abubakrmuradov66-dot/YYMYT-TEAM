package com.example.util

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Firebase email/password authentication for trainer accounts.
 *
 * New sign-ups are always assigned the `pending` role. Promotion to `trainer`
 * must be performed by a trusted administrator/backend, never by this client.
 */
class AuthManager(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    sealed class AuthResultStatus {
        data object Success : AuthResultStatus()
        data object EmailNotVerified : AuthResultStatus()
        data object NotATrainer : AuthResultStatus()
        data class Failure(val message: String?) : AuthResultStatus()
    }

    fun signUpTrainer(
        email: String,
        password: String,
        name: String,
        callback: (Boolean, String?) -> Unit
    ) {
        val normalizedEmail = email.trim()
        val normalizedName = name.trim()

        if (normalizedEmail.isBlank() || password.isBlank() || normalizedName.isBlank()) {
            callback(false, "Имя, email и пароль обязательны.")
            return
        }

        auth.createUserWithEmailAndPassword(normalizedEmail, password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    callback(false, "Firebase не вернул созданного пользователя.")
                    return@addOnSuccessListener
                }

                val profile = mapOf(
                    "name" to normalizedName,
                    "email" to normalizedEmail,
                    "role" to "pending"
                )

                firestore.collection("users")
                    .document(user.uid)
                    .set(profile)
                    .addOnSuccessListener {
                        user.sendEmailVerification()
                            .addOnSuccessListener {
                                auth.signOut()
                                callback(true, "Аккаунт создан. Проверьте почту и подтвердите адрес.")
                            }
                            .addOnFailureListener { error ->
                                auth.signOut()
                                callback(
                                    false,
                                    error.localizedMessage ?: "Не удалось отправить письмо для подтверждения email."
                                )
                            }
                    }
                    .addOnFailureListener { error ->
                        auth.signOut()
                        callback(
                            false,
                            error.localizedMessage ?: "Не удалось сохранить профиль пользователя."
                        )
                    }
            }
            .addOnFailureListener { error ->
                callback(false, error.localizedMessage ?: "Не удалось создать аккаунт.")
            }
    }

    fun signInTrainer(
        email: String,
        password: String,
        callback: (AuthResultStatus) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val signedInUser = result.user
                if (signedInUser == null) {
                    auth.signOut()
                    callback(AuthResultStatus.Failure("Firebase не вернул пользователя."))
                    return@addOnSuccessListener
                }

                signedInUser.reload()
                    .addOnSuccessListener {
                        val refreshedUser = auth.currentUser
                        if (refreshedUser == null) {
                            callback(AuthResultStatus.Failure("Сессия пользователя завершилась."))
                            return@addOnSuccessListener
                        }

                        if (!refreshedUser.isEmailVerified) {
                            auth.signOut()
                            callback(AuthResultStatus.EmailNotVerified)
                            return@addOnSuccessListener
                        }

                        firestore.collection("users")
                            .document(refreshedUser.uid)
                            .get()
                            .addOnSuccessListener { snapshot ->
                                if (snapshot.getString("role") == "trainer") {
                                    callback(AuthResultStatus.Success)
                                } else {
                                    auth.signOut()
                                    callback(AuthResultStatus.NotATrainer)
                                }
                            }
                            .addOnFailureListener { error ->
                                auth.signOut()
                                callback(
                                    AuthResultStatus.Failure(
                                        error.localizedMessage ?: "Не удалось проверить роль пользователя."
                                    )
                                )
                            }
                    }
                    .addOnFailureListener { error ->
                        auth.signOut()
                        callback(
                            AuthResultStatus.Failure(
                                error.localizedMessage ?: "Не удалось обновить состояние аккаунта."
                            )
                        )
                    }
            }
            .addOnFailureListener { error ->
                callback(AuthResultStatus.Failure(error.localizedMessage ?: "Не удалось войти."))
            }
    }
}
