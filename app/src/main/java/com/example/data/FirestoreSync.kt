package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

object FirestoreSync {
    private const val TAG = "FirestoreSync"
    private const val API_KEY = "AIzaSyBG0XSn1l4R5brQef2VCL_4a1l83hl4zCg"
    private const val PROJECT_ID = "ymyt-team"
    private const val BASE_URL = "https://firestore.googleapis.com/v1/projects/$PROJECT_ID/databases/(default)/documents"

    private val client = OkHttpClient()
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState

    sealed interface SyncState {
        object Idle : SyncState
        object Syncing : SyncState
        object Success : SyncState
        data class Error(val message: String) : SyncState
    }

    private suspend fun patchDocument(collection: String, documentId: String, jsonBody: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                _syncState.value = SyncState.Syncing
                val url = "$BASE_URL/$collection/$documentId?key=$API_KEY"
                val body = jsonBody.toRequestBody(JSON_MEDIA_TYPE)
                val request = Request.Builder()
                    .url(url)
                    .patch(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Log.d(TAG, "Successfully synced $collection/$documentId")
                        _syncState.value = SyncState.Success
                        true
                    } else if (response.code == 403) {
                        Log.w(TAG, "Firestore access restricted (HTTP 403). Using local Room storage for $collection/$documentId.")
                        _syncState.value = SyncState.Idle
                        false
                    } else {
                        val errorMsg = "HTTP ${response.code}"
                        Log.w(TAG, "Cloud sync notice: $errorMsg")
                        _syncState.value = SyncState.Idle
                        false
                    }
                }
            } catch (e: IOException) {
                Log.w(TAG, "Network offline during sync, stored in local database")
                _syncState.value = SyncState.Idle
                false
            }
        }
    }

    private suspend fun deleteDocument(collection: String, documentId: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                _syncState.value = SyncState.Syncing
                val url = "$BASE_URL/$collection/$documentId?key=$API_KEY"
                val request = Request.Builder()
                    .url(url)
                    .delete()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful || response.code == 404) {
                        Log.d(TAG, "Successfully deleted $collection/$documentId")
                        _syncState.value = SyncState.Success
                        true
                    } else if (response.code == 403) {
                        Log.w(TAG, "Firestore delete restricted (HTTP 403). Handled locally.")
                        _syncState.value = SyncState.Idle
                        false
                    } else {
                        Log.w(TAG, "Cloud delete notice: HTTP ${response.code}")
                        _syncState.value = SyncState.Idle
                        false
                    }
                }
            } catch (e: IOException) {
                Log.w(TAG, "Network offline during delete, updated locally")
                _syncState.value = SyncState.Idle
                false
            }
        }
    }

    suspend fun syncStudent(student: StudentEntity): Boolean {
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${student.id}" },
                "name": { "stringValue": "${escapeJson(student.name)}" },
                "age": { "integerValue": "${student.age}" },
                "belt": { "stringValue": "${escapeJson(student.belt)}" },
                "parentName": { "stringValue": "${escapeJson(student.parentName)}" },
                "parentPhone": { "stringValue": "${escapeJson(student.parentPhone)}" },
                "parentPassword": { "stringValue": "${escapeJson(student.parentPassword)}" },
                "isSubscriptionPaid": { "booleanValue": ${student.isSubscriptionPaid} },
                "subscriptionPaidDate": { "integerValue": "${student.subscriptionPaidDate}" },
                "achievements": { "stringValue": "${escapeJson(student.achievements)}" },
                "notes": { "stringValue": "${escapeJson(student.notes)}" },
                "injuries": { "stringValue": "${escapeJson(student.injuries)}" },
                "avatarUri": { "stringValue": "${escapeJson(student.avatarUri)}" },
                "secondaryPhone": { "stringValue": "${escapeJson(student.secondaryPhone)}" },
                "rank": { "stringValue": "${escapeJson(student.rank)}" },
                "beltProgress": { "integerValue": "${student.beltProgress}" },
                "heightCm": { "doubleValue": ${student.heightCm} },
                "weightKg": { "doubleValue": ${student.weightKg} },
                "birthDate": { "stringValue": "${escapeJson(student.birthDate)}" },
                "ageCategory": { "stringValue": "${escapeJson(student.ageCategory)}" },
                "weightCategory": { "stringValue": "${escapeJson(student.weightCategory)}" }
              }
            }
        """.trimIndent()
        return patchDocument("students", student.id.toString(), json)
    }

    suspend fun deleteStudent(studentId: Int): Boolean {
        return deleteDocument("students", studentId.toString())
    }

    suspend fun syncAttendance(attendance: AttendanceEntity): Boolean {
        val documentId = "${attendance.studentId}_${attendance.date}"
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${attendance.id}" },
                "studentId": { "integerValue": "${attendance.studentId}" },
                "date": { "stringValue": "${attendance.date}" },
                "isPresent": { "booleanValue": ${attendance.isPresent} }
              }
            }
        """.trimIndent()
        return patchDocument("attendance", documentId, json)
    }

    suspend fun deleteAttendance(studentId: Int, date: String): Boolean {
        return deleteDocument("attendance", "${studentId}_${date}")
    }

    suspend fun syncGrade(grade: GradeEntity): Boolean {
        val documentId = "${grade.studentId}_${grade.date}"
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${grade.id}" },
                "studentId": { "integerValue": "${grade.studentId}" },
                "date": { "stringValue": "${grade.date}" },
                "technique": { "integerValue": "${grade.technique}" },
                "physical": { "integerValue": "${grade.physical}" },
                "sparring": { "integerValue": "${grade.sparring}" },
                "poomsae": { "integerValue": "${grade.poomsae}" },
                "discipline": { "integerValue": "${grade.discipline}" },
                "kicks": { "integerValue": "${grade.kicks}" },
                "defense": { "integerValue": "${grade.defense}" }
              }
            }
        """.trimIndent()
        return patchDocument("grades", documentId, json)
    }

    suspend fun syncPlan(plan: TrainingPlanEntity): Boolean {
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${plan.id}" },
                "date": { "stringValue": "${plan.date}" },
                "warmup": { "integerValue": "${plan.warmup}" },
                "stretching": { "integerValue": "${plan.stretching}" },
                "technique": { "integerValue": "${plan.technique}" },
                "poomsae": { "integerValue": "${plan.poomsae}" },
                "sparring": { "integerValue": "${plan.sparring}" },
                "strength": { "integerValue": "${plan.strength}" },
                "cooldown": { "integerValue": "${plan.cooldown}" },
                "notes": { "stringValue": "${escapeJson(plan.notes)}" }
              }
            }
        """.trimIndent()
        return patchDocument("plans", plan.date, json)
    }

    suspend fun syncExam(exam: ExamEntity): Boolean {
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${exam.id}" },
                "studentId": { "integerValue": "${exam.studentId}" },
                "fromBelt": { "stringValue": "${escapeJson(exam.fromBelt)}" },
                "toBelt": { "stringValue": "${escapeJson(exam.toBelt)}" },
                "date": { "stringValue": "${exam.date}" },
                "isPassed": { "booleanValue": ${exam.isPassed} },
                "techniqueGrade": { "stringValue": "${escapeJson(exam.techniqueGrade)}" },
                "sparringGrade": { "stringValue": "${escapeJson(exam.sparringGrade)}" },
                "physicalGrade": { "stringValue": "${escapeJson(exam.physicalGrade)}" },
                "disciplineGrade": { "stringValue": "${escapeJson(exam.disciplineGrade)}" }
              }
            }
        """.trimIndent()
        return patchDocument("exams", exam.id.toString(), json)
    }

    suspend fun deleteExam(examId: Int): Boolean {
        return deleteDocument("exams", examId.toString())
    }

    private suspend fun getCollection(collection: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val url = "$BASE_URL/$collection?key=$API_KEY"
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        response.body?.string()
                    } else if (response.code == 403) {
                        Log.d(TAG, "Collection $collection read restricted (HTTP 403), using local Room database cache")
                        null
                    } else {
                        Log.d(TAG, "Collection $collection status HTTP ${response.code}")
                        null
                    }
                }
            } catch (e: IOException) {
                Log.d(TAG, "Network offline during fetch $collection, using local Room database")
                null
            }
        }
    }

    suspend fun fetchAnnouncements(): List<AnnouncementEntity> {
        val jsonStr = getCollection("announcements") ?: return emptyList()
        val list = mutableListOf<AnnouncementEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val title = fields.getJSONObject("title").optString("stringValue", "")
                    val content = fields.getJSONObject("content").optString("stringValue", "")
                    val date = fields.getJSONObject("date").optString("stringValue", "")
                    val priority = fields.getJSONObject("priority").optString("stringValue", "Информация")
                    val category = fields.optJSONObject("category")?.optString("stringValue", "Общее") ?: "Общее"
                    list.add(AnnouncementEntity(id, title, content, date, priority, category))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing announcements", e)
        }
        return list
    }

    suspend fun fetchScheduleSlots(): List<ScheduleSlotEntity> {
        val jsonStr = getCollection("schedules") ?: return emptyList()
        val list = mutableListOf<ScheduleSlotEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val dayOfWeek = fields.getJSONObject("dayOfWeek").optString("stringValue", "")
                    val time = fields.getJSONObject("time").optString("stringValue", "")
                    val groupName = fields.getJSONObject("groupName").optString("stringValue", "")
                    val isCancelled = fields.getJSONObject("isCancelled").optBoolean("booleanValue", false)
                    val cancelReason = fields.getJSONObject("cancelReason").optString("stringValue", "")
                    list.add(ScheduleSlotEntity(id, dayOfWeek, time, groupName, isCancelled, cancelReason))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing schedules", e)
        }
        return list
    }

    suspend fun syncAnnouncement(announcement: AnnouncementEntity): Boolean {
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${announcement.id}" },
                "title": { "stringValue": "${escapeJson(announcement.title)}" },
                "content": { "stringValue": "${escapeJson(announcement.content)}" },
                "date": { "stringValue": "${escapeJson(announcement.date)}" },
                "priority": { "stringValue": "${escapeJson(announcement.priority)}" },
                "category": { "stringValue": "${escapeJson(announcement.category)}" }
              }
            }
        """.trimIndent()
        return patchDocument("announcements", announcement.id.toString(), json)
    }

    suspend fun deleteAnnouncement(id: Int): Boolean {
        return deleteDocument("announcements", id.toString())
    }

    suspend fun syncScheduleSlot(slot: ScheduleSlotEntity): Boolean {
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${slot.id}" },
                "dayOfWeek": { "stringValue": "${escapeJson(slot.dayOfWeek)}" },
                "time": { "stringValue": "${escapeJson(slot.time)}" },
                "groupName": { "stringValue": "${escapeJson(slot.groupName)}" },
                "isCancelled": { "booleanValue": ${slot.isCancelled} },
                "cancelReason": { "stringValue": "${escapeJson(slot.cancelReason)}" }
              }
            }
        """.trimIndent()
        return patchDocument("schedules", slot.id.toString(), json)
    }

    suspend fun deleteScheduleSlot(id: Int): Boolean {
        return deleteDocument("schedules", id.toString())
    }

    suspend fun syncPayment(payment: PaymentEntity): Boolean {
        val documentId = "${payment.studentId}_${payment.month}"
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${payment.id}" },
                "studentId": { "integerValue": "${payment.studentId}" },
                "month": { "stringValue": "${payment.month}" },
                "amount": { "doubleValue": ${payment.amount} },
                "status": { "stringValue": "${escapeJson(payment.status)}" },
                "datePaid": { "stringValue": "${escapeJson(payment.datePaid)}" }
              }
            }
        """.trimIndent()
        return patchDocument("payments", documentId, json)
    }

    suspend fun deletePayment(studentId: Int, month: String): Boolean {
        return deleteDocument("payments", "${studentId}_${month}")
    }

    suspend fun fetchPayments(): List<PaymentEntity> {
        val jsonStr = getCollection("payments") ?: return emptyList()
        val list = mutableListOf<PaymentEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val studentId = fields.getJSONObject("studentId").optString("integerValue", "0").toInt()
                    val month = fields.getJSONObject("month").optString("stringValue", "")
                    val amount = fields.getJSONObject("amount").optDouble("doubleValue", 0.0)
                    val status = fields.getJSONObject("status").optString("stringValue", "В ожидании")
                    val datePaid = fields.getJSONObject("datePaid").optString("stringValue", "")
                    list.add(PaymentEntity(id, studentId, month, amount, status, datePaid))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing payments", e)
        }
        return list
    }

    suspend fun fetchStudents(): List<StudentEntity> {
        val jsonStr = getCollection("students") ?: return emptyList()
        val list = mutableListOf<StudentEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val name = fields.getJSONObject("name").optString("stringValue", "")
                    val age = fields.optJSONObject("age")?.optString("integerValue", "0")?.toInt() ?: fields.optJSONObject("age")?.optInt("integerValue", 0) ?: 0
                    val belt = fields.getJSONObject("belt").optString("stringValue", "Белый")
                    val parentName = fields.getJSONObject("parentName").optString("stringValue", "")
                    val parentPhone = fields.getJSONObject("parentPhone").optString("stringValue", "")
                    val parentPassword = fields.getJSONObject("parentPassword").optString("stringValue", "")
                    val isSubscriptionPaid = fields.getJSONObject("isSubscriptionPaid").optBoolean("booleanValue", false)
                    val subscriptionPaidDate = fields.getJSONObject("subscriptionPaidDate").optString("integerValue", "0").toLong()
                    val achievements = fields.getJSONObject("achievements").optString("stringValue", "")
                    val notes = fields.getJSONObject("notes").optString("stringValue", "")
                    val injuries = fields.getJSONObject("injuries").optString("stringValue", "")
                    val avatarUri = fields.optJSONObject("avatarUri")?.optString("stringValue", "") ?: ""
                    val secondaryPhone = fields.optJSONObject("secondaryPhone")?.optString("stringValue", "") ?: ""
                    val rank = fields.optJSONObject("rank")?.optString("stringValue", "") ?: ""
                    val beltProgress = fields.optJSONObject("beltProgress")?.optString("integerValue", "0")?.toInt() ?: fields.optJSONObject("beltProgress")?.optInt("integerValue", 0) ?: 0
                    val heightCm = fields.optJSONObject("heightCm")?.optDouble("doubleValue", 0.0) ?: 0.0
                    val weightKg = fields.optJSONObject("weightKg")?.optDouble("doubleValue", 0.0) ?: 0.0
                    val birthDate = fields.optJSONObject("birthDate")?.optString("stringValue", "") ?: ""
                    val ageCategory = fields.optJSONObject("ageCategory")?.optString("stringValue", "") ?: ""
                    val weightCategory = fields.optJSONObject("weightCategory")?.optString("stringValue", "") ?: ""
                    
                    list.add(
                        StudentEntity(
                            id = id,
                            name = name,
                            age = age,
                            belt = belt,
                            parentName = parentName,
                            parentPhone = parentPhone,
                            parentPassword = parentPassword,
                            isSubscriptionPaid = isSubscriptionPaid,
                            subscriptionPaidDate = subscriptionPaidDate,
                            achievements = achievements,
                            notes = notes,
                            injuries = injuries,
                            avatarUri = avatarUri,
                            secondaryPhone = secondaryPhone,
                            rank = rank,
                            beltProgress = beltProgress,
                            heightCm = heightCm,
                            weightKg = weightKg,
                            birthDate = birthDate,
                            ageCategory = ageCategory,
                            weightCategory = weightCategory
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing students", e)
        }
        return list
    }

    suspend fun fetchAttendance(): List<AttendanceEntity> {
        val jsonStr = getCollection("attendance") ?: return emptyList()
        val list = mutableListOf<AttendanceEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val studentId = fields.getJSONObject("studentId").optString("integerValue", "0").toInt()
                    val date = fields.getJSONObject("date").optString("stringValue", "")
                    val isPresent = fields.getJSONObject("isPresent").optBoolean("booleanValue", false)
                    list.add(AttendanceEntity(id, studentId, date, isPresent))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing attendance", e)
        }
        return list
    }

    suspend fun fetchExams(): List<ExamEntity> {
        val jsonStr = getCollection("exams") ?: return emptyList()
        val list = mutableListOf<ExamEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val studentId = fields.getJSONObject("studentId").optString("integerValue", "0").toInt()
                    val fromBelt = fields.getJSONObject("fromBelt").optString("stringValue", "")
                    val toBelt = fields.getJSONObject("toBelt").optString("stringValue", "")
                    val date = fields.getJSONObject("date").optString("stringValue", "")
                    val isPassed = fields.getJSONObject("isPassed").optBoolean("booleanValue", false)
                    val techniqueGrade = fields.optJSONObject("techniqueGrade")?.optString("stringValue", "A") ?: "A"
                    val sparringGrade = fields.optJSONObject("sparringGrade")?.optString("stringValue", "A") ?: "A"
                    val physicalGrade = fields.optJSONObject("physicalGrade")?.optString("stringValue", "A") ?: "A"
                    val disciplineGrade = fields.optJSONObject("disciplineGrade")?.optString("stringValue", "A") ?: "A"
                    list.add(ExamEntity(id, studentId, fromBelt, toBelt, date, isPassed, techniqueGrade, sparringGrade, physicalGrade, disciplineGrade))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing exams", e)
        }
        return list
    }

    suspend fun fetchGrades(): List<GradeEntity> {
        val jsonStr = getCollection("grades") ?: return emptyList()
        val list = mutableListOf<GradeEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val studentId = fields.getJSONObject("studentId").optString("integerValue", "0").toInt()
                    val date = fields.getJSONObject("date").optString("stringValue", "")
                    val technique = fields.getJSONObject("technique").optString("integerValue", "0").toInt()
                    val physical = fields.getJSONObject("physical").optString("integerValue", "0").toInt()
                    val sparring = fields.getJSONObject("sparring").optString("integerValue", "0").toInt()
                    val poomsae = fields.getJSONObject("poomsae").optString("integerValue", "0").toInt()
                    val discipline = fields.getJSONObject("discipline").optString("integerValue", "0").toInt()
                    val kicks = fields.getJSONObject("kicks").optString("integerValue", "0").toInt()
                    val defense = fields.getJSONObject("defense").optString("integerValue", "0").toInt()
                    list.add(GradeEntity(id, studentId, date, technique, physical, sparring, poomsae, discipline, kicks, defense))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing grades", e)
        }
        return list
    }

    suspend fun fetchPlans(): List<TrainingPlanEntity> {
        val jsonStr = getCollection("plans") ?: return emptyList()
        val list = mutableListOf<TrainingPlanEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val date = fields.getJSONObject("date").optString("stringValue", "")
                    val warmup = fields.getJSONObject("warmup").optString("integerValue", "0").toInt()
                    val stretching = fields.getJSONObject("stretching").optString("integerValue", "0").toInt()
                    val technique = fields.getJSONObject("technique").optString("integerValue", "0").toInt()
                    val poomsae = fields.getJSONObject("poomsae").optString("integerValue", "0").toInt()
                    val sparring = fields.getJSONObject("sparring").optString("integerValue", "0").toInt()
                    val strength = fields.getJSONObject("strength").optString("integerValue", "0").toInt()
                    val cooldown = fields.getJSONObject("cooldown").optString("integerValue", "0").toInt()
                    val notes = fields.getJSONObject("notes").optString("stringValue", "")
                    list.add(TrainingPlanEntity(id, date, warmup, stretching, technique, poomsae, sparring, strength, cooldown, notes))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing plans", e)
        }
        return list
    }

    suspend fun syncLibraryItem(item: LibraryItemEntity): Boolean {
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${item.id}" },
                "title": { "stringValue": "${escapeJson(item.title)}" },
                "description": { "stringValue": "${escapeJson(item.description)}" },
                "type": { "stringValue": "${escapeJson(item.type)}" },
                "url": { "stringValue": "${escapeJson(item.url)}" },
                "category": { "stringValue": "${escapeJson(item.category)}" },
                "addedDate": { "stringValue": "${item.addedDate}" },
                "isPinned": { "booleanValue": ${item.isPinned} }
              }
            }
        """.trimIndent()
        return patchDocument("library_items", item.id.toString(), json)
    }

    suspend fun deleteLibraryItem(id: Int): Boolean {
        return deleteDocument("library_items", id.toString())
    }

    suspend fun fetchLibraryItems(): List<LibraryItemEntity> {
        val jsonStr = getCollection("library_items") ?: return emptyList()
        val list = mutableListOf<LibraryItemEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val title = fields.getJSONObject("title").optString("stringValue", "")
                    val description = fields.getJSONObject("description").optString("stringValue", "")
                    val type = fields.getJSONObject("type").optString("stringValue", "Видео")
                    val url = fields.getJSONObject("url").optString("stringValue", "")
                    val category = fields.getJSONObject("category").optString("stringValue", "Общее")
                    val addedDate = fields.getJSONObject("addedDate").optString("stringValue", "")
                    val isPinned = fields.getJSONObject("isPinned").optBoolean("booleanValue", false)
                    list.add(LibraryItemEntity(id, title, description, type, url, category, addedDate, isPinned))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing library items", e)
        }
        return list
    }

    suspend fun syncClubEvent(event: ClubEventEntity): Boolean {
        val json = """
            {
              "fields": {
                "id": { "integerValue": "${event.id}" },
                "title": { "stringValue": "${escapeJson(event.title)}" },
                "description": { "stringValue": "${escapeJson(event.description)}" },
                "type": { "stringValue": "${escapeJson(event.type)}" },
                "date": { "stringValue": "${event.date}" },
                "time": { "stringValue": "${escapeJson(event.time)}" },
                "location": { "stringValue": "${escapeJson(event.location)}" },
                "organizer": { "stringValue": "${escapeJson(event.organizer)}" },
                "status": { "stringValue": "${escapeJson(event.status)}" }
              }
            }
        """.trimIndent()
        return patchDocument("club_events", event.id.toString(), json)
    }

    suspend fun deleteClubEvent(id: Int): Boolean {
        return deleteDocument("club_events", id.toString())
    }

    suspend fun fetchClubEvents(): List<ClubEventEntity> {
        val jsonStr = getCollection("club_events") ?: return emptyList()
        val list = mutableListOf<ClubEventEntity>()
        try {
            val root = org.json.JSONObject(jsonStr)
            if (root.has("documents")) {
                val docs = root.getJSONArray("documents")
                for (i in 0 until docs.length()) {
                    val doc = docs.getJSONObject(i)
                    val fields = doc.getJSONObject("fields")
                    val id = fields.getJSONObject("id").optString("integerValue", "0").toInt()
                    val title = fields.getJSONObject("title").optString("stringValue", "")
                    val description = fields.getJSONObject("description").optString("stringValue", "")
                    val type = fields.getJSONObject("type").optString("stringValue", "Мероприятие")
                    val date = fields.getJSONObject("date").optString("stringValue", "")
                    val time = fields.getJSONObject("time").optString("stringValue", "")
                    val location = fields.getJSONObject("location").optString("stringValue", "")
                    val organizer = fields.getJSONObject("organizer").optString("stringValue", "YMYT CLUB")
                    val status = fields.getJSONObject("status").optString("stringValue", "Предстоящее")
                    list.add(ClubEventEntity(id, title, description, type, date, time, location, organizer, status))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing club events", e)
        }
        return list
    }

    private fun escapeJson(value: String): String {
        return value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
}
