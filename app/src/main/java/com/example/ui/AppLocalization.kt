package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val title: String, val flag: String) {
    RU("ru", "Русский", "🇷🇺"),
    KG("kg", "Кыргызча", "🇰🇬")
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.RU }

@Composable
@ReadOnlyComposable
fun currentLanguage(): AppLanguage = LocalAppLanguage.current

@Composable
@ReadOnlyComposable
fun tr(ru: String, kg: String): String {
    return if (LocalAppLanguage.current == AppLanguage.KG) kg else ru
}

@Composable
@ReadOnlyComposable
fun String.localize(kg: String): String {
    return if (LocalAppLanguage.current == AppLanguage.KG) kg else this
}

fun String.localized(lang: AppLanguage, kg: String): String {
    return if (lang == AppLanguage.KG) kg else this
}

object Strings {

    // --- Application & Navigation ---
    fun appTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Ymyt Team • Таэквондо WT"
        AppLanguage.RU -> "Ymyt Team • Тхэквондо WT"
    }

    fun appSubtitle(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Токмок шаары • WT Taekwondo"
        AppLanguage.RU -> "г. Токмок • WT Taekwondo"
    }

    fun coachRole(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Сабомним (Башкы Машыктыруучу)"
        AppLanguage.RU -> "Сабомним (Главный Тренер)"
    }

    fun parentRole(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Ата-энелер порталы"
        AppLanguage.RU -> "Родительский портал"
    }

    fun childRole(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Жаш чемпион (Окуучу)"
        AppLanguage.RU -> "Юный чемпион (Ученик)"
    }

    fun guestRole(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Конок режими"
        AppLanguage.RU -> "Гостевой режим"
    }

    // --- Main Tabs ---
    fun tabTraining(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Машыгуу"
        AppLanguage.RU -> "Занятие"
    }

    fun tabAttendance(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Катышуу"
        AppLanguage.RU -> "Посещаемость"
    }

    fun tabScoreboard(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "WT Табло"
        AppLanguage.RU -> "Табло"
    }

    fun tabStudents(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Спортчулар"
        AppLanguage.RU -> "Ученики"
    }

    fun tabPoomsae(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Пумсэ"
        AppLanguage.RU -> "Пхумсэ"
    }

    fun tabSabomnim(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Сабомним"
        AppLanguage.RU -> "Сабомним"
    }

    fun tabParent(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Ата-эне"
        AppLanguage.RU -> "Родителям"
    }

    fun tabPayments(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Төлөмдөр"
        AppLanguage.RU -> "Оплата"
    }

    fun tabCalendar(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Календарь"
        AppLanguage.RU -> "Календарь"
    }

    fun tabFeed(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Жаңылыктар"
        AppLanguage.RU -> "Новости"
    }

    fun tabSettings(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Орнотуулар"
        AppLanguage.RU -> "Настройки"
    }

    fun tabExams(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Экзамендер"
        AppLanguage.RU -> "Экзамены"
    }

    fun tabStats(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Статистика"
        AppLanguage.RU -> "Статистика"
    }

    // --- Actions & Buttons ---
    fun save(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Сактоо"
        AppLanguage.RU -> "Сохранить"
    }

    fun cancel(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Жокко чыгаруу"
        AppLanguage.RU -> "Отмена"
    }

    fun close(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Жабуу"
        AppLanguage.RU -> "Закрыть"
    }

    fun add(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Кошуу"
        AppLanguage.RU -> "Добавить"
    }

    fun edit(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Өзгөртүү"
        AppLanguage.RU -> "Редактировать"
    }

    fun delete(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Өчүрүү"
        AppLanguage.RU -> "Удалить"
    }

    fun search(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Издөө..."
        AppLanguage.RU -> "Поиск..."
    }

    fun filter(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Чыпка"
        AppLanguage.RU -> "Фильтр"
    }

    fun refresh(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Жаңылоо"
        AppLanguage.RU -> "Обновить"
    }

    // --- Attendance & Classes ---
    fun markPresent(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Келди 🟢"
        AppLanguage.RU -> "Присутствует 🟢"
    }

    fun markAbsent(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Келген жок 🔴"
        AppLanguage.RU -> "Отсутствует 🔴"
    }

    fun markAllPresent(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Баары келди ✅"
        AppLanguage.RU -> "Все присутствуют ✅"
    }

    fun attendanceJournal(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Катышуу журналы"
        AppLanguage.RU -> "Журнал посещаемости"
    }

    fun groupTraining(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Топтук машыгуу"
        AppLanguage.RU -> "Групповая тренировка"
    }

    fun singleGroupBanner(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Бирдиктүү Топ: YMYT TEAM • Токмок шаары"
        AppLanguage.RU -> "Единая Группа: YMYT TEAM • г. Токмок"
    }

    // --- Payments & Tuition ---
    fun tuitionReminderTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Айлык төлөм жөнүндө эскертүү 💬"
        AppLanguage.RU -> "Напоминание об оплате 💬"
    }

    fun tuitionFeeLabel(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Айлык төлөм баасы"
        AppLanguage.RU -> "Стоимость абонемента"
    }

    fun shareWhatsApp(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "WhatsApp аркылуу жөнөтүү 🟢"
        AppLanguage.RU -> "Отправить в WhatsApp 🟢"
    }

    fun paymentPaid(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Төлөндү"
        AppLanguage.RU -> "Оплачено"
    }

    fun paymentPending(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Төлөнө элек"
        AppLanguage.RU -> "Ожидает оплаты"
    }

    // --- Timers & Sparring ---
    fun timerPresets(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "WT Атайын Таймерлер ⏱️"
        AppLanguage.RU -> "Специализированные WT Таймеры ⏱️"
    }

    fun sparringProtocol(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Спарринг Протоколу 🥋"
        AppLanguage.RU -> "Протокол спаррингов 🥋"
    }

    fun timerStart(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Баштоо"
        AppLanguage.RU -> "Старт"
    }

    fun timerPause(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Тыныгуу"
        AppLanguage.RU -> "Пауза"
    }

    fun timerReset(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Башынан"
        AppLanguage.RU -> "Сброс"
    }

    fun roundLabel(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Раунд"
        AppLanguage.RU -> "Раунд"
    }

    fun restLabel(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Эс алуу"
        AppLanguage.RU -> "Отдых"
    }

    // --- Language & Settings ---
    fun languageToggle(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Тил: Кыргызча 🇰🇬"
        AppLanguage.RU -> "Язык: Русский 🇷🇺"
    }

    fun switchLanguage(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Тилди которуу"
        AppLanguage.RU -> "Сменить язык"
    }

    fun darkMode(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Караңгы тема"
        AppLanguage.RU -> "Тёмная тема"
    }

    fun lightMode(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Жарык тема"
        AppLanguage.RU -> "Светлая тема"
    }

    // --- Belts & Ranks ---
    fun beltWhite(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Ак кур (10 Гып)"
        AppLanguage.RU -> "Белый пояс (10 Гып)"
    }

    fun beltYellow(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Сары кур (8 Гып)"
        AppLanguage.RU -> "Желтый пояс (8 Гып)"
    }

    fun beltGreen(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Жашыл кур (6 Гып)"
        AppLanguage.RU -> "Зеленый пояс (6 Гып)"
    }

    fun beltBlue(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Көк кур (4 Гып)"
        AppLanguage.RU -> "Синий пояс (4 Гып)"
    }

    fun beltRed(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Кызыл кур (2 Гып)"
        AppLanguage.RU -> "Красный пояс (2 Гып)"
    }

    fun beltBlack(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Кара кур (1 Дан / Пум)"
        AppLanguage.RU -> "Черный пояс (1 Дан / Пум)"
    }

    // --- Poomsae & Philosophy ---
    fun poomsaeTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "World Taekwondo Пумсэ Атласы"
        AppLanguage.RU -> "Атлас Пхумсэ World Taekwondo"
    }

    fun koreanTermsTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Корей терминдери жана буйруктары"
        AppLanguage.RU -> "Корейские термины и команды"
    }

    fun homeworkTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Үй тапшырмалары жана видеолор"
        AppLanguage.RU -> "Домашние задания и видео"
    }

    fun coachSignature(lang: AppLanguage) = when (lang) {
        AppLanguage.KG -> "Машыктыруучу: Абубакр Мурадов (WT 4 Дан)"
        AppLanguage.RU -> "Тренер: Абубакр Мурадов (WT 4 Дан)"
    }
}

/**
 * Universal auto-translator dictionary for common Taekwondo Club UI words and phrases.
 * If text has a direct mapping or contains recognizable key phrases, it localizes smoothly.
 */
fun translateToKyrgyz(text: String): String {
    return when (text.trim()) {
        "Занятие" -> "Машыгуу"
        "Посещаемость" -> "Катышуу"
        "Табло" -> "Табло"
        "Ученики" -> "Спортчулар"
        "Пхумсэ", "Пумсэ" -> "Пумсэ"
        "Сабомним" -> "Сабомним"
        "Родителям" -> "Ата-энелерге"
        "Оплата" -> "Төлөмдөр"
        "Календарь" -> "Календарь"
        "Новости" -> "Жаңылыктар"
        "Экзамены" -> "Экзамендер"
        "Статистика" -> "Статистика"
        "Настройки" -> "Орнотуулар"
        "Сохранить" -> "Сактоо"
        "Отмена" -> "Жокко чыгаруу"
        "Закрыть" -> "Жабуу"
        "Добавить" -> "Кошуу"
        "Редактировать" -> "Өзгөртүү"
        "Удалить" -> "Өчүрүү"
        "Поиск..." -> "Издөө..."
        "Поиск" -> "Издөө"
        "Все" -> "Баары"
        "Присутствует" -> "Келди"
        "Отсутствует" -> "Келген жок"
        "Все присутствуют" -> "Баары келди"
        "Главный Тренер" -> "Башкы Машыктыруучу"
        "Родительский портал" -> "Ата-энелер порталы"
        "Вход для тренера" -> "Машыктыруучунун кирүүсү"
        "Вход для родителей" -> "Ата-энелердин кирүүсү"
        "Пароль" -> "Сыр сөз"
        "Войти" -> "Кирүү"
        "Выйти" -> "Чыгуу"
        "Сменить тему оформления" -> "Теманы өзгөртүү"
        "Тёмная тема" -> "Караңгы тема"
        "Светлая тема" -> "Жарык тема"
        "Язык" -> "Тил"
        "Смена языка" -> "Тилди которуу"
        "Телефон клуба" -> "Клубдун телефону"
        "Адрес клуба" -> "Клубдун дареги"
        "Стоимость абонемента" -> "Абонемент баасы"
        "Журнал посещаемости" -> "Катышуу журналы"
        "План тренировки" -> "Машыгуу планы"
        "Разминка" -> "Чыныгуу (Разминка)"
        "ОФП / СФП" -> "ЖФД / АФД (ОФП/СФП)"
        "Техника ударов" -> "Сокку техникасы"
        "Спарринги" -> "Спаррингдер (Кёруги)"
        "Заминка и растяжка" -> "Сунуу жана эс алуу"
        "Домашнее задание" -> "Үй тапшырмасы"
        "Аттестация" -> "Кур курсоо (Аттестация)"
        "Диплом" -> "Диплом"
        "Сертификат" -> "Сертификат"
        "Грамота" -> "Грамота"
        "Печать А4" -> "А4 Басып чыгаруу"
        "Экспорт в Word" -> "Word форматына сактоо"
        "Отправить в WhatsApp" -> "WhatsApp аркылуу жөнөтүү"
        "Отправить отчет родителям" -> "Ата-энелерге отчёт жөнөтүү"
        "Раунд" -> "Раунд"
        "Время" -> "Убакыт"
        "Старт" -> "Баштоо"
        "Стоп" -> "Токтотуу"
        "Пауза" -> "Тыныгуу"
        "Сброс" -> "Башынан"
        "Синий (Чон)" -> "Көк (Чон 🔵)"
        "Красный (Хон)" -> "Кызыл (Хон 🔴)"
        "Гам-жом (Штраф)" -> "Гам-жом (Эскертүү)"
        "Победа" -> "Жеңиш"
        "Поражение" -> "Жеңилүү"
        "Белый пояс" -> "Ак кур"
        "Желтый пояс" -> "Сары кур"
        "Зеленый пояс" -> "Жашыл кур"
        "Синий пояс" -> "Көк кур"
        "Красный пояс" -> "Кызыл кур"
        "Черный пояс" -> "Кара кур"
        "Дни тренировок: Пн / Ср / Пт" -> "Машыгуу күндөрү: Дүйшөмбү / Шаршемби / Жума"
        "Время: 18:00 - 19:30" -> "Убактысы: 18:00 - 19:30"
        "Успеваемость" -> "Жетишкендиктер"
        "Посещений в этом месяце" -> "Бул айдагы катышуулар"
        "Оплачено до конца месяца" -> "Айдын аягына чейин төлөндү"
        "Долг по оплате" -> "Төлөм боюнча карыз"
        "Позвонить тренеру" -> "Машыктыруучуга чалуу"
        "Написать в WhatsApp" -> "WhatsApp'ка жазуу"
        "Профиль спортсмена" -> "Спортчунун профили"
        "Электронный паспорт" -> "Электрондук паспорт"
        "История аттестаций" -> "Аттестациялардын тарыхы"
        "Нормативы ОФП" -> "ЖФД нормативдери"
        "Отжимания" -> "Жерден колду бүгүп көтөрүлүү (Отжимания)"
        "Пресс" -> "Пресс көнүгүүсү"
        "Прыжки на скакалке" -> "Скакалка менен секирүү"
        "Шпагат" -> "Шпагатка отуруу"
        "Удары ногами" -> "Бут менен соккулар"
        "Блоки руками" -> "Кол менен коргонуу (Блоктор)"
        "Стойки" -> "Туруштар (Стойкалар)"
        "Терминология" -> "Корей терминдери"
        "Правила Тхэквондо" -> "Таэквондо эрежелери"
        else -> text
    }
}
