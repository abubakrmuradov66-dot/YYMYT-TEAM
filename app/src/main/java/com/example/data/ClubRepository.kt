package com.example.data

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ClubRepository(
    private val database: AppDatabase,
    private val externalScope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {
    private val studentDao = database.studentDao()
    private val attendanceDao = database.attendanceDao()
    private val gradeDao = database.gradeDao()
    private val trainingPlanDao = database.trainingPlanDao()
    private val examDao = database.examDao()
    private val coachSettingsDao = database.coachSettingsDao()
    private val announcementDao = database.announcementDao()
    private val scheduleSlotDao = database.scheduleSlotDao()
    private val paymentDao = database.paymentDao()
    private val homeworkSubmissionDao = database.homeworkSubmissionDao()
    private val notificationDao = database.notificationDao()
    private val libraryItemDao = database.libraryItemDao()
    private val clubEventDao = database.clubEventDao()
    private val kyorugiPlanDao = database.kyorugiPlanDao()
    val studentsDao = database.studentsDao()
    val studentsRepository = StudentsRepository(studentsDao)

    // --- Students ---
    fun getAllStudents(): Flow<List<StudentEntity>> = studentDao.getAllStudents()

    suspend fun getStudentById(id: Int): StudentEntity? = studentDao.getStudentById(id)

    suspend fun getStudentByPhoneAndPassword(phone: String, password: String): StudentEntity? {
        return studentDao.getStudentByPhoneAndPassword(phone, password)
    }

    suspend fun insertStudent(student: StudentEntity): Long {
        val id = studentDao.insertStudent(student)
        val updatedStudent = if (student.id == 0) student.copy(id = id.toInt()) else student
        externalScope.launch {
            FirestoreSync.syncStudent(updatedStudent)
        }
        return id
    }

    suspend fun deleteStudentById(id: Int) {
        studentDao.deleteStudentById(id)
        externalScope.launch {
            FirestoreSync.deleteStudent(id)
        }
    }

    // --- Attendance ---
    fun getAttendanceForStudent(studentId: Int): Flow<List<AttendanceEntity>> {
        return attendanceDao.getAttendanceForStudent(studentId)
    }

    fun getAttendanceForDate(date: String): Flow<List<AttendanceEntity>> {
        return attendanceDao.getAttendanceForDate(date)
    }

    fun getAllAttendance(): Flow<List<AttendanceEntity>> {
        return attendanceDao.getAllAttendance()
    }

    suspend fun insertAttendance(attendance: AttendanceEntity): Long {
        val id = attendanceDao.insertAttendance(attendance)
        val updatedAttendance = if (attendance.id == 0) attendance.copy(id = id.toInt()) else attendance
        externalScope.launch {
            FirestoreSync.syncAttendance(updatedAttendance)
        }
        return id
    }

    suspend fun deleteAttendance(studentId: Int, date: String) {
        attendanceDao.deleteAttendanceForStudentAndDate(studentId, date)
        externalScope.launch {
            FirestoreSync.deleteAttendance(studentId, date)
        }
    }

    // --- Grades ---
    fun getGradesForStudent(studentId: Int): Flow<List<GradeEntity>> {
        return gradeDao.getGradesForStudent(studentId)
    }

    fun getGradesForDate(date: String): Flow<List<GradeEntity>> {
        return gradeDao.getGradesForDate(date)
    }

    suspend fun getGradesForStudentAndDate(studentId: Int, date: String): GradeEntity? {
        return gradeDao.getGradesForStudentAndDate(studentId, date)
    }

    suspend fun insertGrade(grade: GradeEntity): Long {
        val id = gradeDao.insertGrade(grade)
        val updatedGrade = if (grade.id == 0) grade.copy(id = id.toInt()) else grade
        externalScope.launch {
            FirestoreSync.syncGrade(updatedGrade)
        }
        return id
    }

    // --- Training Plans ---
    fun getPlanForDate(date: String): Flow<TrainingPlanEntity?> = trainingPlanDao.getPlanForDate(date)

    fun getAllPlans(): Flow<List<TrainingPlanEntity>> = trainingPlanDao.getAllPlans()

    suspend fun insertPlan(plan: TrainingPlanEntity): Long {
        val id = trainingPlanDao.insertPlan(plan)
        val updatedPlan = if (plan.id == 0) plan.copy(id = id.toInt()) else plan
        externalScope.launch {
            FirestoreSync.syncPlan(updatedPlan)
        }
        return id
    }

    // --- Exams ---
    fun getExamsForStudent(studentId: Int): Flow<List<ExamEntity>> = examDao.getExamsForStudent(studentId)

    fun getAllExams(): Flow<List<ExamEntity>> = examDao.getAllExams()

    suspend fun insertExam(exam: ExamEntity): Long {
        val id = examDao.insertExam(exam)
        val updatedExam = if (exam.id == 0) exam.copy(id = id.toInt()) else exam
        externalScope.launch {
            FirestoreSync.syncExam(updatedExam)
        }
        return id
    }

    suspend fun deleteExamById(id: Int) {
        examDao.deleteExamById(id)
        externalScope.launch {
            FirestoreSync.deleteExam(id)
        }
    }

    // --- Announcements ---
    fun getAllAnnouncements(): Flow<List<AnnouncementEntity>> = announcementDao.getAllAnnouncements()

    suspend fun insertAnnouncement(announcement: AnnouncementEntity) {
        announcementDao.insertAnnouncement(announcement)
        externalScope.launch {
            FirestoreSync.syncAnnouncement(announcement)
        }
    }

    suspend fun deleteAnnouncementById(id: Int) {
        announcementDao.deleteAnnouncementById(id)
        externalScope.launch {
            FirestoreSync.deleteAnnouncement(id)
        }
    }

    suspend fun fetchAndSyncAnnouncements() {
        val remoteAnnouncements = FirestoreSync.fetchAnnouncements()
        if (remoteAnnouncements.isNotEmpty()) {
            announcementDao.clearAllAnnouncements()
            announcementDao.insertAllAnnouncements(remoteAnnouncements)
        }
    }

    // --- Schedule Slots ---
    fun getAllScheduleSlots(): Flow<List<ScheduleSlotEntity>> = scheduleSlotDao.getAllScheduleSlots()

    suspend fun insertScheduleSlot(slot: ScheduleSlotEntity) {
        scheduleSlotDao.insertScheduleSlot(slot)
        externalScope.launch {
            FirestoreSync.syncScheduleSlot(slot)
        }
    }

    suspend fun deleteScheduleSlotById(id: Int) {
        scheduleSlotDao.deleteScheduleSlotById(id)
        externalScope.launch {
            FirestoreSync.deleteScheduleSlot(id)
        }
    }

    suspend fun fetchAndSyncScheduleSlots() {
        val remoteSlots = FirestoreSync.fetchScheduleSlots()
        if (remoteSlots.isNotEmpty()) {
            scheduleSlotDao.clearAllScheduleSlots()
            scheduleSlotDao.insertAllScheduleSlots(remoteSlots)
        }
    }

    // --- Payments ---
    fun getAllPayments(): Flow<List<PaymentEntity>> = paymentDao.getAllPayments()

    fun getPaymentsForStudent(studentId: Int): Flow<List<PaymentEntity>> = paymentDao.getPaymentsForStudent(studentId)

    suspend fun insertPayment(payment: PaymentEntity): Long {
        val id = paymentDao.insertPayment(payment)
        val updatedPayment = if (payment.id == 0) payment.copy(id = id.toInt()) else payment
        externalScope.launch {
            FirestoreSync.syncPayment(updatedPayment)
        }
        return id
    }

    suspend fun deletePayment(payment: PaymentEntity) {
        paymentDao.deletePaymentById(payment.id)
        externalScope.launch {
            FirestoreSync.deletePayment(payment.studentId, payment.month)
        }
    }

    suspend fun fetchAndSyncPayments() {
        val remotePayments = FirestoreSync.fetchPayments()
        if (remotePayments.isNotEmpty()) {
            paymentDao.clearAllPayments()
            paymentDao.insertAllPayments(remotePayments)
        }
    }

    suspend fun fetchAndSyncStudents() {
        val remoteStudents = FirestoreSync.fetchStudents()
        if (remoteStudents.isNotEmpty()) {
            studentDao.clearAllStudents()
            studentDao.insertAllStudents(remoteStudents)
        }
    }

    suspend fun fetchAndSyncAttendance() {
        val remoteAttendance = FirestoreSync.fetchAttendance()
        if (remoteAttendance.isNotEmpty()) {
            attendanceDao.clearAllAttendance()
            attendanceDao.insertAllAttendance(remoteAttendance)
        }
    }

    suspend fun fetchAndSyncExams() {
        val remoteExams = FirestoreSync.fetchExams()
        if (remoteExams.isNotEmpty()) {
            examDao.clearAllExams()
            examDao.insertAllExams(remoteExams)
        }
    }

    suspend fun fetchAndSyncGrades() {
        val remoteGrades = FirestoreSync.fetchGrades()
        if (remoteGrades.isNotEmpty()) {
            gradeDao.clearAllGrades()
            gradeDao.insertAllGrades(remoteGrades)
        }
    }

    suspend fun fetchAndSyncPlans() {
        val remotePlans = FirestoreSync.fetchPlans()
        if (remotePlans.isNotEmpty()) {
            trainingPlanDao.clearAllPlans()
            trainingPlanDao.insertAllPlans(remotePlans)
        }
    }

    // --- Coach Settings ---
    suspend fun getCoachPassword(): String {
        return coachSettingsDao.getSettings()?.coachPassword.orEmpty()
    }

    suspend fun updateCoachPassword(newPassword: String) {
        coachSettingsDao.insertSettings(CoachSettingsEntity(coachPassword = newPassword))
    }

    // --- Homework Submissions ---
    fun getSubmissionsForStudent(studentId: Int): Flow<List<HomeworkSubmissionEntity>> {
        return homeworkSubmissionDao.getSubmissionsForStudent(studentId)
    }

    suspend fun getSubmissionForStudentAndDate(studentId: Int, date: String): HomeworkSubmissionEntity? {
        return homeworkSubmissionDao.getSubmissionForStudentAndDate(studentId, date)
    }

    suspend fun insertSubmission(submission: HomeworkSubmissionEntity): Long {
        return homeworkSubmissionDao.insertSubmission(submission)
    }

    suspend fun deleteSubmission(studentId: Int, date: String) {
        homeworkSubmissionDao.deleteSubmission(studentId, date)
    }

    // --- Parent Notifications ---
    fun getAllNotifications(): Flow<List<NotificationEntity>> = notificationDao.getAllNotifications()

    suspend fun insertNotification(notification: NotificationEntity): Long {
        return notificationDao.insertNotification(notification)
    }

    suspend fun markNotificationAsRead(id: Int) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllNotificationsAsRead() {
        notificationDao.markAllAsRead()
    }

    suspend fun deleteNotificationById(id: Int) {
        notificationDao.deleteNotificationById(id)
    }

    suspend fun clearAllNotifications() {
        notificationDao.clearAllNotifications()
    }

    // --- Library Items ---
    fun getAllLibraryItems(): Flow<List<LibraryItemEntity>> = libraryItemDao.getAllLibraryItems()

    suspend fun insertLibraryItem(item: LibraryItemEntity): Long {
        val id = libraryItemDao.insertLibraryItem(item)
        val updatedItem = if (item.id == 0) item.copy(id = id.toInt()) else item
        externalScope.launch {
            FirestoreSync.syncLibraryItem(updatedItem)
        }
        return id
    }

    suspend fun deleteLibraryItemById(id: Int) {
        libraryItemDao.deleteLibraryItemById(id)
        externalScope.launch {
            FirestoreSync.deleteLibraryItem(id)
        }
    }

    suspend fun fetchAndSyncLibraryItems() {
        try {
            val remoteItems = FirestoreSync.fetchLibraryItems()
            if (remoteItems.isNotEmpty()) {
                libraryItemDao.clearAllLibraryItems()
                libraryItemDao.insertAllLibraryItems(remoteItems)
            }
        } catch (e: Exception) {
            Log.e("ClubRepository", "Error syncing library items", e)
        }
    }

    // --- Club Events ---
    fun getAllClubEvents(): Flow<List<ClubEventEntity>> = clubEventDao.getAllClubEvents()

    suspend fun insertClubEvent(event: ClubEventEntity): Long {
        val id = clubEventDao.insertClubEvent(event)
        val updatedEvent = if (event.id == 0) event.copy(id = id.toInt()) else event
        externalScope.launch {
            FirestoreSync.syncClubEvent(updatedEvent)
        }
        return id
    }

    suspend fun deleteClubEventById(id: Int) {
        clubEventDao.deleteClubEventById(id)
        externalScope.launch {
            FirestoreSync.deleteClubEvent(id)
        }
    }

    suspend fun fetchAndSyncClubEvents() {
        try {
            val remoteEvents = FirestoreSync.fetchClubEvents()
            if (remoteEvents.isNotEmpty()) {
                val existingEvents = clubEventDao.getAllClubEventsSnapshot()
                val existingIds = existingEvents.map { it.id }.toSet()
                val existingTitles = existingEvents.map { it.title + "_" + it.date }.toSet()

                clubEventDao.clearAllClubEvents()
                clubEventDao.insertAllClubEvents(remoteEvents)

                // If local DB already had events, we can identify and alert on newly added ones
                if (existingEvents.isNotEmpty()) {
                    val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                    for (event in remoteEvents) {
                        val isNew = if (event.id != 0) {
                            !existingIds.contains(event.id)
                        } else {
                            !existingTitles.contains(event.title + "_" + event.date)
                        }

                        if (isNew) {
                            val titlePrefix = when (event.type) {
                                "Аттестация" -> "🥋 Назначена аттестация"
                                "Турнир" -> "🏆 Новый турнир"
                                else -> "📅 Новое событие клуба"
                            }
                            val notification = NotificationEntity(
                                title = "$titlePrefix: ${event.title}",
                                content = "Дата: ${event.date}\nВремя: ${event.time}\nМесто: ${event.location}\n\n${event.description}",
                                date = todayStr,
                                type = if (event.type == "Турнир") "Турнир" else "Общее",
                                isRead = false,
                                targetGroupId = "all"
                            )
                            notificationDao.insertNotification(notification)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ClubRepository", "Error syncing club events", e)
        }
    }

    // --- 12-Недельный План Кёруги (Фазы, Недели, Задачи групп А и Б) ---
    fun getAllKyorugiPhases(): Flow<List<KyorugiPhaseEntity>> = kyorugiPlanDao.getAllPhases()

    fun getAllKyorugiWeeks(): Flow<List<KyorugiWeekEntity>> = kyorugiPlanDao.getAllWeeks()

    fun getKyorugiWeeksForPhase(phaseNumber: Int): Flow<List<KyorugiWeekEntity>> =
        kyorugiPlanDao.getWeeksForPhase(phaseNumber)

    fun getKyorugiWeekWithTasks(weekNumber: Int): Flow<KyorugiWeekWithTasks?> =
        kyorugiPlanDao.getWeekWithTasks(weekNumber)

    fun getAllKyorugiWeeksWithTasks(): Flow<List<KyorugiWeekWithTasks>> =
        kyorugiPlanDao.getAllWeeksWithTasks()

    fun getAllKyorugiPhasesWithWeeks(): Flow<List<KyorugiPhaseWithWeeks>> =
        kyorugiPlanDao.getAllPhasesWithWeeks()

    fun getKyorugiTasksForWeek(weekNumber: Int): Flow<List<KyorugiTaskEntity>> =
        kyorugiPlanDao.getTasksForWeek(weekNumber)

    fun getKyorugiTasksForWeekAndGroup(weekNumber: Int, targetGroup: String): Flow<List<KyorugiTaskEntity>> =
        kyorugiPlanDao.getTasksForWeekAndGroup(weekNumber, targetGroup)

    fun getKyorugiTasksForWeekAndDay(weekNumber: Int, dayOfWeek: String): Flow<List<KyorugiTaskEntity>> =
        kyorugiPlanDao.getTasksForWeekAndDay(weekNumber, dayOfWeek)

    suspend fun updateKyorugiTaskStatus(taskId: Int, isCompleted: Boolean, coachFeedback: String = "") {
        kyorugiPlanDao.updateTaskStatus(taskId, isCompleted, coachFeedback)
    }

    suspend fun toggleKyorugiTaskCompletion(taskId: Int, isCompleted: Boolean) {
        kyorugiPlanDao.toggleTaskCompletion(taskId, isCompleted)
    }

    suspend fun updateKyorugiWeekStatus(weekNumber: Int, status: String, notes: String) {
        kyorugiPlanDao.updateWeekStatusAndNotes(weekNumber, status, notes)
    }

    suspend fun updateKyorugiCheckpointMetrics(weekNumber: Int, completed: Boolean, frontLegPct: Int?) {
        kyorugiPlanDao.updateCheckpointMetrics(weekNumber, completed, frontLegPct)
    }

    suspend fun seedKyorugiProgramIfEmpty() {
        try {
            val count = kyorugiPlanDao.getWeeksCount()
            if (count == 0) {
                val phases = KyorugiProgramRepository.getDefaultPhaseEntities()
                val weeks = KyorugiProgramRepository.getDefaultWeekEntities()
                val tasks = KyorugiProgramRepository.getDefaultTaskEntities()

                kyorugiPlanDao.insertPhases(phases)
                kyorugiPlanDao.insertWeeks(weeks)
                kyorugiPlanDao.insertTasks(tasks)
                Log.d("ClubRepository", "Successfully seeded 12-week Kyorugi Plan (3 phases, 12 weeks, ${tasks.size} tasks)")
            }
        } catch (e: Exception) {
            Log.e("ClubRepository", "Error seeding Kyorugi plan", e)
        }
    }

    suspend fun resetKyorugiProgramToDefault() {
        try {
            kyorugiPlanDao.clearAllTasks()
            kyorugiPlanDao.clearAllWeeks()
            kyorugiPlanDao.clearAllPhases()

            val phases = KyorugiProgramRepository.getDefaultPhaseEntities()
            val weeks = KyorugiProgramRepository.getDefaultWeekEntities()
            val tasks = KyorugiProgramRepository.getDefaultTaskEntities()

            kyorugiPlanDao.insertPhases(phases)
            kyorugiPlanDao.insertWeeks(weeks)
            kyorugiPlanDao.insertTasks(tasks)
            Log.d("ClubRepository", "Reset Kyorugi plan to defaults")
        } catch (e: Exception) {
            Log.e("ClubRepository", "Error resetting Kyorugi plan", e)
        }
    }
}
