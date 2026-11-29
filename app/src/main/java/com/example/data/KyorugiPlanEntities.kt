package com.example.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * 1. Модель этапа (Фазы) 12-недельного плана кёруги WT:
 * - Фаза 1: Базовая (Недели 1–4)
 * - Фаза 2: Развивающая (Недели 5–8)
 * - Фаза 3: Пиковая / Соревновательная (Недели 9–12)
 */
@Entity(tableName = "kyorugi_phases")
data class KyorugiPhaseEntity(
    @PrimaryKey val phaseNumber: Int, // 1, 2, 3
    val title: String, // "Фаза 1 — Базовая"
    val weeksRange: String, // "Недели 1-4"
    val focus: String, // Ключевой акцент этапа
    val intensity: String, // "Низкая - Средняя", "Средняя - Средне-высокая", "Высокая - Пик / Тест"
    val colorHex: Long, // 0xFF2563EB (синий), 0xFFD97706 (янтарный), 0xFFDC2626 (красный)
    val description: String = "" // Подробная концепция этапа
)

/**
 * 2. Модель недели тренировочного цикла (1..12):
 * Содержит периодизацию, интенсивность, флаги чекпоинтов, темы для групп А и Б,
 * а также статус прохождения и персональные заметки тренера.
 */
@Entity(
    tableName = "kyorugi_weeks",
    foreignKeys = [
        ForeignKey(
            entity = KyorugiPhaseEntity::class,
            parentColumns = ["phaseNumber"],
            childColumns = ["phaseNumber"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["phaseNumber"])]
)
data class KyorugiWeekEntity(
    @PrimaryKey val weekNumber: Int, // 1..12
    val phaseNumber: Int, // 1, 2, 3
    val title: String, // "Неделя 1: Диагностика и базовый видеоконтроль"
    val intensity: String, // "Низкая", "Средняя", "Высокая", "Пик / Тест"
    val isCheckpoint: Boolean = false,
    val checkpointTitle: String? = null,
    val checkpointDescription: String? = null,
    val groupATheme: String, // Методическая цель для Группы А (5-8 лет)
    val groupBTheme: String, // Методическая цель для Группы Б (от 8 лет)
    val status: String = "NOT_STARTED", // "NOT_STARTED", "IN_PROGRESS", "COMPLETED"
    val coachNotes: String = "", // Заметки Сабомнима по неделе
    val checkpointFrontLegPercentage: Int? = null, // Замеренная метрика % передней ноги
    val checkpointCompleted: Boolean = false // Отметка прохождения видео-чекпоинта
)

/**
 * 3. Модель тренировочных задач для Групп А и Б:
 * Хранит конкретные упражнения, станции и методические задания,
 * разделенные по группам (Группа А: 5-8 лет, Группа Б: от 8 лет)
 * и дням недели (Понедельник, Среда, Пятница).
 */
@Entity(
    tableName = "kyorugi_tasks",
    foreignKeys = [
        ForeignKey(
            entity = KyorugiWeekEntity::class,
            parentColumns = ["weekNumber"],
            childColumns = ["weekNumber"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["weekNumber"]),
        Index(value = ["targetGroup"]),
        Index(value = ["dayOfWeek"])
    ]
)
data class KyorugiTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val weekNumber: Int, // 1..12
    val targetGroup: String, // "GROUP_A" (5-8 лет) или "GROUP_B" (от 8 лет)
    val dayOfWeek: String, // "MONDAY", "WEDNESDAY", "FRIDAY"
    val title: String, // Название задания (например: "Игровая ОФП и баланс", "Изоляция задней ноги")
    val exerciseDescription: String, // Пошаговый регламент упражнения
    val stationType: String = "Общее", // "Разминка", "Лапы", "Жилеты", "Координация", "Кондиция", "Спарринг", "Заминка"
    val durationMinutes: Int = 25, // Продолжительность блока
    val isCompleted: Boolean = false, // Отметка выполнения
    val coachFeedback: String = "" // Комментарий тренера по итогам отработки
)

/**
 * Связанная модель: Неделя со всеми её задачами для групп А и Б
 */
data class KyorugiWeekWithTasks(
    @Embedded val week: KyorugiWeekEntity,
    @Relation(
        parentColumn = "weekNumber",
        entityColumn = "weekNumber"
    )
    val tasks: List<KyorugiTaskEntity>
)

/**
 * Связанная модель: Этап (Фаза) со всеми входящими в него неделями
 */
data class KyorugiPhaseWithWeeks(
    @Embedded val phase: KyorugiPhaseEntity,
    @Relation(
        parentColumn = "phaseNumber",
        entityColumn = "phaseNumber"
    )
    val weeks: List<KyorugiWeekEntity>
)

/**
 * DAO для реактивного доступа к 12-недельному плану кёруги в Room
 */
@Dao
interface KyorugiPlanDao {

    // --- Фазы (Этапы) ---
    @Query("SELECT * FROM kyorugi_phases ORDER BY phaseNumber ASC")
    fun getAllPhases(): Flow<List<KyorugiPhaseEntity>>

    @Query("SELECT * FROM kyorugi_phases WHERE phaseNumber = :phaseNumber")
    suspend fun getPhaseByNumber(phaseNumber: Int): KyorugiPhaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhases(phases: List<KyorugiPhaseEntity>)

    // --- Недели ---
    @Query("SELECT * FROM kyorugi_weeks ORDER BY weekNumber ASC")
    fun getAllWeeks(): Flow<List<KyorugiWeekEntity>>

    @Query("SELECT * FROM kyorugi_weeks WHERE phaseNumber = :phaseNumber ORDER BY weekNumber ASC")
    fun getWeeksForPhase(phaseNumber: Int): Flow<List<KyorugiWeekEntity>>

    @Query("SELECT * FROM kyorugi_weeks WHERE weekNumber = :weekNumber")
    suspend fun getWeekByNumber(weekNumber: Int): KyorugiWeekEntity?

    @Query("SELECT * FROM kyorugi_weeks WHERE weekNumber = :weekNumber")
    fun getWeekByNumberFlow(weekNumber: Int): Flow<KyorugiWeekEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeks(weeks: List<KyorugiWeekEntity>)

    @Query("UPDATE kyorugi_weeks SET status = :status, coachNotes = :notes WHERE weekNumber = :weekNumber")
    suspend fun updateWeekStatusAndNotes(weekNumber: Int, status: String, notes: String)

    @Query("UPDATE kyorugi_weeks SET checkpointCompleted = :completed, checkpointFrontLegPercentage = :frontLegPct WHERE weekNumber = :weekNumber")
    suspend fun updateCheckpointMetrics(weekNumber: Int, completed: Boolean, frontLegPct: Int?)

    // --- Задачи для групп А и Б ---
    @Query("SELECT * FROM kyorugi_tasks ORDER BY weekNumber ASC, dayOfWeek ASC, targetGroup ASC, id ASC")
    fun getAllTasks(): Flow<List<KyorugiTaskEntity>>

    @Query("SELECT * FROM kyorugi_tasks WHERE weekNumber = :weekNumber ORDER BY dayOfWeek ASC, targetGroup ASC")
    fun getTasksForWeek(weekNumber: Int): Flow<List<KyorugiTaskEntity>>

    @Query("SELECT * FROM kyorugi_tasks WHERE weekNumber = :weekNumber AND targetGroup = :targetGroup ORDER BY dayOfWeek ASC")
    fun getTasksForWeekAndGroup(weekNumber: Int, targetGroup: String): Flow<List<KyorugiTaskEntity>>

    @Query("SELECT * FROM kyorugi_tasks WHERE weekNumber = :weekNumber AND dayOfWeek = :dayOfWeek ORDER BY targetGroup ASC")
    fun getTasksForWeekAndDay(weekNumber: Int, dayOfWeek: String): Flow<List<KyorugiTaskEntity>>

    @Query("SELECT * FROM kyorugi_tasks WHERE weekNumber = :weekNumber AND dayOfWeek = :dayOfWeek AND targetGroup = :targetGroup")
    fun getTasksForWeekDayAndGroup(weekNumber: Int, dayOfWeek: String, targetGroup: String): Flow<List<KyorugiTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<KyorugiTaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: KyorugiTaskEntity): Long

    @Query("UPDATE kyorugi_tasks SET isCompleted = :isCompleted, coachFeedback = :coachFeedback WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Int, isCompleted: Boolean, coachFeedback: String = "")

    @Query("UPDATE kyorugi_tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun toggleTaskCompletion(taskId: Int, isCompleted: Boolean)

    @Query("DELETE FROM kyorugi_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Int)

    // --- Отношения (Relations) ---
    @Transaction
    @Query("SELECT * FROM kyorugi_weeks WHERE weekNumber = :weekNumber")
    fun getWeekWithTasks(weekNumber: Int): Flow<KyorugiWeekWithTasks?>

    @Transaction
    @Query("SELECT * FROM kyorugi_weeks ORDER BY weekNumber ASC")
    fun getAllWeeksWithTasks(): Flow<List<KyorugiWeekWithTasks>>

    @Transaction
    @Query("SELECT * FROM kyorugi_phases ORDER BY phaseNumber ASC")
    fun getAllPhasesWithWeeks(): Flow<List<KyorugiPhaseWithWeeks>>

    // --- Сервисные методы ---
    @Query("SELECT COUNT(*) FROM kyorugi_weeks")
    suspend fun getWeeksCount(): Int

    @Query("DELETE FROM kyorugi_tasks")
    suspend fun clearAllTasks()

    @Query("DELETE FROM kyorugi_weeks")
    suspend fun clearAllWeeks()

    @Query("DELETE FROM kyorugi_phases")
    suspend fun clearAllPhases()
}
