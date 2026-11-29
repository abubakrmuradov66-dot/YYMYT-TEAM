package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getStudentById(id: Int): StudentEntity?

    @Query("SELECT * FROM students WHERE parentPhone = :phone AND parentPassword = :password LIMIT 1")
    suspend fun getStudentByPhoneAndPassword(phone: String, password: String): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllStudents(students: List<StudentEntity>)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudentById(id: Int)

    @Query("DELETE FROM students")
    suspend fun clearAllStudents()
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE studentId = :studentId ORDER BY date DESC")
    fun getAttendanceForStudent(studentId: Int): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceForDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance ORDER BY date DESC")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAttendance(attendance: List<AttendanceEntity>)

    @Query("DELETE FROM attendance WHERE studentId = :studentId AND date = :date")
    suspend fun deleteAttendanceForStudentAndDate(studentId: Int, date: String)

    @Query("DELETE FROM attendance")
    suspend fun clearAllAttendance()
}

@Dao
interface GradeDao {
    @Query("SELECT * FROM grades WHERE studentId = :studentId ORDER BY date DESC")
    fun getGradesForStudent(studentId: Int): Flow<List<GradeEntity>>

    @Query("SELECT * FROM grades WHERE date = :date")
    fun getGradesForDate(date: String): Flow<List<GradeEntity>>

    @Query("SELECT * FROM grades WHERE studentId = :studentId AND date = :date LIMIT 1")
    suspend fun getGradesForStudentAndDate(studentId: Int, date: String): GradeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: GradeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllGrades(grades: List<GradeEntity>)

    @Query("DELETE FROM grades WHERE studentId = :studentId AND date = :date")
    suspend fun deleteGradeForStudentAndDate(studentId: Int, date: String)

    @Query("DELETE FROM grades")
    suspend fun clearAllGrades()
}

@Dao
interface TrainingPlanDao {
    @Query("SELECT * FROM training_plans WHERE date = :date LIMIT 1")
    fun getPlanForDate(date: String): Flow<TrainingPlanEntity?>

    @Query("SELECT * FROM training_plans ORDER BY date DESC")
    fun getAllPlans(): Flow<List<TrainingPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: TrainingPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPlans(plans: List<TrainingPlanEntity>)

    @Query("DELETE FROM training_plans")
    suspend fun clearAllPlans()
}

@Dao
interface ExamDao {
    @Query("SELECT * FROM exams WHERE studentId = :studentId ORDER BY date DESC")
    fun getExamsForStudent(studentId: Int): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams ORDER BY date DESC")
    fun getAllExams(): Flow<List<ExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllExams(exams: List<ExamEntity>)

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun deleteExamById(id: Int)

    @Query("DELETE FROM exams")
    suspend fun clearAllExams()
}

@Dao
interface CoachSettingsDao {
    @Query("SELECT * FROM coach_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): CoachSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: CoachSettingsEntity)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY id DESC")
    fun getAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAnnouncements(announcements: List<AnnouncementEntity>)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncementById(id: Int)
    
    @Query("DELETE FROM announcements")
    suspend fun clearAllAnnouncements()
}

@Dao
interface ScheduleSlotDao {
    @Query("SELECT * FROM schedule_slots ORDER BY id ASC")
    fun getAllScheduleSlots(): Flow<List<ScheduleSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleSlot(slot: ScheduleSlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllScheduleSlots(slots: List<ScheduleSlotEntity>)

    @Query("DELETE FROM schedule_slots WHERE id = :id")
    suspend fun deleteScheduleSlotById(id: Int)
    
    @Query("DELETE FROM schedule_slots")
    suspend fun clearAllScheduleSlots()
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY month DESC")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE studentId = :studentId ORDER BY month DESC")
    fun getPaymentsForStudent(studentId: Int): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPayments(payments: List<PaymentEntity>)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deletePaymentById(id: Int)

    @Query("DELETE FROM payments")
    suspend fun clearAllPayments()
}

@Dao
interface HomeworkSubmissionDao {
    @Query("SELECT * FROM homework_submissions WHERE studentId = :studentId ORDER BY date DESC")
    fun getSubmissionsForStudent(studentId: Int): Flow<List<HomeworkSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: HomeworkSubmissionEntity): Long

    @Query("SELECT * FROM homework_submissions WHERE studentId = :studentId AND date = :date LIMIT 1")
    suspend fun getSubmissionForStudentAndDate(studentId: Int, date: String): HomeworkSubmissionEntity?

    @Query("DELETE FROM homework_submissions WHERE studentId = :studentId AND date = :date")
    suspend fun deleteSubmission(studentId: Int, date: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM parent_notifications ORDER BY id DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE parent_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE parent_notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM parent_notifications WHERE id = :id")
    suspend fun deleteNotificationById(id: Int)

    @Query("DELETE FROM parent_notifications")
    suspend fun clearAllNotifications()
}

@Dao
interface LibraryItemDao {
    @Query("SELECT * FROM library_items ORDER BY isPinned DESC, id DESC")
    fun getAllLibraryItems(): Flow<List<LibraryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLibraryItem(item: LibraryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLibraryItems(items: List<LibraryItemEntity>)

    @Query("DELETE FROM library_items WHERE id = :id")
    suspend fun deleteLibraryItemById(id: Int)

    @Query("DELETE FROM library_items")
    suspend fun clearAllLibraryItems()
}

@Dao
interface ClubEventDao {
    @Query("SELECT * FROM club_events ORDER BY date ASC, time ASC")
    fun getAllClubEvents(): Flow<List<ClubEventEntity>>

    @Query("SELECT * FROM club_events")
    suspend fun getAllClubEventsSnapshot(): List<ClubEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClubEvent(event: ClubEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllClubEvents(events: List<ClubEventEntity>)

    @Query("DELETE FROM club_events WHERE id = :id")
    suspend fun deleteClubEventById(id: Int)

    @Query("DELETE FROM club_events")
    suspend fun clearAllClubEvents()
}

@Database(
    entities = [
        StudentEntity::class,
        AttendanceEntity::class,
        GradeEntity::class,
        TrainingPlanEntity::class,
        ExamEntity::class,
        CoachSettingsEntity::class,
        AnnouncementEntity::class,
        ScheduleSlotEntity::class,
        PaymentEntity::class,
        HomeworkSubmissionEntity::class,
        NotificationEntity::class,
        LibraryItemEntity::class,
        ClubEventEntity::class,
        KyorugiPhaseEntity::class,
        KyorugiWeekEntity::class,
        KyorugiTaskEntity::class,
        Students::class
    ],
    version = 16,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentsDao(): StudentsDao
    abstract fun studentDao(): StudentDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun gradeDao(): GradeDao
    abstract fun trainingPlanDao(): TrainingPlanDao
    abstract fun examDao(): ExamDao
    abstract fun coachSettingsDao(): CoachSettingsDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun scheduleSlotDao(): ScheduleSlotDao
    abstract fun paymentDao(): PaymentDao
    abstract fun homeworkSubmissionDao(): HomeworkSubmissionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun libraryItemDao(): LibraryItemDao
    abstract fun clubEventDao(): ClubEventDao
    abstract fun kyorugiPlanDao(): KyorugiPlanDao
}
