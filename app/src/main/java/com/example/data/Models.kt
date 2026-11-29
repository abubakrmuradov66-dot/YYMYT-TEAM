package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int = 0,
    val belt: String, // Белый, Жёлтый, Оранжевый, Зелёный, Синий, Красный, 1 Дан, 2 Дан, 3 Дан
    val parentName: String,
    val parentPhone: String,
    val parentPassword: String,
    val isSubscriptionPaid: Boolean,
    val subscriptionPaidDate: Long, // timestamp
    val achievements: String, // comma-separated or custom
    val notes: String,
    val injuries: String,
    val avatarUri: String = "",
    val secondaryPhone: String = "",
    val rank: String = "", // Гып / Дан разряд (e.g., "10 Гып", "8 Гып", "1 Дан")
    val beltProgress: Int = 0, // Прогресс до следующего пояса (0-100%)
    val heightCm: Double = 0.0, // Рост в см (например 135.0)
    val weightKg: Double = 0.0, // Вес в кг (например 32.5)
    val birthDate: String = "", // Дата рождения (ДД.ММ.ГГГГ или ГГГГ-ММ-ДД)
    val ageCategory: String = "", // "Дети (6-9 лет)", "Младшие кадеты (10-11 лет)", "Кадеты (12-14 лет)", "Юниоры (15-17 лет)", "Взрослые (18+ лет)"
    val weightCategory: String = "" // e.g. "-33 кг", "-37 кг", "-41 кг", "+65 кг"
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val date: String, // YYYY-MM-DD
    val isPresent: Boolean
)

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val date: String, // YYYY-MM-DD
    val technique: Int, // 1-5
    val physical: Int, // 1-5
    val sparring: Int, // 1-5
    val poomsae: Int, // 1-5
    val discipline: Int, // 1-5
    val kicks: Int, // 1-5
    val defense: Int // 1-5
)

@Entity(tableName = "training_plans")
data class TrainingPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val warmup: Int, // minutes
    val stretching: Int, // minutes
    val technique: Int, // minutes
    val poomsae: Int, // minutes
    val sparring: Int, // minutes
    val strength: Int, // minutes
    val cooldown: Int, // minutes
    val notes: String,
    val focusPillars: String = "", // e.g. "Step, Центр, Апаль"
    val behavioralPrinciple: String = "" // e.g. "Благодарность, Этикет, Терпение, Стыдливость"
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val fromBelt: String,
    val toBelt: String,
    val date: String, // YYYY-MM-DD
    val isPassed: Boolean,
    val techniqueGrade: String = "A",
    val sparringGrade: String = "A",
    val physicalGrade: String = "A",
    val disciplineGrade: String = "A"
)

@Entity(tableName = "coach_settings")
data class CoachSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val coachPassword: String = ""
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val content: String,
    val date: String,
    val priority: String, // "Срочно", "Важно", "Информация"
    val category: String = "Общее" // "Тренировки", "Мероприятия", "Соревнования", "Общее"
)

@Entity(tableName = "schedule_slots")
data class ScheduleSlotEntity(
    @PrimaryKey val id: Int,
    val dayOfWeek: String, // "Понедельник", "Среда", "Пятница", "Суббота"
    val time: String,
    val groupName: String,
    val isCancelled: Boolean = false,
    val cancelReason: String = ""
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val month: String, // format "YYYY-MM" (e.g. "2026-07")
    val amount: Double,
    val status: String, // "Оплачено" or "В ожидании"
    val datePaid: String = "" // Optional, e.g. "2026-07-04" or "" if pending
)

@Entity(tableName = "homework_submissions")
data class HomeworkSubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val date: String, // YYYY-MM-DD
    val variant: String, // "Boy" or "Girl"
    val task1Completed: Boolean,
    val task2Completed: Boolean,
    val task3Completed: Boolean,
    val submittedAt: Long,
    val gratitudeCompleted: Boolean = false,
    val etiquetteCompleted: Boolean = false,
    val patienceCompleted: Boolean = false,
    val modestyCompleted: Boolean = false,
    val championPillarsCompleted: String = "",
    val notes: String = ""
)

data class ChampionPillar(
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val tacticalGoal: String,
    val homeworkExercise: String,
    val iconName: String,
    val tag: String
)

data class BehavioralPrinciple(
    val id: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val lifeApplication: String,
    val trainingApplication: String,
    val dailyCheck: String,
    val icon: String
)

object TaekwondoPhilosophy {
    val BEHAVIORAL_PRINCIPLES = listOf(
        BehavioralPrinciple(
            id = 1,
            title = "Благодарность (감사 - Kamsa)",
            subtitle = "Уважение к родителям, тренеру и залу",
            description = "Основа характера чемпиона. Осознание труда родителей, вкладывающих силы в развитие ребенка, и наставничества тренера.",
            lifeApplication = "Ежедневно говорить «Спасибо» родителям, помогать по дому без напоминаний, ценить пищу и заботу.",
            trainingApplication = "Искренний поклон (Чарёт Кённэ) при входе в додянг, тренеру и спарринг-партнеру после каждого раунда.",
            dailyCheck = "Поблагодарил родителей и тренера сегодня",
            icon = "🙏"
        ),
        BehavioralPrinciple(
            id = 2,
            title = "Этикет (예의 - Ye-Ui)",
            subtitle = "Вежливость, порядок и скромность манер",
            description = "Внешнее проявление внутренней силы. Порядок в вещах, чистота формы (добок), вежливая и почтительная речь.",
            lifeApplication = "Приветствовать старших первыми, аккуратно складывать свои вещи и форму, убирать за собой.",
            trainingApplication = "Идеально чистый и отглаженный добок, завязанный пояс, тишина и внимание во время объяснения тренера.",
            dailyCheck = "Соблюдал вежливость и аккуратно сложил добок",
            icon = "🥋"
        ),
        BehavioralPrinciple(
            id = 3,
            title = "Терпение (인내 - In-Nae)",
            subtitle = "Выдержка, преодоление усталости и лени",
            description = "Способность терпеть физическую нагрузку, боль от растяжки, преодолевать неудачи и продолжать упорно трудиться.",
            lifeApplication = "Не бросать сложные школьные уроки, не капризничать, доводить начатое дело до конца.",
            trainingApplication = "Терпеть растяжку, не опускать руки во время усталости, стоять в стойке до команды тренера.",
            dailyCheck = "Проявил терпение и преодолел лень/усталость",
            icon = "🧘"
        ),
        BehavioralPrinciple(
            id = 4,
            title = "Стыдливость (염치 - Yom-Chi)",
            subtitle = "Совесть, честность перед собой и тренером",
            description = "Умение отличать правильное от неправильного, чувство стыда за обман, лень или недоделанную работу.",
            lifeApplication = "Быть честным с родителями, не скрывать правду, признавать свои ошибки и исправлять их.",
            trainingApplication = "Делать каждое повторение ударов в полную силу, не сачковать, когда тренер не смотрит.",
            dailyCheck = "Тренировался и вел себя честно, на 100% отдачи",
            icon = "🛡️"
        )
    )

    val CHAMPION_PILLARS = listOf(
        ChampionPillar(
            id = 1,
            title = "1. Понимание (Тактическое мышление)",
            subtitle = "Оценка дистанции, момента и поведения",
            description = "Умение читать намерения соперника, видеть его ритм, предугадывать начало атаки и наказывать за малейшие тактические ошибки.",
            tacticalGoal = "Контроль тайминга: бить не просто быстро, а в нужную долю секунды.",
            homeworkExercise = "Анализ боев чемпионов мира (15 мин видео) или бой с тенью с мысленным моделированием соперника.",
            iconName = "Psychology",
            tag = "Тактика"
        ),
        ChampionPillar(
            id = 2,
            title = "2. Step (Работа ног)",
            subtitle = "Челнок, смена углов и взрывные входы",
            description = "Непрерывное пружинистое перемещение на носках, смена боевых углов, мгновенный разрыв и сокращение дистанции.",
            tacticalGoal = "Быть неуловимой мишенью и всегда готовым к взрыву.",
            homeworkExercise = "3 раунда по 2 минуты: челнок (степ) с непрерывной сменой стоек и взрывным выпадом.",
            iconName = "DirectionsRun",
            tag = "Мобильность"
        ),
        ChampionPillar(
            id = 3,
            title = "3. Центр (Контроль додянга)",
            subtitle = "Доминирование в центре площадки",
            description = "Занятие центра додянга позволяет диктовать темп боя, оттеснять соперника к краю, вынуждая его паниковать и получать штрафы (гамджом).",
            tacticalGoal = "Владеешь центром — владеешь ходом всего поединка.",
            homeworkExercise = "Упражнение на выталкивание и контроль позиции: удержание воображаемого центра комнаты при маневрах.",
            iconName = "ControlCamera",
            tag = "Позиция"
        ),
        ChampionPillar(
            id = 4,
            title = "4. Атака — Защита — Атака",
            subtitle = "Контратакующая серийная игра",
            description = "Никогда не останавливаться после первого удара! После атаки мгновенно выстроить блок или уклониться и нанести контратакующий удар.",
            tacticalGoal = "Спровоцировать соперника, защититься от его ответа и сокрушить повторной атакой.",
            homeworkExercise = "Связка: Дольо-чаги (передняя) -> уклон/отскок -> Двит-чаги (навстречу) или Нерио-чаги (серия из 30 повторений).",
            iconName = "FlashOn",
            tag = "Связки"
        ),
        ChampionPillar(
            id = 5,
            title = "5. Пальгаги (Техника ног)",
            subtitle = "Чистота, хлесткость и вариативность ударов",
            description = "Абсолютная точность траектории, скорость выноса колена и щелчок стопы: одиночные, серийные, с разворотом (дви-чаги, твит-хурио) и в прыжке.",
            tacticalGoal = "Идеальная биомеханика удара — максимальный балл на электронных протекторах.",
            homeworkExercise = "Медленный вынос и фиксация ноги на уровне головы у стены по 20 сек на каждую ногу + 50 хлестких махов.",
            iconName = "SportsMartialArts",
            tag = "Техника"
        ),
        ChampionPillar(
            id = 6,
            title = "6. Клинч (Ближний бой)",
            subtitle = "Борьба вплотную и толчки по правилам WT",
            description = "Умение работать в тесном контакте: выходы из клинча со скрытым ударом в корпус/голову, контролируемый толчок двумя руками и удар с передней ноги.",
            tacticalGoal = "Не застаиваться в клинче, а использовать его для неожиданного набора очков.",
            homeworkExercise = "Имитация клинча: толчок с шагом назад и мгновенный вынос передней ноги в голову (40 повторений).",
            iconName = "Shield",
            tag = "Клинч"
        ),
        ChampionPillar(
            id = 7,
            title = "7. Работа передней ногой (Апаль - Клинч - Апаль)",
            subtitle = "Передняя нога как «двойной джеб» современного WT",
            description = "Постоянное фехтование передней ногой (Cut kick / Hook kick), удержание соперника на дистанции, удар на опережение и развитие после клинча.",
            tacticalGoal = "Передняя нога постоянно угрожает сопернику и не дает ему начать атаку.",
            homeworkExercise = "Работа передней ногой без касания пола: серия из 5 ударов (Кат -> Дольо -> Нерио -> Кат) x 10 подходов.",
            iconName = "SportsKabaddi",
            tag = "Апаль (WT)"
        )
    )
}

@Entity(tableName = "parent_notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: String, // YYYY-MM-DD
    val type: String, // "Турнир", "Расписание", "Срочно", "Общее"
    val isRead: Boolean = false,
    val targetGroupId: String = "all" // "all", "beginners", "advanced"
)

@Entity(tableName = "library_items")
data class LibraryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val type: String, // "Видео", "PDF", "Правила"
    val url: String = "", // e.g., YouTube URL, PDF Drive link, etc.
    val category: String = "Общее", // "Для учеников", "Для родителей", "Техника", "Соревнования"
    val addedDate: String = "", // YYYY-MM-DD
    val isPinned: Boolean = false
)

@Entity(tableName = "club_events")
data class ClubEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val type: String, // "Турнир", "Аттестация", "Мероприятие"
    val date: String, // YYYY-MM-DD
    val time: String = "", // HH:MM
    val location: String = "",
    val organizer: String = "YMYT CLUB",
    val status: String = "Предстоящее" // "Предстоящее", "Прошедшее", "Отменено"
)



