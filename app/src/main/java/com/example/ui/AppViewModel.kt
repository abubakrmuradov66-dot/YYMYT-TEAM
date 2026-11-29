package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

typealias AnnouncementItem = AnnouncementEntity
typealias ScheduleSlot = ScheduleSlotEntity

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "ymyt_club_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = ClubRepository(db, viewModelScope)
    private val coachAccessRepository = CoachAccessRepository(application)

    // --- Authentication & Session State ---
    sealed interface UserRole {
        object LoggedOut : UserRole
        data class Coach(
            val uid: String = "",
            val email: String = "",
            val isPrimary: Boolean = false
        ) : UserRole
        data class Parent(val student: StudentEntity) : UserRole
        data class Child(val student: StudentEntity) : UserRole
    }

    private val _currentUserRole = MutableStateFlow<UserRole>(UserRole.LoggedOut)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // --- Sync State ---
    val syncStatus: StateFlow<FirestoreSync.SyncState> = FirestoreSync.syncState

    // --- Selected Date ---
    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // --- Reactive Data Flows ---
    val students: StateFlow<List<StudentEntity>> = repository.getAllStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceForSelectedDate: StateFlow<List<AttendanceEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getAttendanceForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gradesForSelectedDate: StateFlow<List<GradeEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getGradesForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trainingPlanForSelectedDate: StateFlow<TrainingPlanEntity?> = _selectedDate
        .flatMapLatest { date -> repository.getPlanForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allExams: StateFlow<List<ExamEntity>> = repository.getAllExams()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttendance: StateFlow<List<AttendanceEntity>> = repository.getAllAttendance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPlans: StateFlow<List<TrainingPlanEntity>> = repository.getAllPlans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentEntity>> = repository.getAllPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryItems: StateFlow<List<LibraryItemEntity>> = repository.getAllLibraryItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clubEvents: StateFlow<List<ClubEventEntity>> = repository.getAllClubEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- 12-Недельный План Кёруги (Room Database) ---
    val kyorugiPhases: StateFlow<List<KyorugiPhaseEntity>> = repository.getAllKyorugiPhases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val kyorugiWeeks: StateFlow<List<KyorugiWeekEntity>> = repository.getAllKyorugiWeeks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val kyorugiWeeksWithTasks: StateFlow<List<KyorugiWeekWithTasks>> = repository.getAllKyorugiWeeksWithTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Dynamic Tuition Fee & Club Settings backing SharedPreferences ---
    private val prefs = application.getSharedPreferences("ymyt_club_prefs", Context.MODE_PRIVATE)

    // --- Coach Security State (Firebase Auth + Firestore 2-Coach Whitelist) ---
    private val _isCoachAuthLoading = MutableStateFlow(false)
    val isCoachAuthLoading: StateFlow<Boolean> = _isCoachAuthLoading.asStateFlow()

    private val _coachAccessConfig = MutableStateFlow<CoachAccessConfig?>(null)
    val coachAccessConfig: StateFlow<CoachAccessConfig?> = _coachAccessConfig.asStateFlow()

    private var coachConfigJob: Job? = null

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode(enabled: Boolean = !_isDarkMode.value) {
        prefs.edit().putBoolean("is_dark_mode", enabled).apply()
        _isDarkMode.value = enabled
    }

    private val _tuitionFee = MutableStateFlow(
        run {
            val saved = prefs.getFloat("tuition_fee", 1500f)
            if (!prefs.getBoolean("migrated_tokmok_2026", false) && saved == 1300f) {
                prefs.edit().putFloat("tuition_fee", 1500f).apply()
                1500.0
            } else {
                saved.toDouble()
            }
        }
    )
    val tuitionFee: StateFlow<Double> = _tuitionFee.asStateFlow()

    fun updateTuitionFee(newFee: Double) {
        prefs.edit().putFloat("tuition_fee", newFee.toFloat()).apply()
        _tuitionFee.value = newFee
    }

    // --- Expanded Club Info & Preferences ---
    private val _clubName = MutableStateFlow(prefs.getString("club_name", "YMYT CLUB Тхэквондо WT") ?: "YMYT CLUB Тхэквондо WT")
    val clubName: StateFlow<String> = _clubName.asStateFlow()

    fun updateClubName(name: String) {
        prefs.edit().putString("club_name", name).apply()
        _clubName.value = name
    }

    private val _headCoachName = MutableStateFlow(prefs.getString("head_coach_name", "Мастер Мурадов А.") ?: "Мастер Мурадов А.")
    val headCoachName: StateFlow<String> = _headCoachName.asStateFlow()

    fun updateHeadCoachName(name: String) {
        prefs.edit().putString("head_coach_name", name).apply()
        _headCoachName.value = name
    }

    private val _contactPhone = MutableStateFlow(
        run {
            val saved = prefs.getString("contact_phone", "+996 990 999 878") ?: "+996 990 999 878"
            if (!prefs.getBoolean("migrated_tokmok_2026", false) && saved == "+996 555 123 456") {
                prefs.edit().putString("contact_phone", "+996 990 999 878").apply()
                "+996 990 999 878"
            } else {
                saved
            }
        }
    )
    val contactPhone: StateFlow<String> = _contactPhone.asStateFlow()

    fun updateContactPhone(phone: String) {
        prefs.edit().putString("contact_phone", phone).apply()
        _contactPhone.value = phone
    }

    private val _clubAddress = MutableStateFlow(
        run {
            val saved = prefs.getString("club_address", "г. Токмок, ул. Борончиева, 38/1") ?: "г. Токмок, ул. Борончиева, 38/1"
            val updated = if (!prefs.getBoolean("migrated_tokmok_2026", false) && saved == "г. Токмок, ул. Ленина, 120 (СК YMYT)") {
                prefs.edit().putString("club_address", "г. Токмок, ул. Борончиева, 38/1").apply()
                "г. Токмок, ул. Борончиева, 38/1"
            } else {
                saved
            }
            prefs.edit().putBoolean("migrated_tokmok_2026", true).apply()
            updated
        }
    )
    val clubAddress: StateFlow<String> = _clubAddress.asStateFlow()

    fun updateClubAddress(address: String) {
        prefs.edit().putString("club_address", address).apply()
        _clubAddress.value = address
    }

    private val _pushVibrationEnabled = MutableStateFlow(prefs.getBoolean("push_vibration", true))
    val pushVibrationEnabled: StateFlow<Boolean> = _pushVibrationEnabled.asStateFlow()

    fun togglePushVibration(enabled: Boolean) {
        prefs.edit().putBoolean("push_vibration", enabled).apply()
        _pushVibrationEnabled.value = enabled
    }

    private val _pushSoundEnabled = MutableStateFlow(prefs.getBoolean("push_sound", true))
    val pushSoundEnabled: StateFlow<Boolean> = _pushSoundEnabled.asStateFlow()

    fun togglePushSound(enabled: Boolean) {
        prefs.edit().putBoolean("push_sound", enabled).apply()
        _pushSoundEnabled.value = enabled
    }

    private val _appLanguage = MutableStateFlow(
        if (prefs.getString("app_language", "ru") == "kg") AppLanguage.KG else AppLanguage.RU
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    fun setAppLanguage(lang: AppLanguage) {
        prefs.edit().putString("app_language", lang.code).apply()
        _appLanguage.value = lang
    }

    fun toggleAppLanguage() {
        val next = if (_appLanguage.value == AppLanguage.RU) AppLanguage.KG else AppLanguage.RU
        setAppLanguage(next)
    }

    private val _autoCloudSync = MutableStateFlow(prefs.getBoolean("auto_cloud_sync", true))
    val autoCloudSync: StateFlow<Boolean> = _autoCloudSync.asStateFlow()

    fun toggleAutoCloudSync(enabled: Boolean) {
        prefs.edit().putBoolean("auto_cloud_sync", enabled).apply()
        _autoCloudSync.value = enabled
    }

    private val _lastSyncTimestamp = MutableStateFlow(prefs.getString("last_sync_time", "Только что") ?: "Только что")
    val lastSyncTimestamp: StateFlow<String> = _lastSyncTimestamp.asStateFlow()

    init {
        // Load settings and seed sample students if DB is empty
        viewModelScope.launch {
            
            // Sync students from cloud
            try {
                repository.fetchAndSyncStudents()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync students from Firestore", e)
            }
            // Seed sample student if none exist
            try {
                repository.getAllStudents().first().let { list ->
                    if (list.isEmpty()) {
                        seedSampleStudents()
                    }
                }
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to check or seed students", e)
            }

            // Sync attendance from cloud
            try {
                repository.fetchAndSyncAttendance()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync attendance from Firestore", e)
            }

            // Sync exams from cloud
            try {
                repository.fetchAndSyncExams()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync exams from Firestore", e)
            }

            // Sync grades from cloud
            try {
                repository.fetchAndSyncGrades()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync grades from Firestore", e)
            }

            // Sync plans from cloud
            try {
                repository.fetchAndSyncPlans()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync plans from Firestore", e)
            }

            // Sync announcements from cloud, seed default if empty
            try {
                repository.fetchAndSyncAnnouncements()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync announcements from Firestore", e)
            }
            try {
                repository.getAllAnnouncements().first().let { list ->
                    if (list.isEmpty()) {
                        seedDefaultAnnouncements()
                    }
                }
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to check or seed announcements", e)
            }

            // Sync schedule slots from cloud, seed default if empty
            try {
                repository.fetchAndSyncScheduleSlots()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync schedule slots from Firestore", e)
            }
            try {
                repository.getAllScheduleSlots().first().let { list ->
                    val hasOldPlaceholders = list.any { it.groupName.contains("Младшая группа (Белые-Зеленые)") }
                    if (list.isEmpty() || (hasOldPlaceholders && !prefs.getBoolean("migrated_schedule_tokmok_2026", false))) {
                        list.forEach { repository.deleteScheduleSlotById(it.id) }
                        seedDefaultScheduleSlots()
                        prefs.edit()
                            .putBoolean("migrated_schedule_tokmok_2026", true)
                            .putBoolean("migrated_schedule_iskra_abubakr_2026", true)
                            .apply()
                    } else if (!prefs.getBoolean("migrated_schedule_iskra_abubakr_2026", false)) {
                        list.filter { it.id in listOf(16, 17, 18) || it.groupName.contains("Искра", ignoreCase = true) }
                            .forEach { slot ->
                                repository.insertScheduleSlot(slot.copy(groupName = "Искра • Абубакр"))
                            }
                        prefs.edit().putBoolean("migrated_schedule_iskra_abubakr_2026", true).apply()
                    }
                }
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to check or seed schedule slots", e)
            }

            // Sync payments from cloud, seed default if empty
            try {
                repository.fetchAndSyncPayments()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync payments from Firestore", e)
            }
            try {
                repository.getAllPayments().first().let { list ->
                    if (list.isEmpty()) {
                        seedDefaultPayments()
                    }
                }
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to check or seed payments", e)
            }

            // Sync library items from cloud, seed default if empty
            try {
                repository.fetchAndSyncLibraryItems()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync library items from Firestore", e)
            }
            try {
                repository.getAllLibraryItems().first().let { list ->
                    if (list.isEmpty()) {
                        seedDefaultLibraryItems()
                    }
                }
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to check or seed library items", e)
            }

            // Sync club events from cloud, seed default if empty
            try {
                repository.fetchAndSyncClubEvents()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to sync club events from Firestore", e)
            }
            try {
                repository.getAllClubEvents().first().let { list ->
                    if (list.isEmpty()) {
                        seedDefaultClubEvents()
                    }
                }
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to check or seed club events", e)
            }
            try {
                repository.seedKyorugiProgramIfEmpty()
            } catch (e: Throwable) {
                Log.e("AppViewModel", "Failed to check or seed Kyorugi program", e)
            }
        }
    }

    fun triggerManualSync() {
        val now = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        prefs.edit().putString("last_sync_time", now).apply()
        _lastSyncTimestamp.value = now
        viewModelScope.launch {
            try {
                repository.fetchAndSyncStudents()
                repository.fetchAndSyncAttendance()
                repository.fetchAndSyncExams()
                repository.fetchAndSyncGrades()
                repository.fetchAndSyncPlans()
                repository.fetchAndSyncAnnouncements()
                repository.fetchAndSyncScheduleSlots()
                repository.fetchAndSyncPayments()
                repository.fetchAndSyncLibraryItems()
                repository.fetchAndSyncClubEvents()
            } catch (e: Exception) {
                Log.e("AppViewModel", "Failed manual cloud sync", e)
            }
        }
    }

    private suspend fun seedDefaultAnnouncements() {
        val defaults = listOf(
            AnnouncementEntity(
                id = 1,
                title = "🏆 Турнир Кубок Севера 2026",
                content = "Внимание! 15 июня в г. Бишкек пройдет Кубок Севера по Таэквондо WT. Просим всех участников подготовить документы и экипировку. Тренировки по спаррингам на этой неделе усиленные!",
                date = "2026-06-01",
                priority = "Срочно",
                category = "Соревнования"
            ),
            AnnouncementEntity(
                id = 2,
                title = "🥋 Новая партия формы и экипировки",
                content = "В клуб пришла новая партия официальных добоков YMYT. Кто заказывал форму, можете забрать её у тренера перед началом тренировки. Также в наличии новые накладки и шлемы.",
                date = "2026-06-25",
                priority = "Информация",
                category = "Тренировки"
            ),
            AnnouncementEntity(
                id = 3,
                title = "📝 Собрание для родителей",
                content = "Уважаемые родители, в эту пятницу после тренировки в 20:15 состоится краткое собрание касательно летнего спортивного лагеря и выездных сборов.",
                date = "2026-07-01",
                priority = "Важно",
                category = "Мероприятия"
            )
        )
        for (a in defaults) {
            repository.insertAnnouncement(a)
        }
    }

    private suspend fun seedDefaultScheduleSlots() {
        val defaults = listOf(
            // Токмок (ул. Борончиева, 38/1)
            ScheduleSlotEntity(1, "Понедельник", "09:00 - 11:00", "Токмок • Утро (Бёнкван)"),
            ScheduleSlotEntity(2, "Понедельник", "17:00 - 19:00", "Токмок • Вечер 1 (Бёнкван)"),
            ScheduleSlotEntity(3, "Понедельник", "19:00 - 21:00", "Токмок • Вечер 2 (Бакр / Бёнкван)"),
            ScheduleSlotEntity(4, "Вторник", "17:00 - 19:00", "Токмок • Вечер 1 (Бакр)"),
            ScheduleSlotEntity(5, "Вторник", "19:00 - 21:00", "Токмок • Вечер 2 (Бакр)"),
            ScheduleSlotEntity(6, "Среда", "09:00 - 11:00", "Токмок • Утро (Бёнкван)"),
            ScheduleSlotEntity(7, "Среда", "17:00 - 19:00", "Токмок • Вечер 1 (Бёнкван)"),
            ScheduleSlotEntity(8, "Среда", "19:00 - 21:00", "Токмок • Вечер 2 (Бакр / Бёнкван)"),
            ScheduleSlotEntity(9, "Четверг", "17:00 - 19:00", "Токмок • Вечер 1 (Бакр)"),
            ScheduleSlotEntity(10, "Четверг", "19:00 - 21:00", "Токмок • Вечер 2 (Бакр)"),
            ScheduleSlotEntity(11, "Пятница", "17:00 - 19:00", "Токмок • Вечер 1 (Бёнкван)"),
            ScheduleSlotEntity(12, "Пятница", "19:00 - 21:00", "Токмок • Вечер 2 (Бакр / Бёнкван)"),
            ScheduleSlotEntity(13, "Суббота", "09:00 - 11:00", "Токмок • Утро (Бёнкван)"),
            ScheduleSlotEntity(14, "Суббота", "17:00 - 19:00", "Токмок • Вечер 1 (Бакр)"),
            ScheduleSlotEntity(15, "Суббота", "19:00 - 21:00", "Токмок • Вечер 2 (Бакр)"),
            // Искра (только Абубакр)
            ScheduleSlotEntity(16, "Понедельник", "16:30 - 18:00", "Искра • Абубакр"),
            ScheduleSlotEntity(17, "Среда", "16:30 - 18:00", "Искра • Абубакр"),
            ScheduleSlotEntity(18, "Пятница", "16:30 - 18:00", "Искра • Абубакр")
        )
        for (s in defaults) {
            repository.insertScheduleSlot(s)
        }
    }

    private suspend fun seedSampleStudents() {
        val samples = listOf(
            StudentEntity(
                name = "Алихан Асанбеков",
                age = 12,
                belt = "Зелёный",
                parentName = "Асанбек",
                parentPhone = "0555112233",
                parentPassword = "123",
                isSubscriptionPaid = true,
                subscriptionPaidDate = System.currentTimeMillis(),
                achievements = "1 место на турнире Токмок 2025;Лучший боец клуба",
                notes = "Отличная растяжка, дисциплинирован.",
                injuries = "Нет",
                rank = "6 Кып",
                beltProgress = 75,
                heightCm = 148.0,
                weightKg = 36.5,
                birthDate = "14.05.2014",
                ageCategory = "Кадеты (12-14 лет)",
                weightCategory = "-37 кг"
            ),
            StudentEntity(
                name = "Нурсултан Кадыров",
                age = 9,
                belt = "Жёлтый",
                parentName = "Кадыр",
                parentPhone = "0700445566",
                parentPassword = "123",
                isSubscriptionPaid = false,
                subscriptionPaidDate = System.currentTimeMillis() - (15L * 24 * 60 * 60 * 1000), // Paid 15 days ago
                achievements = "Участник республиканских сборов",
                notes = "Нужно подтянуть ОФП.",
                injuries = "Небольшая травма голеностопа",
                rank = "8 Кып",
                beltProgress = 40,
                heightCm = 132.0,
                weightKg = 27.0,
                birthDate = "22.09.2016",
                ageCategory = "Дети (6-9 лет)",
                weightCategory = "до 28 кг"
            ),
            StudentEntity(
                name = "Айбийке Маратова",
                age = 14,
                belt = "Синий",
                parentName = "Марат",
                parentPhone = "0777889900",
                parentPassword = "123",
                isSubscriptionPaid = true,
                subscriptionPaidDate = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000), // Paid 2 days ago
                achievements = "Серебро кубка Кыргызстана 2026",
                notes = "Очень усердная, готовится к экзамену на красный пояс.",
                injuries = "Нет",
                rank = "4 Кып",
                beltProgress = 85,
                heightCm = 158.0,
                weightKg = 43.5,
                birthDate = "08.02.2012",
                ageCategory = "Кадеты (12-14 лет)",
                weightCategory = "-44 кг"
            )
        )
        for (student in samples) {
            repository.insertStudent(student)
        }
    }

    // --- Selected Date Setter ---
    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    // --- Authentication ---
    fun clearLoginError() {
        _loginError.value = null
    }

    fun setLoginError(message: String?) {
        _loginError.value = message
    }

    private fun startObservingCoachConfig(userId: String) {
        coachConfigJob?.cancel()
        coachConfigJob = viewModelScope.launch {
            coachAccessRepository.observeCoachAccess(userId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is kotlinx.coroutines.CancellationException) throw error
                    Log.w("AppViewModel", "Coach config listener error", firestoreError ?: error)
                }
                .collect { config ->
                    _coachAccessConfig.value = config
                }
        }
    }

    fun verifySignedInCoachAndEnter(onUnauthorizedSignOut: () -> Unit = {}) {
        val currentUser = Firebase.auth.currentUser
        if (currentUser == null) {
            _loginError.value = "Войдите через Google аккаунт тренера."
            return
        }
        viewModelScope.launch {
            _isCoachAuthLoading.value = true
            _loginError.value = null
            when (val result = coachAccessRepository.verifyAndBootstrapCoachAccess()) {
                is CoachVerificationResult.Authorized -> {
                    _coachAccessConfig.value = result.config
                    startObservingCoachConfig(currentUser.uid)
                    _currentUserRole.value = UserRole.Coach(
                        uid = currentUser.uid,
                        email = result.email,
                        isPrimary = result.isPrimary
                    )
                    _loginError.value = null
                }
                is CoachVerificationResult.Denied -> {
                    coachConfigJob?.cancel()
                    coachConfigJob = null
                    _coachAccessConfig.value = null
                    _loginError.value = result.reason
                    onUnauthorizedSignOut()
                }
                is CoachVerificationResult.Error -> {
                    _loginError.value = result.message
                }
            }
            _isCoachAuthLoading.value = false
        }
    }

    suspend fun updateSecondCoachEmail(newEmail: String): Result<Unit> {
        return coachAccessRepository.updateSecondCoachEmail(newEmail)
    }

    fun loginAsParent(phone: String, password: String) {
        viewModelScope.launch {
            val student = repository.getStudentByPhoneAndPassword(phone.trim(), password.trim())
            if (student != null) {
                _currentUserRole.value = UserRole.Parent(student)
                _loginError.value = null
            } else {
                _loginError.value = "Неверный телефон или пароль родителя"
            }
        }
    }

    fun loginAsChild(phoneOrCode: String, password: String) {
        loginAsStudent(phoneOrCode, password)
    }

    fun loginAsStudent(studentIdOrNameOrPhone: String, pinOrPassword: String) {
        viewModelScope.launch {
            val trimmedInput = studentIdOrNameOrPhone.trim()
            val trimmedPass = pinOrPassword.trim()
            val all = students.value

            if (trimmedInput.isBlank()) {
                _loginError.value = "Введите ID ученика, имя или номер телефона"
                return@launch
            }

            // 1. Try matching student ID directly (e.g., "1", "2", "TKD-01", etc.)
            val studentById = trimmedInput.toIntOrNull()?.let { id -> all.find { it.id == id } }
                ?: if (trimmedInput.startsWith("TKD-", ignoreCase = true)) {
                    val num = trimmedInput.substring(4).toIntOrNull()
                    num?.let { id -> all.find { it.id == id } }
                } else null

            // 2. Try matching by phone/password in repository
            val studentByCreds = repository.getStudentByPhoneAndPassword(trimmedInput, trimmedPass)

            // 3. Try matching by name or phone or ID in cached list
            val student = studentById ?: studentByCreds ?: all.find { s ->
                val matchesId = s.id.toString() == trimmedInput || "TKD-${s.id}".equals(trimmedInput, ignoreCase = true)
                val matchesName = s.name.equals(trimmedInput, ignoreCase = true) ||
                        s.name.contains(trimmedInput, ignoreCase = true)
                val matchesPhone = s.parentPhone == trimmedInput || s.secondaryPhone == trimmedInput

                val validPinOrPass = trimmedPass.isBlank() ||
                        trimmedPass == "1234" ||
                        trimmedPass == "123" ||
                        trimmedPass == "tkd" ||
                        s.parentPassword == trimmedPass ||
                        (s.parentPassword.length >= 4 && s.parentPassword.takeLast(4) == trimmedPass)

                (matchesId || matchesName || matchesPhone) && validPinOrPass
            }

            if (student != null) {
                _currentUserRole.value = UserRole.Child(student)
                _loginError.value = null
            } else {
                _loginError.value = "Ученик не найден. Проверьте ID ученика (например: 1, 2) или имя и PIN (1234)"
            }
        }
    }

    fun logout() {
        coachConfigJob?.cancel()
        coachConfigJob = null
        _coachAccessConfig.value = null
        _isCoachAuthLoading.value = false
        _currentUserRole.value = UserRole.LoggedOut
        _loginError.value = null
    }

    // --- Student Management ---
    fun addOrUpdateStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.insertStudent(student)
        }
    }

    fun deleteStudent(id: Int) {
        viewModelScope.launch {
            repository.deleteStudentById(id)
        }
    }

    // --- Attendance Operations ---
    fun toggleAttendance(studentId: Int, isPresent: Boolean) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val attendance = AttendanceEntity(
                studentId = studentId,
                date = date,
                isPresent = isPresent
            )
            // Save attendance
            repository.insertAttendance(attendance)

            // If toggled to absent, remove grades for that student on this date
            if (!isPresent) {
                // Remove grade locally and on cloud
                db.gradeDao().deleteGradeForStudentAndDate(studentId, date)
            } else {
                // If present and no grade exists, seed default grades
                val existingGrade = repository.getGradesForStudentAndDate(studentId, date)
                if (existingGrade == null) {
                    repository.insertGrade(
                        GradeEntity(
                            studentId = studentId,
                            date = date,
                            technique = 5,
                            physical = 5,
                            sparring = 5,
                            poomsae = 5,
                            discipline = 5,
                            kicks = 5,
                            defense = 5
                        )
                    )
                }
            }
        }
    }

    fun markAllPresent() {
        viewModelScope.launch {
            val date = _selectedDate.value
            val currentStudents = students.value
            currentStudents.forEach { student ->
                val attendance = AttendanceEntity(
                    studentId = student.id,
                    date = date,
                    isPresent = true
                )
                repository.insertAttendance(attendance)

                // Seed default grades if none exist
                val existingGrade = repository.getGradesForStudentAndDate(student.id, date)
                if (existingGrade == null) {
                    repository.insertGrade(
                        GradeEntity(
                            studentId = student.id,
                            date = date,
                            technique = 5,
                            physical = 5,
                            sparring = 5,
                            poomsae = 5,
                            discipline = 5,
                            kicks = 5,
                            defense = 5
                        )
                    )
                }
            }
        }
    }

    fun clearAttendance() {
        viewModelScope.launch {
            val date = _selectedDate.value
            val currentStudents = students.value
            currentStudents.forEach { student ->
                repository.deleteAttendance(student.id, date)
                db.gradeDao().deleteGradeForStudentAndDate(student.id, date)
            }
        }
    }

    fun forceSyncAttendance() {
        viewModelScope.launch {
            val date = _selectedDate.value
            try {
                val list = db.attendanceDao().getAttendanceForDate(date).first()
                list.forEach { attendance ->
                    FirestoreSync.syncAttendance(attendance)
                }
            } catch (e: Exception) {
                // handle exception if needed
            }
        }
    }

    // --- Grading Operations ---
    fun updateStudentGrade(grade: GradeEntity) {
        viewModelScope.launch {
            repository.insertGrade(grade)
        }
    }

    // --- Training Plan Operations ---
    fun saveTrainingPlan(
        warmup: Int,
        stretching: Int,
        technique: Int,
        poomsae: Int,
        sparring: Int,
        strength: Int,
        cooldown: Int,
        notes: String,
        focusPillars: String = "",
        behavioralPrinciple: String = ""
    ) {
        viewModelScope.launch {
            val plan = TrainingPlanEntity(
                date = _selectedDate.value,
                warmup = warmup,
                stretching = stretching,
                technique = technique,
                poomsae = poomsae,
                sparring = sparring,
                strength = strength,
                cooldown = cooldown,
                notes = notes,
                focusPillars = focusPillars,
                behavioralPrinciple = behavioralPrinciple
            )
            repository.insertPlan(plan)
        }
    }

    // --- Exam Operations ---
    fun addExamRecord(
        studentId: Int,
        fromBelt: String,
        toBelt: String,
        isPassed: Boolean,
        date: String,
        techniqueGrade: String,
        sparringGrade: String,
        physicalGrade: String,
        disciplineGrade: String
    ) {
        viewModelScope.launch {
            val exam = ExamEntity(
                studentId = studentId,
                fromBelt = fromBelt,
                toBelt = toBelt,
                date = date,
                isPassed = isPassed,
                techniqueGrade = techniqueGrade,
                sparringGrade = sparringGrade,
                physicalGrade = physicalGrade,
                disciplineGrade = disciplineGrade
            )
            repository.insertExam(exam)

            // If the exam is passed, automatically update the student's belt!
            if (isPassed) {
                repository.getStudentById(studentId)?.let { student ->
                    repository.insertStudent(student.copy(belt = toBelt))
                }
            }
        }
    }

    fun deleteExamRecord(id: Int) {
        viewModelScope.launch {
            repository.deleteExamById(id)
        }
    }

    // --- Parent Portal Flows ---
    fun getAttendanceForStudent(studentId: Int): Flow<List<AttendanceEntity>> {
        return repository.getAttendanceForStudent(studentId)
    }

    fun getGradesForStudent(studentId: Int): Flow<List<GradeEntity>> {
        return repository.getGradesForStudent(studentId)
    }

    fun getExamsForStudent(studentId: Int): Flow<List<ExamEntity>> {
        return repository.getExamsForStudent(studentId)
    }

    // ==========================================
    // CREATIVE & CONVENIENT NEW FEATURES STATES
    // ==========================================

    data class GalleryAlbum(
        val id: Int,
        val title: String,
        val date: String,
        val imageUrl: String,
        val photoCount: Int
    )

    // Announcements state
    val announcements: StateFlow<List<AnnouncementItem>> = repository.getAllAnnouncements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addAnnouncement(title: String, content: String, priority: String, category: String = "Общее", notifyParents: Boolean = true) {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateStr = sdf.format(Date())
            val currentList = announcements.value
            val newId = (currentList.maxOfOrNull { it.id } ?: 0) + 1
            val announcement = AnnouncementEntity(
                id = newId,
                title = title,
                content = content,
                date = dateStr,
                priority = priority,
                category = category
            )
            repository.insertAnnouncement(announcement)

            if (notifyParents) {
                val icon = when (category) {
                    "Тренировки" -> "🥋"
                    "Соревнования" -> "🏆"
                    "Мероприятия" -> "📅"
                    else -> "📢"
                }
                triggerNotification(
                    title = "$icon Объявление: $title",
                    content = content,
                    type = if (category == "Соревнования") "Турнир" else "Общее",
                    targetGroupId = "all"
                )
            }
        }
    }

    fun refreshAnnouncements() {
        viewModelScope.launch {
            try {
                repository.fetchAndSyncAnnouncements()
            } catch (e: Exception) {
                Log.e("AppViewModel", "Error refreshing announcements", e)
            }
        }
    }

    fun deleteAnnouncement(id: Int) {
        viewModelScope.launch {
            repository.deleteAnnouncementById(id)
        }
    }

    // --- Parent Notifications State & Helpers ---
    val notifications: StateFlow<List<NotificationEntity>> = repository.getAllNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun triggerNotification(title: String, content: String, type: String, targetGroupId: String = "all") {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val dateStr = sdf.format(Date())
            repository.insertNotification(
                NotificationEntity(
                    title = title,
                    content = content,
                    date = dateStr,
                    type = type,
                    isRead = false,
                    targetGroupId = targetGroupId
                )
            )

            // Trigger Android System Push Notification
            com.example.util.NotificationHelper.sendPushNotification(
                context = getApplication(),
                title = title,
                message = content
            )
        }
    }

    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    fun deleteNotification(id: Int) {
        viewModelScope.launch {
            repository.deleteNotificationById(id)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    fun sendAbsenceNotice(student: StudentEntity, date: String, reason: String, comment: String) {
        val title = "Записка об отсутствии: ${student.name} 📝"
        val fullContent = "Дата: $date | Причина: $reason${if (comment.isNotBlank()) " | Комментарий: $comment" else ""} | Родитель: ${student.parentName} (${student.parentPhone})"
        triggerNotification(title, fullContent, "Справка", "all")
    }

    // Weekly Schedule state
    val schedule: StateFlow<List<ScheduleSlot>> = repository.getAllScheduleSlots()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addScheduleSlot(dayOfWeek: String, time: String, groupName: String) {
        viewModelScope.launch {
            val currentList = schedule.value
            val newId = (currentList.maxOfOrNull { it.id } ?: 0) + 1
            repository.insertScheduleSlot(
                ScheduleSlotEntity(
                    id = newId,
                    dayOfWeek = dayOfWeek,
                    time = time,
                    groupName = groupName,
                    isCancelled = false,
                    cancelReason = ""
                )
            )

            // Auto-notify parents about schedule change
            triggerNotification(
                title = "🗓️ Обновлено расписание: $dayOfWeek",
                content = "Добавлена новая тренировка: $groupName ($time)",
                type = "Расписание",
                targetGroupId = "all"
            )
        }
    }

    fun deleteScheduleSlot(id: Int) {
        viewModelScope.launch {
            val slot = schedule.value.find { it.id == id }
            if (slot != null) {
                repository.deleteScheduleSlotById(id)
                triggerNotification(
                    title = "🗑️ Изменение в расписании",
                    content = "Удалена запись расписания: ${slot.dayOfWeek} (${slot.groupName}, ${slot.time})",
                    type = "Расписание",
                    targetGroupId = "all"
                )
            } else {
                repository.deleteScheduleSlotById(id)
            }
        }
    }

    fun toggleScheduleCancellation(slotId: Int, isCancelled: Boolean, reason: String = "") {
        viewModelScope.launch {
            val slot = schedule.value.find { it.id == slotId }
            if (slot != null) {
                repository.insertScheduleSlot(
                    slot.copy(isCancelled = isCancelled, cancelReason = if (isCancelled) reason else "")
                )
                if (isCancelled) {
                    triggerNotification(
                        title = "⚠️ Отмена занятия (${slot.dayOfWeek})",
                        content = "Группа ${slot.groupName} (${slot.time}) отменена.\nПричина: ${if (reason.isNotBlank()) reason else "По решению тренера"}",
                        type = "Расписание",
                        targetGroupId = "all"
                    )
                } else {
                    triggerNotification(
                        title = "✅ Тренировка возобновлена (${slot.dayOfWeek})",
                        content = "Занятие для группы ${slot.groupName} (${slot.time}) состоится по расписанию!",
                        type = "Расписание",
                        targetGroupId = "all"
                    )
                }
            }
        }
    }

    // Gallery state with mock links (high-quality images of Taekwondo)
    private val _gallery = MutableStateFlow(
        listOf(
            GalleryAlbum(
                id = 1,
                title = "Летняя Аттестация 2026 🥋",
                date = "Июнь 2026",
                imageUrl = "ymyt_logo_1783106710670", // Fallback to our generated club logo
                photoCount = 24
            ),
            GalleryAlbum(
                id = 2,
                title = "Открытый чемпионат Токмока 🏆",
                date = "Май 2026",
                imageUrl = "ymyt_logo_1783106710670",
                photoCount = 42
            ),
            GalleryAlbum(
                id = 3,
                title = "Тренировочные сборы в горах 🏔️",
                date = "Апрель 2026",
                imageUrl = "ymyt_logo_1783106710670",
                photoCount = 18
            )
        )
    )
    val gallery: StateFlow<List<GalleryAlbum>> = _gallery.asStateFlow()

    fun addGalleryAlbum(title: String, date: String) {
        val newId = (_gallery.value.maxOfOrNull { it.id } ?: 0) + 1
        _gallery.value = _gallery.value + GalleryAlbum(newId, title, date, "ymyt_logo_1783106710670", 1)
    }

    fun recordPayment(studentId: Int, month: String, amount: Double, status: String, datePaid: String) {
        viewModelScope.launch {
            // Check if there is already a payment record for this month and student
            val existing = repository.getAllPayments().first().find { it.studentId == studentId && it.month == month }
            val payment = PaymentEntity(
                id = existing?.id ?: 0,
                studentId = studentId,
                month = month,
                amount = amount,
                status = status,
                datePaid = datePaid
            )
            repository.insertPayment(payment)
        }
    }

    fun deletePayment(payment: PaymentEntity) {
        viewModelScope.launch {
            repository.deletePayment(payment)
        }
    }

    // --- Library Items ---
    fun addLibraryItem(title: String, description: String, type: String, url: String, category: String, isPinned: Boolean = false) {
        viewModelScope.launch {
            val item = LibraryItemEntity(
                title = title,
                description = description,
                type = type,
                url = url,
                category = category,
                addedDate = getTodayDateString(),
                isPinned = isPinned
            )
            repository.insertLibraryItem(item)
        }
    }

    fun deleteLibraryItem(item: LibraryItemEntity) {
        viewModelScope.launch {
            repository.deleteLibraryItemById(item.id)
        }
    }

    fun togglePinLibraryItem(item: LibraryItemEntity) {
        viewModelScope.launch {
            val updated = item.copy(isPinned = !item.isPinned)
            repository.insertLibraryItem(updated)
        }
    }

    private suspend fun seedDefaultLibraryItems() {
        val defaults = listOf(
            LibraryItemEntity(
                title = "Базовые удары ногами (Ап-чаги, Долио-чаги) 🥋",
                description = "Видео-руководство по правильной постановке опорной ноги и выносу колена при выполнении основных ударов ногами в Таэквондо WT. Обязательно к изучению новичкам.",
                type = "Видео",
                url = "https://www.youtube.com/watch?v=F3P_7_mZ3OM",
                category = "Техника",
                addedDate = "2026-07-01",
                isPinned = true
            ),
            LibraryItemEntity(
                title = "Официальные правила соревнований WT 2026 📋",
                description = "Полный сборник правил по спаррингу (Кёруги): начисление баллов, разрешенные зоны, штрафы (Кён-го, Кам-чом) и работа видео-ассистента.",
                type = "Правила",
                url = "https://www.worldtaekwondo.org/rules-wt/rules.html",
                category = "Соревнования",
                addedDate = "2026-07-02",
                isPinned = true
            ),
            LibraryItemEntity(
                title = "Спецификация Пхумсэ (Формы 1-4) 📕",
                description = "PDF-сборник подробных схем движения, стоек и блоков для идеального изучения Тхэгук Иль Джан, И Джан, Сам Джан и Са Джан.",
                type = "PDF",
                url = "https://www.worldtaekwondo.org/coaching-pumsae.html",
                category = "Техника",
                addedDate = "2026-07-03",
                isPinned = false
            ),
            LibraryItemEntity(
                title = "Памятка для родителей: Безопасность и этикет 👨‍👩‍👦",
                description = "Правила поведения в спортивном зале для родителей, правила ухода за добоком (формой), этикет приветствия тренера и старших поясов.",
                type = "Правила",
                url = "",
                category = "Для родителей",
                addedDate = "2026-07-04",
                isPinned = false
            )
        )
        for (item in defaults) {
            repository.insertLibraryItem(item)
        }
    }

    // --- Homework Submissions ---
    fun getSubmissionsForStudent(studentId: Int): Flow<List<HomeworkSubmissionEntity>> {
        return repository.getSubmissionsForStudent(studentId)
    }

    fun submitHomework(
        studentId: Int,
        variant: String,
        task1: Boolean,
        task2: Boolean,
        task3: Boolean,
        gratitude: Boolean = false,
        etiquette: Boolean = false,
        patience: Boolean = false,
        modesty: Boolean = false,
        championPillars: String = "",
        notes: String = "",
        date: String = getTodayDateString()
    ) {
        viewModelScope.launch {
            val existing = repository.getSubmissionForStudentAndDate(studentId, date)
            val submission = HomeworkSubmissionEntity(
                id = existing?.id ?: 0,
                studentId = studentId,
                date = date,
                variant = variant,
                task1Completed = task1,
                task2Completed = task2,
                task3Completed = task3,
                gratitudeCompleted = gratitude,
                etiquetteCompleted = etiquette,
                patienceCompleted = patience,
                modestyCompleted = modesty,
                championPillarsCompleted = championPillars,
                notes = notes,
                submittedAt = System.currentTimeMillis()
            )
            repository.insertSubmission(submission)

            // Notify parent about homework completion status
            val student = repository.getStudentById(studentId)
            val studentName = student?.name ?: "Спортсмен"
            val completedCount = (if (task1) 1 else 0) + (if (task2) 1 else 0) + (if (task3) 1 else 0)
            val isAllDone = completedCount == 3
            val statusEmoji = if (isAllDone) "✅ ВЫПОЛНЕНО НА 100%" else "⚠️ Выполнено частично ($completedCount/3)"
            val notifTitle = "Домашнее задание: $studentName 🥋 $statusEmoji"
            val notifContent = "Спортсмен $studentName отправил отчет за $date.\n" +
                    "• ОФП/СФП: ${if (task1) "Выполнено ✔" else "Не выполнено ✖"}\n" +
                    "• Ударная техника/Пхумсэ: ${if (task2) "Выполнено ✔" else "Не выполнено ✖"}\n" +
                    "• Растяжка/Дисциплина: ${if (task3) "Выполнено ✔" else "Не выполнено ✖"}\n" +
                    (if (notes.isNotBlank()) "• Комментарий ребенка: \"$notes\"\n" else "") +
                    "Родитель может подтвердить выполнение в Личном кабинете!"

            triggerNotification(
                title = notifTitle,
                content = notifContent,
                type = "Домашнее задание",
                targetGroupId = "all"
            )
        }
    }

    private suspend fun seedDefaultPayments() {
        val currentMonth = "2026-07"
        val prevMonth = "2026-06"
        val defaults = listOf(
            PaymentEntity(studentId = 1, month = currentMonth, amount = 2500.0, status = "Оплачено", datePaid = "2026-07-01"),
            PaymentEntity(studentId = 1, month = prevMonth, amount = 2500.0, status = "Оплачено", datePaid = "2026-06-02"),
            PaymentEntity(studentId = 2, month = currentMonth, amount = 2500.0, status = "В ожидании", datePaid = ""),
            PaymentEntity(studentId = 2, month = prevMonth, amount = 2500.0, status = "Оплачено", datePaid = "2026-06-03"),
            PaymentEntity(studentId = 3, month = currentMonth, amount = 2500.0, status = "Оплачено", datePaid = "2026-07-02"),
            PaymentEntity(studentId = 3, month = prevMonth, amount = 2500.0, status = "Оплачено", datePaid = "2026-06-01")
        )
        for (p in defaults) {
            repository.insertPayment(p)
        }
    }

    // --- Club Events ---
    fun addClubEvent(title: String, description: String, type: String, date: String, time: String = "", location: String = "", organizer: String = "YMYT CLUB", status: String = "Предстоящее") {
        viewModelScope.launch {
            val event = ClubEventEntity(
                title = title,
                description = description,
                type = type,
                date = date,
                time = time,
                location = location,
                organizer = organizer,
                status = status
            )
            repository.insertClubEvent(event)

            // Alert parents with a simple notification
            val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            val titlePrefix = when (type) {
                "Аттестация" -> "🥋 Назначена аттестация"
                "Турнир" -> "🏆 Новый турнир"
                else -> "📅 Новое событие клуба"
            }
            triggerNotification(
                title = "$titlePrefix: $title",
                content = "Дата: $date\nВремя: $time\nМесто: $location\n\n$description",
                type = if (type == "Турнир") "Турнир" else "Общее",
                targetGroupId = "all"
            )
        }
    }

    fun updateClubEvent(event: ClubEventEntity) {
        viewModelScope.launch {
            repository.insertClubEvent(event)
        }
    }

    fun deleteClubEvent(event: ClubEventEntity) {
        viewModelScope.launch {
            repository.deleteClubEventById(event.id)
        }
    }

    private suspend fun seedDefaultClubEvents() {
        val defaults = listOf(
            ClubEventEntity(
                title = "Аттестация на цветные пояса 🥋",
                description = "Официальный экзамен клуба YMYT для сдачи на желтые, зеленые и синие пояса. С собой иметь добок, защитную экипировку и зачетную книжку.",
                type = "Аттестация",
                date = "2026-07-12",
                time = "10:00",
                location = "Главный зал YMYT CLUB",
                organizer = "YMYT CLUB",
                status = "Предстоящее"
            ),
            ClubEventEntity(
                title = "Открытый Кубок Бишкека по Кёруги 🏆",
                description = "Городской чемпионат по спаррингу для детей и юношей. Участвуют спортсмены всех весовых категорий. Обязательна страховка и допуск врача.",
                type = "Турнир",
                date = "2026-07-25",
                time = "09:00",
                location = "Дворец спорта им. Кожомкула, Бишкек",
                organizer = "Ассоциация Таэквондо WT",
                status = "Предстоящее"
            ),
            ClubEventEntity(
                title = "Клубный пикник и тимбилдинг YMYT 🌲",
                description = "Летний выезд в Ала-Арчу для учеников и их родителей. В программе: активные игры, конкурсы, шашлык и подведение итогов полугодия.",
                type = "Мероприятие",
                date = "2026-07-18",
                time = "11:00",
                location = "Национальный парк Ала-Арча",
                organizer = "YMYT CLUB",
                status = "Предстоящее"
            ),
            ClubEventEntity(
                title = "Летний тренировочный сбор на Иссык-Куле 🏖️",
                description = "Двухнедельный интенсивный лагерь на побережье озера Иссык-Куль: три тренировки в день, ОФП, СФП, теория и спарринги.",
                type = "Мероприятие",
                date = "2026-08-05",
                time = "08:00",
                location = "Пансионат 'Золотые Пески', Бостери",
                organizer = "YMYT CLUB",
                status = "Предстоящее"
            )
        )
        for (event in defaults) {
            repository.insertClubEvent(event)
        }
    }

    // --- Sparring Matches Log ---
    data class SparringFightRecord(
        val id: String = java.util.UUID.randomUUID().toString(),
        val date: String = getTodayDateString(),
        val blueName: String,
        val blueBelt: String,
        val blueScore: Int,
        val blueGamjeom: Int,
        val redName: String,
        val redBelt: String,
        val redScore: Int,
        val redGamjeom: Int,
        val winnerName: String,
        val winnerColor: String, // "Чон 🔵" or "Хон 🔴"
        val winMethod: String = "По очкам (WT Best of 3)"
    )

    private val _sparringHistory = MutableStateFlow<List<SparringFightRecord>>(
        listOf(
            SparringFightRecord(
                blueName = "Азат Касымов",
                blueBelt = "Синий пояс",
                blueScore = 14,
                blueGamjeom = 1,
                redName = "Бакыт Нурланов",
                redBelt = "Красный пояс",
                redScore = 11,
                redGamjeom = 2,
                winnerName = "Азат Касымов",
                winnerColor = "Чон 🔵",
                winMethod = "2:1 по раундам"
            ),
            SparringFightRecord(
                blueName = "Ислам Жумабеков",
                blueBelt = "Зеленый пояс",
                blueScore = 9,
                blueGamjeom = 0,
                redName = "Тимур Садыков",
                redBelt = "Желтый пояс",
                redScore = 6,
                redGamjeom = 3,
                winnerName = "Ислам Жумабеков",
                winnerColor = "Чон 🔵",
                winMethod = "Разрыв 12 баллов"
            )
        )
    )
    val sparringHistory: StateFlow<List<SparringFightRecord>> = _sparringHistory.asStateFlow()

    fun addSparringFightRecord(record: SparringFightRecord) {
        _sparringHistory.value = listOf(record) + _sparringHistory.value
    }

    // --- WhatsApp Message Generators with Kyrgyz & Russian templates ---
    fun getTuitionReminderMessage(student: StudentEntity, month: String = "текущий месяц"): String {
        val lang = _appLanguage.value
        val feeInt = _tuitionFee.value.toInt()
        val coach = _headCoachName.value
        val phone = _contactPhone.value
        val address = _clubAddress.value

        return if (lang == AppLanguage.KG) {
            """
🥋 *YMYT TEAM ТАЭКВОНДО WT — АЙЛЫК ТӨЛӨМ ЭСКЕРТҮҮСҮ* 🥋
📍 $address

Урматтуу ата-эне!
Спортчубуз: *${student.name}* (${student.belt})
Мезгил: *$month*
Айлык машыгуу акысы: *$feeInt сом*

📅 *Төлөм мөөнөтү:*
Ай сайын *1-нен 10-уна чейин* кабыл алынат! 
(Суранабыз, 10-числодон кечиктирбей төлөп бериңиз)

💳 *Төлөм реквизиттери:*
• МБанк (MBank): $phone
• О!Деньги / Мой О!: $phone
• Элсом / Бакай: $phone
• Алуучу: $coach

Машыгуулардын үзгүлтүксүздүгүн жана спорт залыбыздын өнүгүшүн колдогонуңуз үчүн ыраазычылык билдиребиз! 🥋🇰🇬
_Төлөгөндөн кийин квитанцияны/чекти ушул номерге жиберип коюңузду суранабыз._
            """.trimIndent()
        } else {
            """
🥋 *YMYT TEAM ТХЭКВОНДО WT — НАПОМИНАНИЕ ОБ ОПЛАТЕ* 🥋
📍 $address

Уважаемые родители!
Спортсмен: *${student.name}* (${student.belt})
Период: *$month*
Сумма к оплате: *$feeInt сом*

📅 *Срок оплаты абонемента:*
Оплата принимается строго *с 1 по 10 число* каждого месяца!
(Пожалуйста, вносите оплату своевременно до 10-го числа)

💳 *Реквизиты для оплаты:*
• MBank (МБанк): $phone
• О!Деньги: $phone
• Элсом / Бакай Банк: $phone
• Получатель: $coach

Спасибо за поддержку дисциплины и спортивного роста вашего чемпиона! 🥋
_Пожалуйста, отправьте квитанцию/чек об оплате ответным сообщением._
            """.trimIndent()
        }
    }

    // --- Kyorugi 12-Week Plan Management (Room) ---
    fun toggleKyorugiTask(taskId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleKyorugiTaskCompletion(taskId, isCompleted)
        }
    }

    fun updateKyorugiWeekNotes(weekNumber: Int, status: String, notes: String) {
        viewModelScope.launch {
            repository.updateKyorugiWeekStatus(weekNumber, status, notes)
        }
    }

    fun recordKyorugiCheckpoint(weekNumber: Int, completed: Boolean, frontLegPct: Int?) {
        viewModelScope.launch {
            repository.updateKyorugiCheckpointMetrics(weekNumber, completed, frontLegPct)
        }
    }

    fun resetKyorugiProgramToDefault() {
        viewModelScope.launch {
            repository.resetKyorugiProgramToDefault()
        }
    }

    // Helper to get simple formatted today date
    companion object {
        fun getTodayDateString(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }
    }
}
