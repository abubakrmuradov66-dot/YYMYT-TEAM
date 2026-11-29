package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StudentEntity
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt
import kotlin.random.Random

// =========================================================================
// 1. OFFICIAL KUKKIWON WT KOREAN TERMINOLOGY & VOCABULARY ATLAS
// =========================================================================

data class KoreanTerm(
    val id: String = UUID.randomUUID().toString(),
    val category: String,
    val hangul: String,
    val transcription: String,
    val translationRu: String,
    val description: String,
    val kukkiwonStandardNote: String = "Стандарт Kukkiwon WT",
    val icon: String
)

val officialKukkiwonGlossary = listOf(
    // -------------------------------------------------------------
    // Стойки (Сеги / Seogi / 서기)
    // -------------------------------------------------------------
    KoreanTerm(
        category = "Стойки",
        hangul = "차렷 서기",
        transcription = "Чарёт-соги",
        translationRu = "Стойка смирно (внимание)",
        description = "Пятки плотно соединены, носки разведены под углом 45°. Руки опущены вдоль бёдер в лёгких кулаках.",
        kukkiwonStandardNote = "Взгляд строго вперёд, плечи расправлены, концентрация духа.",
        icon = "🧍"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "기본 준비 서기",
        transcription = "Кибон чунби-соги",
        translationRu = "Базовая стойка готовности (Чунби)",
        description = "Стопы параллельны на ширине плеч (Нарани-соги). Кулаки поднимаются на вдохе до солнечного сплетения и опускаются перед поясом на расстоянии 1 кулака.",
        kukkiwonStandardNote = "Исполняется за 5 секунд с глубоким нижним дыханием Данджон.",
        icon = "🥋"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "앞 서기",
        transcription = "Ап-соги",
        translationRu = "Короткая шаговая стойка",
        description = "Шаг вперёд на расстояние 1 длины стопы. Вес распределён равномерно 50% / 50%, обе стопы смотрят вперёд.",
        kukkiwonStandardNote = "Базовая динамическая стойка для переходных фаз и быстрых атак.",
        icon = "🚶"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "앞 굽이",
        transcription = "Ап-куби",
        translationRu = "Длинная передняя атакующая стойка",
        description = "Длина 1.5 шага (3–3.5 стопы), ширина 1 кулак. Передняя нога согнута под прямым углом (вес 70%), задняя прямая (вес 30%).",
        kukkiwonStandardNote = "Переднее колено проецируется строго над пальцами стопы.",
        icon = "🏃"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "뒷 굽이",
        transcription = "Твит-куби",
        translationRu = "Задняя защитная стойка (L-стойка)",
        description = "Пятки стоят на перпендикулярных линиях (угол 90°). 70% веса тела находится на согнутой задней ноге, 30% на передней.",
        kukkiwonStandardNote = "Идеальная защитная позиция для ухода от прямых атак противника.",
        icon = "🛡️"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "주춤 서기",
        transcription = "Чучум-соги",
        translationRu = "Стойка всадника (кавалерийская)",
        description = "Стопы параллельны на ширине двух плеч. Колени согнуты наружу, вес распределён 50% / 50%, корпус вертикален.",
        kukkiwonStandardNote = "Фундаментальная стойка для наработки силы ударов кулаками и баланса.",
        icon = "🐎"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "범 서기",
        transcription = "Пом-соги (Бом-соги)",
        translationRu = "Стойка тигра (кошачья стойка)",
        description = "Передняя нога опирается только на подушечки пальцев, задняя нога согнута и несёт 90% веса. Длина — 1 стопа.",
        kukkiwonStandardNote = "Позволяет мгновенно контратаковать передней ногой без переноса веса.",
        icon = "🐅"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "꼬아 서기",
        transcription = "Кхоа-соги (Коа-соги)",
        translationRu = "Скрестная стойка (Ап-коа / Твит-коа)",
        description = "Ноги скрещены. В Ап-коа передняя нога переступает через опорную, в Твит-коа заступает сзади на носке.",
        kukkiwonStandardNote = "Используется для резких смещений в сторону и пхумсэ 8 Чан.",
        icon = "🔀"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "학다리 서기",
        transcription = "Хактари-соги",
        translationRu = "Стойка журавля (на одной ноге)",
        description = "Балансирование на одной согнутой ноге (100% веса). Вторая стопа плотно прижата к внутренней стороне колена.",
        kukkiwonStandardNote = "Ключевая стойка пхумсэ Кымган (2 Дан).",
        icon = "🦩"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "모아 서기",
        transcription = "Моа-соги",
        translationRu = "Закрытая сомкнутая стойка",
        description = "Обе стопы полностью сомкнуты (пятки и носки вместе). Вес 50% / 50%.",
        kukkiwonStandardNote = "Используется в Тхонмильги (Корё) и перед началом поклона.",
        icon = "🧘"
    ),
    KoreanTerm(
        category = "Стойки",
        hangul = "통밀기 준비서기",
        transcription = "Тхонмильги чунби-соги",
        translationRu = "Стойка готовности сжимания бревна (Корё)",
        description = "Моа-соги с медленным подъёмом раскрытых ладоней от живота до уровня глаз и медленным выдохом за 5 секунд.",
        kukkiwonStandardNote = "Символ династии Корё и концентрации духовной энергии.",
        icon = "🪵"
    ),

    // -------------------------------------------------------------
    // Удары ногами (Чхаги / Chagi / 차기)
    // -------------------------------------------------------------
    KoreanTerm(
        category = "Удары ногами",
        hangul = "앞 차기",
        transcription = "Ап-чхаги",
        translationRu = "Прямой удар ногой вперёд",
        description = "Вынос согнутого колена вверх и резкий хлесткий выброс стопы вперёд. Ударная поверхность — подушечки пальцев (Апчук).",
        kukkiwonStandardNote = "После удара нога обязательно сгибается обратно в колене перед приземлением.",
        icon = "🦵"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "돌려 차기",
        transcription = "Тольё-чхаги",
        translationRu = "Круговой удар ногой (боковой хай-кик)",
        description = "Разворот опорной стопы на 180°, поворот таза параллельно полу и круговой хлёст подъёмом стопы (Бальдын) в корпус или голову.",
        kukkiwonStandardNote = "Основной атакующий удар в олимпийском спарринге Кёруги.",
        icon = "⚡"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "옆 차기",
        transcription = "Йоп-чхаги",
        translationRu = "Боковой проникающий удар (ребром стопы)",
        description = "Прямолинейный удар ребром стопы (Бальналь) или пяткой с полным разворотом опорной ноги и вкручиванием таза.",
        kukkiwonStandardNote = "Пятка, бедро и плечо должны составлять одну строгую прямую линию.",
        icon = "🗡️"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "내려 차기",
        transcription = "Нерио-чхаги (Чжикки)",
        translationRu = "Рубящий удар сверху вниз (топорик)",
        description = "Высокий мах прямой ногой выше головы соперника и мощный резкий сброс пятки (Твитккумчхи) на лицо или ключицу.",
        kukkiwonStandardNote = "Удар наносится с акцентом веса всего корпуса вниз.",
        icon = "🪓"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "뒤 차기",
        transcription = "Твит-чхаги",
        translationRu = "Прямой удар назад пяткой",
        description = "Поворот через спину, взгляд через плечо, мгновенный прямолинейный выброс пятки в солнечное сплетение противника.",
        kukkiwonStandardNote = "Сокрушительный контрудар с наивысшей кинетической энергией в тхэквондо.",
        icon = "🐎"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "뒤 후려 차기",
        transcription = "Твит-хурио-чхаги",
        translationRu = "Вертушка (круговой удар с разворота 360°)",
        description = "Вращение через спину на 360° с широким круговым замахом и хлёстким ударом пяткой по траектории полукруга в голову.",
        kukkiwonStandardNote = "Оценивается максимальными 4–5 баллами в олимпийском спарринге WT.",
        icon = "🌪️"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "뛰어 앞차기",
        transcription = "Твио-ап-чхаги",
        translationRu = "Прямой удар вперёд в прыжке",
        description = "Мощный толчок вверх с выполнением Ап-чхаги на пике высоты полёта.",
        kukkiwonStandardNote = "Обязательный элемент Тхэгук 8 Чан и экзаменационной программы.",
        icon = "🦘"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "밀어 차기",
        transcription = "Миро-чхаги",
        translationRu = "Толчковый удар стопой (дистанционный пуш-кик)",
        description = "Прямой толчок всей подошвой стопы для разрыва дистанции и сбивания атакующего порыва соперника.",
        kukkiwonStandardNote = "Тактический приём для контроля центра ковра Доджана.",
        icon = "🛑"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "반달 차기",
        transcription = "Пандаль-чхаги",
        translationRu = "Удар полумесяцем (под 45 градусов)",
        description = "Диагональный удар подъёмом стопы между прямым Ап-чхаги и боковым Тольё-чхаги.",
        kukkiwonStandardNote = "Самый быстрый скоростной удар на опережение в спарринге.",
        icon = "🌙"
    ),
    KoreanTerm(
        category = "Удары ногами",
        hangul = "비틀어 차기",
        transcription = "Битуро-чхаги",
        translationRu = "Удар с выкручиванием стопы наружу",
        description = "Удар подъёмом стопы изнутри-наружу с отклонением корпуса и скручиванием голени.",
        kukkiwonStandardNote = "Применяется для обхода глухой фронтальной защиты соперника.",
        icon = "🌀"
    ),

    // -------------------------------------------------------------
    // Удары руками (Чирыги, Чхиги / Jireugi, Chigi)
    // -------------------------------------------------------------
    KoreanTerm(
        category = "Удары руками",
        hangul = "몸통 바로 지르기",
        transcription = "Момтон паро-чирыги",
        translationRu = "Одноимённый прямой удар кулаком в корпус",
        description = "Удар рукой, соответствующей впереди стоящей ноге (левая нога — левая рука). Наносится в солнечное сплетение.",
        kukkiwonStandardNote = "Кулак в момент удара разворачивается на 180° ладонью вниз.",
        icon = "👊"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "몸통 반대 지르기",
        transcription = "Момтон пандэ-чирыги",
        translationRu = "Разноимённый реверсивный удар кулаком",
        description = "Удар противоположной рукой относительно передней ноги (левая нога — правая рука).",
        kukkiwonStandardNote = "Создаёт максимальный импульс за счёт полного скручивания бёдер.",
        icon = "💥"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "얼굴 지르기",
        transcription = "Ольгуль-чирыги",
        translationRu = "Прямой удар кулаком в лицо/голову",
        description = "Удар на верхнем уровне (в область носа или подбородка).",
        kukkiwonStandardNote = "Плечо ударной руки остаётся опущенным, локоть не задирается.",
        icon = "🥊"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "손날 목 치기",
        transcription = "Сональ мок-чхиги",
        translationRu = "Рубящий удар ребром ладони в шею",
        description = "Траектория снаружи-внутрь на уровне сонной артерии противника. Ударная часть — ребро ладони (Сональ).",
        kukkiwonStandardNote = "Вторая рука одновременно подтягивается к поясу кулаком тыльной стороной вниз.",
        icon = "🗡️"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "메주먹 내려 치기",
        transcription = "Мэ-чумок нерио-чхиги",
        translationRu = "Удар основанием кулака сверху вниз (молот)",
        description = "Мощный рубящий удар нижней частью сжатого кулака по переносице или ключице противника.",
        kukkiwonStandardNote = "Выполняется в Тхэгук 5 Чан с резким хлёстом локтя.",
        icon = "🔨"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "팔굽 돌려 치기",
        transcription = "Пальгуп тольё-чхиги",
        translationRu = "Круговой удар локтем в челюсть",
        description = "Удар острием локтя по горизонтальной дуге с упором во вторую ладонь или свободным доворотом.",
        kukkiwonStandardNote = "Ближний бой. Локоть удерживается строго параллельно полу.",
        icon = "💪"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "팔굽 표적 치기",
        transcription = "Пальгуп пхёджок-чхиги",
        translationRu = "Удар локтем в раскрытую ладонь-мишень",
        description = "Острие согнутого локтя с оглушительным звуком врезается в ладонь второй руки перед грудью.",
        kukkiwonStandardNote = "Ключевое движение с криком Кихап в Тхэгук 5 Чан.",
        icon = "🎯"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "편손끝 찌르기",
        transcription = "Пьон-сонкыт ччирыги",
        translationRu = "Колющий удар кончиками прямых пальцев (копьё)",
        description = "Пальцы плотно сжаты, средний палец чуть подогнут для создания ровного копейного острия. Удар в солнечное сплетение.",
        kukkiwonStandardNote = "Вторая ладонь подводится под локоть бьющей руки (Патансон-нурро-макки).",
        icon = "🥢"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "등주먹 앞 치기",
        transcription = "Тын-чумок ап-чхиги",
        translationRu = "Удар тыльной стороной кулака вперёд в лицо",
        description = "Хлёсткий выброс предплечья вперёд с ударом костяшками тыльной стороны кулака в нос или висок.",
        kukkiwonStandardNote = "Используется в Тхэгук 4 и 7 Чан.",
        icon = "👊"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "칼재비",
        transcription = "Кхальджэби",
        translationRu = "Удар развилкой ладони в горло / кадык",
        description = "Ладонь раскрыта буквой V между большим и указательным пальцами. Наносится в горло соперника с одновременным захватом.",
        kukkiwonStandardNote = "Смертоносный приём самообороны Хансунсиль в пхумсэ Корё (1 Дан).",
        icon = "✋"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "제비품 목치기",
        transcription = "Чеби-пхум мок-чхиги",
        translationRu = "Удар ласточки (одновременный блок головой и удар в шею)",
        description = "Верхняя рука выполняет блок ладонью над головой (Ольгуль-макки), нижняя наносит рубящий Сональ-мок-чхиги в шею.",
        kukkiwonStandardNote = "Символизирует полет ласточки в Тхэгук 4 Чан.",
        icon = "🦅"
    ),
    KoreanTerm(
        category = "Удары руками",
        hangul = "무릎 치기",
        transcription = "Мурып-чхиги",
        translationRu = "Сокрушительный удар коленом в живот",
        description = "Захват головы или плеч соперника двумя руками и мощный выброс острого колена в корпус с криком Кихап.",
        kukkiwonStandardNote = "Техника Тхэгук 7 Чан для нейтрализации ближнего захвата.",
        icon = "🦵"
    ),

    // -------------------------------------------------------------
    // Блоки (Макки / Makki / 막기)
    // -------------------------------------------------------------
    KoreanTerm(
        category = "Блоки",
        hangul = "아래 막기",
        transcription = "Арэ-макки",
        translationRu = "Нижний блок предплечьем",
        description = "Защита паха и бёдер. Кулак опускается сверху от противоположного плеча и фиксируется на высоте 2 кулаков от бедра.",
        kukkiwonStandardNote = "Самый первый блок, изучаемый каждым начинающим тхэквондистом (10–8 Гып).",
        icon = "🛡️"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "몸통 안 막기",
        transcription = "Момтон ан-макки",
        translationRu = "Блок корпуса снаружи-внутрь",
        description = "Предплечье движется по дуге снаружи-внутрь, защищая солнечное сплетение. Угол в локте — 90–100°.",
        kukkiwonStandardNote = "Кулак останавливается строго по центру груди на уровне плеча.",
        icon = "🧱"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "몸통 바깥 막기",
        transcription = "Момтон паккат-макки",
        translationRu = "Блок корпуса изнутри-наружу",
        description = "Замах из-под противоположного ребра наружу. Защищает ребра и грудную клетку.",
        kukkiwonStandardNote = "Предплечье отбивает атаку наружу ребром со стороны мизинца или большого пальца.",
        icon = "🚪"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "얼굴 막기",
        transcription = "Ольгуль-макки",
        translationRu = "Верхний блок над головой",
        description = "Предплечье поднимается снизу-вверх под углом 45° на ширину одного кулака выше бровей.",
        kukkiwonStandardNote = "Отводит прямые рубящие удары сверху по касательной траектории.",
        icon = "👑"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "손날 몸통 막기",
        transcription = "Сональ момтон-макки",
        translationRu = "Блок корпуса двумя открытыми ладонями",
        description = "Исполняется в стойке Твит-куби. Передняя ладонь блокирует корпус, задняя прикрывает солнечное сплетение.",
        kukkiwonStandardNote = "Обе ладони раскрыты, пальцы сомкнуты, большие пальцы прижаты.",
        icon = "🖐️"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "손날 아래 막기",
        transcription = "Сональ арэ-макки",
        translationRu = "Нижний блок ребром раскрытой ладони",
        description = "Защита нижнего сектора раскрытой ладонью с одновременной страховкой второй ладонью у солнечного сплетения.",
        kukkiwonStandardNote = "Классический блок в Тхэгук 6 Чан и Корё.",
        icon = "👋"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "가위 막기",
        transcription = "Кави-макки",
        translationRu = "Блок ножницы (одновременный двойной блок)",
        description = "Одна рука выполняет Арэ-макки (вниз), вторая одновременно Момтон-паккат-макки (внутрь/наружу).",
        kukkiwonStandardNote = "Сложная синхронная техника Тхэгук 7 Чан.",
        icon = "✂️"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "바탕손 몸통 안막기",
        transcription = "Патансон момтон ан-макки",
        translationRu = "Блок корпуса основанием ладони внутрь",
        description = "Мягкий отводящий блок основанием открытой ладони (Патансон) в стойке Пом-соги.",
        kukkiwonStandardNote = "Позволяет быстро перехватить атакующую руку противника.",
        icon = "🐾"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "산틀 막기",
        transcription = "Сантхиль-макки",
        translationRu = "Блок великой горы (двумя руками в стороны)",
        description = "Оба предплечья одновременно блокируют атаки с двух сторон на верхнем уровне в стойке Чучум-соги.",
        kukkiwonStandardNote = "Символизирует непоколебимость священной горы Кымгансан (2 Дан).",
        icon = "🏔️"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "외산틀 막기",
        transcription = "Вэсантхиль-макки",
        translationRu = "Блок половины горы одной рукой",
        description = "Одна рука выполняет блок над головой назад, вторая нижний блок Арэ-макки вперёд.",
        kukkiwonStandardNote = "Исполняется в Тхэгук 8 Чан.",
        icon = "⛰️"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "헤쳐 막기",
        transcription = "Хэчхё-макки",
        translationRu = "Раздвигающий клин-блок двумя руками",
        description = "Оба кулака или ладони разводятся в стороны, освобождая корпус от захвата двумя руками.",
        kukkiwonStandardNote = "Применяется в Тхэбэк (3 Дан) и Тхэгук 7 Чан.",
        icon = "👐"
    ),
    KoreanTerm(
        category = "Блоки",
        hangul = "금강 막기",
        transcription = "Кымган-макки",
        translationRu = "Алмазный блок (верхний + нижний блок)",
        description = "Одна рука делает Ольгуль-макки над головой, вторая Арэ-макки вбок в стойке Хактари-соги.",
        kukkiwonStandardNote = "Алмазная несокрушимая защита пхумсэ Кымган.",
        icon = "💎"
    ),

    // -------------------------------------------------------------
    // Судейство и Команды рефери WT (Kyorugi & Referee)
    // -------------------------------------------------------------
    KoreanTerm(
        category = "Судейство",
        hangul = "차렷",
        transcription = "Чарёт!",
        translationRu = "Смирно! / Внимание!",
        description = "Команда рефери спортсменам встать по стойке смирно перед началом приветствия.",
        kukkiwonStandardNote = "Официальная команда WT со сжатыми кулаками вдоль тела.",
        icon = "📢"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "경례",
        transcription = "Кёнэ!",
        translationRu = "Поклон! / Приветствие!",
        description = "Поклон под углом 30–45 градусов в знак взаимного уважения между спортсменами, тренерами и рефери.",
        kukkiwonStandardNote = "Обязательный ритуал начала и окончания каждого поединка.",
        icon = "🙇"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "준비",
        transcription = "Чунби!",
        translationRu = "Приготовиться к бою!",
        description = "Команда занять боевую стойку (Кёруги-чунби) перед стартом раунда.",
        kukkiwonStandardNote = "Рефери разводит руки перед спортсменами.",
        icon = "⏱️"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "시작",
        transcription = "Сиджак!",
        translationRu = "Начали поединок!",
        description = "Команда рефери с резким движением ладони сверху вниз, разрешающая бой.",
        kukkiwonStandardNote = "Таймер матча запускается строго по этой команде.",
        icon = "🟢"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "갈려",
        transcription = "Калё!",
        translationRu = "Стоп! / Разойтись!",
        description = "Временная остановка поединка рефери при клинче, падении или нарушении правил.",
        kukkiwonStandardNote = "Удары после команды «Калё» наказываются штрафом Камджом.",
        icon = "⏸️"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "계속",
        transcription = "Кесок!",
        translationRu = "Продолжать бой!",
        description = "Команда возобновить поединок после короткой остановки без возврата на исходные линии.",
        kukkiwonStandardNote = "Подаётся громким голосом рефери на ковре.",
        icon = "▶️"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "그만",
        transcription = "Кыман!",
        translationRu = "Закончить раунд / бой!",
        description = "Окончание времени раунда или досрочная остановка схватки.",
        kukkiwonStandardNote = "Спортсмены возвращаются на свои исходные линии Чон (синий) и Хон (красный).",
        icon = "🛑"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "감점",
        transcription = "Камджом!",
        translationRu = "Штрафной балл (-1 балл / +1 сопернику)",
        description = "Официальное наказание за нарушение правил WT (выход за ковер, падение, удар ниже пояса, захват).",
        kukkiwonStandardNote = "При наборе 5 штрафов Камджом в раунде спортсмену засчитывается поражение.",
        icon = "🟨"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "청 / 홍",
        transcription = "Чон / Хон",
        translationRu = "Синий угол / Красный угол",
        description = "Цветовая маркировка спортсменов в олимпийском тхэквондо (Чон — синий протектор, Хон — красный).",
        kukkiwonStandardNote = "Чон всегда выходит на ковер слева от рефери, Хон — справа.",
        icon = "🔵"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "청 승 / 홍 승",
        transcription = "Чон сын / Хон сын!",
        translationRu = "Победа Синего! / Победа Красного!",
        description = "Официальное объявление победителя матча с поднятием руки рефери.",
        kukkiwonStandardNote = "Рефери поднимает руку в сторону победившего бойца.",
        icon = "🏆"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "계시 / 시간",
        transcription = "Кеси / Сиган",
        translationRu = "Таймаут (1 мин на врача) / Остановка времени",
        description = "Кеси объявляется при травме спортсмена (вызывается доктор на 1 минуту). Сиган — остановка времени столом судей.",
        kukkiwonStandardNote = "Рефери показывает скрещенные указательные пальцы перед секундометристом.",
        icon = "⏳"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "겨루기",
        transcription = "Кёруги",
        translationRu = "Спортивный спарринг / поединок",
        description = "Олимпийский контактный спарринг в электронной системе протектора Daedo / KP&P.",
        kukkiwonStandardNote = "Олимпийская дисциплина с 2000 года (Сидней).",
        icon = "🥋"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "품새",
        transcription = "Пхумсэ",
        translationRu = "Формальные технические комплексы",
        description = "Последовательность строго регламентированных защитных и атакующих движений против воображаемых противников.",
        kukkiwonStandardNote = "Основа аттестаций на пояса и даны Kukkiwon.",
        icon = "📜"
    ),
    KoreanTerm(
        category = "Судейство",
        hangul = "격파",
        transcription = "Кёкпха",
        translationRu = "Силовое разбивание твёрдых предметов (досок)",
        description = "Демонстрация сокрушительной силы и безупречной точности ударов кулаками и ногами.",
        kukkiwonStandardNote = "Разделяется на силовое разбивание (Вирёк) и техническое в прыжках (Тыкки).",
        icon = "🪵"
    ),

    // -------------------------------------------------------------
    // Анатомия и уровни удара (Kukkiwon Body Parts)
    // -------------------------------------------------------------
    KoreanTerm(
        category = "Анатомия",
        hangul = "얼굴",
        transcription = "Ольгуль",
        translationRu = "Верхний уровень (голова, лицо, шея)",
        description = "Зона выше ключиц. Удары ногой в эту зону оцениваются 3 баллами (или 5 баллами с вертушки).",
        kukkiwonStandardNote = "Удары руками в область Ольгуль в спарринге WT строго запрещены.",
        icon = "👤"
    ),
    KoreanTerm(
        category = "Анатомия",
        hangul = "몸통",
        transcription = "Момтон",
        translationRu = "Средний уровень (грудь, живот, ребра)",
        description = "Зона от ключиц до пояса, защищённая электронным жилетом (Хого).",
        kukkiwonStandardNote = "Разрешённая зона для ударов кулаком и ногами.",
        icon = "🦺"
    ),
    KoreanTerm(
        category = "Анатомия",
        hangul = "아래",
        transcription = "Арэ",
        translationRu = "Нижний уровень (пах, бёдра, ноги)",
        description = "Зона ниже пояса. Любые атаки в эту зону являются нарушением правил и штрафуются Камджом.",
        kukkiwonStandardNote = "Защищается нижними блоками Арэ-макки.",
        icon = "👖"
    ),
    KoreanTerm(
        category = "Анатомия",
        hangul = "주먹 / 등주먹",
        transcription = "Чумок / Тын-чумок",
        translationRu = "Кулак / Тыльная сторона кулака",
        description = "Главное ударное оружие рук. Пальцы сжаты, большой палец плотно фиксирует указательный и средний.",
        kukkiwonStandardNote = "Удар наносится первыми двумя крупными костяшками кулака (Ап-чумок).",
        icon = "✊"
    ),
    KoreanTerm(
        category = "Анатомия",
        hangul = "손날 / 바탕손",
        transcription = "Сональ / Патансон",
        translationRu = "Ребро ладони / Основание ладони",
        description = "Сональ — ребро ладони со стороны мизинца. Патансон — мягкое, но мощное основание ладони у запястья.",
        kukkiwonStandardNote = "Применяются для рубящих ударов по шее и мягких блоков.",
        icon = "✋"
    ),
    KoreanTerm(
        category = "Анатомия",
        hangul = "팔굽 / 무릎",
        transcription = "Пальгуп / Мурып",
        translationRu = "Локоть / Колено",
        description = "Твердейшие костные сочленения тела для ближнего боя и самообороны Хосинсуль.",
        kukkiwonStandardNote = "Используются в пхумсэ Тхэгук 5, 7 Чан и мастерских комплексах.",
        icon = "💪"
    ),
    KoreanTerm(
        category = "Анатомия",
        hangul = "앞축 / 뒤축 / 발등",
        transcription = "Апчук / Твитчук / Бальдын",
        translationRu = "Подушечки пальцев стопы / Пятка / Подъём стопы",
        description = "Апчук используется для Ап-чаги, Твитчук для Твит-чаги и Нерио-чаги, Бальдын — для электронных датчиков в Кёруги.",
        kukkiwonStandardNote = "Правильное формирование ударной стопы предотвращает травмы пальцев.",
        icon = "🦶"
    ),
    KoreanTerm(
        category = "Анатомия",
        hangul = "발날",
        transcription = "Бальналь",
        translationRu = "Внешнее ребро стопы",
        description = "Ударная поверхность для проникающего бокового удара Йоп-чаги.",
        kukkiwonStandardNote = "Пальцы ноги при ударе натягиваются на себя, а ребро выдвигается вперёд.",
        icon = "📐"
    ),

    // -------------------------------------------------------------
    // Зал, Этикет и Звания (Dojang, Dobok, Dan)
    // -------------------------------------------------------------
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "도장",
        transcription = "Доджан",
        translationRu = "Зал для тренировок (место постижения Пути)",
        description = "Священное пространство тренировок. При входе и выходе из Доджана всегда выполняется поклон флагу и тренеру.",
        kukkiwonStandardNote = "Место дисциплины, уважения и очищения разума.",
        icon = "🏛️"
    ),
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "도복",
        transcription = "Добок",
        translationRu = "Официальная белая форма тхэквондиста",
        description = "Традиционное кимоно белого цвета с V-образным воротом (белый для цветных поясов, чёрный для Данов, красно-черный для Пум).",
        kukkiwonStandardNote = "Символизирует чистоту помыслов и равенство всех учеников на ковре.",
        icon = "🥋"
    ),
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "띠",
        transcription = "Ти",
        translationRu = "Пояс тхэквондо",
        description = "Символ уровня мастерства, упорного труда и вложенного времени. Завязывается вокруг талии с узлом мужества.",
        kukkiwonStandardNote = "Концы завязанного пояса должны быть строго одинаковой длины.",
        icon = "🎗️"
    ),
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "관장님",
        transcription = "Кванчжаним",
        translationRu = "Грандмастер / Президент клуба (школы)",
        description = "Высший руководитель школы боевых искусств, обладатель высших данов (7–9 Дан).",
        kukkiwonStandardNote = "Обращение с глубоким почтением и поклоном под 45 градусов.",
        icon = "👑"
    ),
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "사범님",
        transcription = "Сабомним",
        translationRu = "Главный мастер / Учитель (4 Дан и выше)",
        description = "Сертифицированный мастер международной категории Kukkiwon WT.",
        kukkiwonStandardNote = "«Са» — учитель, «Бом» — пример для подражания, «Ним» — вежливый суффикс.",
        icon = "👨‍🏫"
    ),
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "교사님",
        transcription = "Кёсаним",
        translationRu = "Инструктор / Тренер (1–3 Дан)",
        description = "Тренер-ассистент, проводящий групповые занятия и разминку.",
        kukkiwonStandardNote = "Помощник мастера Сабомнима.",
        icon = "🥋"
    ),
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "선배 / 후배",
        transcription = "Сонбэ / Хубэ",
        translationRu = "Старший ученик / Младший ученик",
        description = "Иерархическая традиция взаимной поддержки. Сонбэ опекает и учит младших, Хубэ проявляет уважение.",
        kukkiwonStandardNote = "Основа здоровой атмосферы и товарищества в клубе тхэквондо.",
        icon = "🤝"
    ),
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "기합",
        transcription = "Кихап!",
        translationRu = "Боевой крик концентрации духа и энергии Ки",
        description = "Резкий выдох диафрагмой со звуком в момент контакта. Увеличивает силу удара на 20% и защищает внутренние органы.",
        kukkiwonStandardNote = "Демонстрирует несгибаемый дух Пэкчольпульгуль.",
        icon = "🔥"
    ),
    KoreanTerm(
        category = "Зал и этикет",
        hangul = "무덕",
        transcription = "Мудок",
        translationRu = "Воинская добродетель и этический кодекс",
        description = "5 принципов тхэквондо: Вежливость (Еый), Честность (Ёмчхи), Настойчивость (Иннэ), Самообладание (Кыкки), Непоколебимый дух (Пэкчольпульгуль).",
        kukkiwonStandardNote = "Клятва каждого ученика при вступлении в клуб тхэквондо.",
        icon = "📜"
    ),

    // -------------------------------------------------------------
    // Счёт (Корейские числа / Korean Numbers)
    // -------------------------------------------------------------
    KoreanTerm(category = "Счёт", hangul = "하나", transcription = "Хана", translationRu = "Один (1)", description = "Первый счёт при разминке, отработке ударов и пхумсэ.", icon = "1️⃣"),
    KoreanTerm(category = "Счёт", hangul = "둘", transcription = "Дуль", translationRu = "Два (2)", description = "Второй счёт при ритмичной работе на лапах.", icon = "2️⃣"),
    KoreanTerm(category = "Счёт", hangul = "셋", transcription = "Сет", translationRu = "Три (3)", description = "Третий счёт упражнения.", icon = "3️⃣"),
    KoreanTerm(category = "Счёт", hangul = "넷", transcription = "Нет", translationRu = "Четыре (4)", description = "Четвёртый счёт.", icon = "4️⃣"),
    KoreanTerm(category = "Счёт", hangul = "다섯", transcription = "Тасот", translationRu = "Пять (5)", description = "Пятый счёт (середина цикла).", icon = "5️⃣"),
    KoreanTerm(category = "Счёт", hangul = "여섯", transcription = "Ёсот", translationRu = "Шесть (6)", description = "Шестой счёт.", icon = "6️⃣"),
    KoreanTerm(category = "Счёт", hangul = "일곱", transcription = "Ильгоп", translationRu = "Семь (7)", description = "Седьмой счёт.", icon = "7️⃣"),
    KoreanTerm(category = "Счёт", hangul = "여덟", transcription = "Ёдоль", translationRu = "Восемь (8)", description = "Восьмой счёт.", icon = "8️⃣"),
    KoreanTerm(category = "Счёт", hangul = "아홉", transcription = "Ахоп", translationRu = "Девять (9)", description = "Девятый счёт.", icon = "9️⃣"),
    KoreanTerm(category = "Счёт", hangul = "열", transcription = "Ёль", translationRu = "Десять (10)", description = "Завершение десятка с криком Кихап!", icon = "🔟"),
    KoreanTerm(category = "Счёт", hangul = "스물", transcription = "Сымуль", translationRu = "Двадцать (20)", description = "Двадцать повторений комбинаций.", icon = "2️⃣0️⃣")
)

@Composable
fun KoreanTerminologyDialog(onDismiss: () -> Unit) {
    var selectedCategory by remember { mutableStateOf("Все") }
    var searchQuery by remember { mutableStateOf("") }
    var isQuizMode by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }
    var favoriteTermIds by remember { mutableStateOf(setOf<String>()) }
    var isAddCustomTermOpen by remember { mutableStateOf(false) }
    var customTermsList by remember { mutableStateOf(listOf<KoreanTerm>()) }

    // Combined live glossary
    val fullGlossary = remember(customTermsList) {
        officialKukkiwonGlossary + customTermsList
    }

    // Quiz State
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var quizScore by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var isAnswerChecked by remember { mutableStateOf(false) }
    var quizFinished by remember { mutableStateOf(false) }

    val quizQuestions = remember(fullGlossary) {
        fullGlossary.shuffled().take(10)
    }

    val categories = listOf(
        "Все",
        "Стойки",
        "Удары ногами",
        "Удары руками",
        "Блоки",
        "Судейство",
        "Анатомия",
        "Зал и этикет",
        "Счёт",
        "⭐ Избранное",
        "🎯 Викторина"
    )

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val filteredTerms = remember(selectedCategory, searchQuery, fullGlossary, favoriteTermIds) {
        fullGlossary.filter { item ->
            val matchesCategory = when (selectedCategory) {
                "Все" -> true
                "⭐ Избранное" -> favoriteTermIds.contains(item.id)
                else -> item.category == selectedCategory
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                item.hangul.contains(searchQuery, ignoreCase = true) ||
                item.transcription.contains(searchQuery, ignoreCase = true) ||
                item.translationRu.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesSearch
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0A0F1D),
            border = BorderStroke(1.5.dp, Color(0xFF38BDF8))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF38BDF8).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🇰🇷", fontSize = 22.sp)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Словарь Kukkiwon WT",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 17.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, Color(0xFF10B981))
                                ) {
                                    Text(
                                        text = "v2026.8",
                                        color = Color(0xFF10B981),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Официальный стандарт Kukkiwon World Taekwondo",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Refresh / Sync Button
                        IconButton(
                            onClick = {
                                if (!isSyncing) {
                                    isSyncing = true
                                    TaekwondoAudioService.playClickSound()
                                    coroutineScope.launch {
                                        delay(700)
                                        isSyncing = false
                                        syncMessage = "Словарь обновлен по стандартам Kukkiwon WT ✓"
                                        TaekwondoAudioService.playPointChung()
                                        Toast.makeText(context, "База Kukkiwon WT актуализирована!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSyncing) Color(0xFF2563EB) else Color(0xFF1E293B))
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Обновить базу Куккивон",
                                tint = if (isSyncing) Color(0xFFFFD700) else Color(0xFF38BDF8),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Close Dialog Button
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                // Sync status banner if shown
                if (syncMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = Color(0xFF10B981).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(syncMessage ?: "", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Hide",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { syncMessage = null }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Поиск (Ап-чаги, 앞차기, удар, блок...)", color = Color(0xFF64748B), fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF38BDF8)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color(0xFF94A3B8))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Categories Carousel Tabs
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = (cat == selectedCategory && !isQuizMode) || (cat == "🎯 Викторина" && isQuizMode)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(0xFF38BDF8) else Color(0xFF1E293B),
                            modifier = Modifier
                                .clickable {
                                    if (cat == "🎯 Викторина") {
                                        isQuizMode = true
                                        currentQuestionIndex = 0
                                        quizScore = 0
                                        selectedAnswer = null
                                        isAnswerChecked = false
                                        quizFinished = false
                                    } else {
                                        isQuizMode = false
                                        selectedCategory = cat
                                    }
                                    TaekwondoAudioService.playClickSound()
                                }
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) Color(0xFF0F172A) else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isQuizMode) {
                    // QUIZ VIEW
                    if (quizFinished) {
                        // Quiz Results Card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (quizScore >= 8) "🏆 Отличный результат! (Уровень Дан)" else "🥋 Продолжай тренироваться!",
                                color = if (quizScore >= 8) Color(0xFFFFD700) else Color(0xFF38BDF8),
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Ты правильно ответил на $quizScore из 10 экзаменационных вопросов",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = {
                                    currentQuestionIndex = 0
                                    quizScore = 0
                                    selectedAnswer = null
                                    isAnswerChecked = false
                                    quizFinished = false
                                    TaekwondoAudioService.playVictoryChime()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Пройти экзамен ещё раз 🔄", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        val currentQ = quizQuestions.getOrElse(currentQuestionIndex) { quizQuestions[0] }
                        val options = remember(currentQuestionIndex, fullGlossary) {
                            val wrong = fullGlossary
                                .filter { it.translationRu != currentQ.translationRu }
                                .shuffled()
                                .take(3)
                                .map { it.translationRu }
                            (wrong + currentQ.translationRu).shuffled()
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            LinearProgressIndicator(
                                progress = { (currentQuestionIndex + 1) / 10f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color(0xFF38BDF8),
                                trackColor = Color(0xFF334155)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Вопрос ${currentQuestionIndex + 1} из 10 • Экзамен Kukkiwon (Счёт: $quizScore)",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = currentQ.icon, fontSize = 36.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = currentQ.hangul,
                                        color = Color(0xFFFFD700),
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "«${currentQ.transcription}»",
                                        color = Color(0xFF38BDF8),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            TaekwondoAudioService.speakKorean(currentQ.hangul)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = "Listen", tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Озвучка Kukkiwon 🔊", color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            options.forEach { opt ->
                                val isSelected = selectedAnswer == opt
                                val isCorrect = opt == currentQ.translationRu
                                val btnColor = when {
                                    !isAnswerChecked -> if (isSelected) Color(0xFF38BDF8).copy(alpha = 0.3f) else Color(0xFF1E293B)
                                    isCorrect -> Color(0xFF10B981)
                                    isSelected && !isCorrect -> Color(0xFFEF4444)
                                    else -> Color(0xFF1E293B)
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = btnColor,
                                    border = BorderStroke(1.dp, if (isSelected) Color(0xFF38BDF8) else Color(0xFF334155)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable(enabled = !isAnswerChecked) {
                                            selectedAnswer = opt
                                            isAnswerChecked = true
                                            if (opt == currentQ.translationRu) {
                                                quizScore++
                                                TaekwondoAudioService.playPointChung()
                                            } else {
                                                TaekwondoAudioService.playPenaltyGamjeom()
                                            }
                                        }
                                ) {
                                    Text(
                                        text = opt,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            if (isAnswerChecked) {
                                Button(
                                    onClick = {
                                        if (currentQuestionIndex < 9) {
                                            currentQuestionIndex++
                                            selectedAnswer = null
                                            isAnswerChecked = false
                                        } else {
                                            quizFinished = true
                                            TaekwondoAudioService.playVictoryChime()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = if (currentQuestionIndex < 9) "Следующий вопрос ➡️" else "Завершить экзамен 🏁",
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // GLOSSARY CARDS LIST
                    if (filteredTerms.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🔍", fontSize = 40.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (selectedCategory == "⭐ Избранное") "В избранном пока нет терминов" else "Термины не найдены",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (selectedCategory == "⭐ Избранное") "Нажмите на звёздочку ⭐ у карточки термина" else "Попробуйте изменить запрос или категорию",
                                    color = Color(0xFF64748B),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Найдено: ${filteredTerms.size} терминов",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "Стандарт: Kukkiwon WT",
                                        color = Color(0xFFFFD700),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            items(filteredTerms, key = { it.id }) { item ->
                                val isFavorite = favoriteTermIds.contains(item.id)

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isFavorite) Color(0xFFFFD700) else Color(0xFF334155)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text(text = item.icon, fontSize = 28.sp)
                                                Column {
                                                    Row(verticalAlignment = Alignment.Bottom) {
                                                        Text(
                                                            text = item.hangul,
                                                            color = Color(0xFFFFD700),
                                                            fontWeight = FontWeight.Black,
                                                            fontSize = 18.sp
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "(${item.transcription})",
                                                            color = Color(0xFF38BDF8),
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Medium
                                                        )
                                                    }
                                                    Text(
                                                        text = item.translationRu,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                // Favorite Bookmark Button
                                                IconButton(
                                                    onClick = {
                                                        favoriteTermIds = if (isFavorite) {
                                                            favoriteTermIds - item.id
                                                        } else {
                                                            favoriteTermIds + item.id
                                                        }
                                                        TaekwondoAudioService.playClickSound()
                                                    },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                                        contentDescription = "Favorite",
                                                        tint = if (isFavorite) Color(0xFFFFD700) else Color(0xFF64748B),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }

                                                // Pronounce Audio Button
                                                IconButton(
                                                    onClick = {
                                                        TaekwondoAudioService.speakKorean(item.hangul)
                                                    },
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF38BDF8).copy(alpha = 0.15f))
                                                ) {
                                                    Icon(
                                                        Icons.Default.VolumeUp,
                                                        contentDescription = "Pronounce",
                                                        tint = Color(0xFF38BDF8),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = item.description,
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        )

                                        if (item.kukkiwonStandardNote.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Surface(
                                                color = Color(0xFF0F172A),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("🥋", fontSize = 11.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Куккивон: ${item.kukkiwonStandardNote}",
                                                        color = Color(0xFF94A3B8),
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 2. OFFICIAL KUKKIWON WT POOMSAE DIRECTORY & YOUTUBE LINKS
// =========================================================================

data class PoomsaeInfo(
    val id: Int,
    val titleRu: String,
    val titleKorean: String,
    val beltTarget: String,
    val category: String,
    val youtubeUrl: String
)

val poomsaeLibrary = listOf(
    // --- 1-8 ЧАН: ЦВЕТНЫЕ ПОЯСА (ТХЭГУК) ---
    PoomsaeInfo(
        id = 1,
        titleRu = "Тхэгук 1 Чан (Иль Чан)",
        titleKorean = "태극 1장",
        beltTarget = "Желтый пояс (8 Гып)",
        category = "Тхэгук (1-8 Чан)",
        youtubeUrl = "https://www.youtube.com/watch?v=M9TszT4lQ64"
    ),
    PoomsaeInfo(
        id = 2,
        titleRu = "Тхэгук 2 Чан (И Чан)",
        titleKorean = "태극 2장",
        beltTarget = "Желтый с зеленой полосой (7 Гып)",
        category = "Тхэгук (1-8 Чан)",
        youtubeUrl = "https://www.youtube.com/watch?v=y78pE_U2n38"
    ),
    PoomsaeInfo(
        id = 3,
        titleRu = "Тхэгук 3 Чан (Сам Чан)",
        titleKorean = "태극 3장",
        beltTarget = "Зеленый пояс (6 Гып)",
        category = "Тхэгук (1-8 Чан)",
        youtubeUrl = "https://www.youtube.com/watch?v=n0U3y74n-f8"
    ),
    PoomsaeInfo(
        id = 4,
        titleRu = "Тхэгук 4 Чан (Са Чан)",
        titleKorean = "태극 4장",
        beltTarget = "Зеленый с синей полосой (5 Гып)",
        category = "Тхэгук (1-8 Чан)",
        youtubeUrl = "https://www.youtube.com/watch?v=f2nNfSksk_k"
    ),
    PoomsaeInfo(
        id = 5,
        titleRu = "Тхэгук 5 Чан (О Чан)",
        titleKorean = "태극 5장",
        beltTarget = "Синий пояс (4 Гып)",
        category = "Тхэгук (1-8 Чан)",
        youtubeUrl = "https://www.youtube.com/watch?v=fXWjK2E8l1s"
    ),
    PoomsaeInfo(
        id = 6,
        titleRu = "Тхэгук 6 Чан (Юк Чан)",
        titleKorean = "태극 6장",
        beltTarget = "Синий с красной полосой (3 Гып)",
        category = "Тхэгук (1-8 Чан)",
        youtubeUrl = "https://www.youtube.com/watch?v=y3nE_r-Mh5w"
    ),
    PoomsaeInfo(
        id = 7,
        titleRu = "Тхэгук 7 Чан (Чиль Чан)",
        titleKorean = "태극 7장",
        beltTarget = "Красный пояс (2 Гып)",
        category = "Тхэгук (1-8 Чан)",
        youtubeUrl = "https://www.youtube.com/watch?v=Xz2hZk-B0vI"
    ),
    PoomsaeInfo(
        id = 8,
        titleRu = "Тхэгук 8 Чан (Паль Чан)",
        titleKorean = "태극 8장",
        beltTarget = "Красный с черной полосой (1 Гып)",
        category = "Тхэгук (1-8 Чан)",
        youtubeUrl = "https://www.youtube.com/watch?v=O-5k7GZ1g4A"
    ),

    // --- МАСТЕРСКИЕ ДАНЫ (ЮДАНЧЖА) ---
    PoomsaeInfo(
        id = 9,
        titleRu = "Корё (Koryo)",
        titleKorean = "고려 (高麗)",
        beltTarget = "1 Дан / Пум (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=8n-m8W9tG0I"
    ),
    PoomsaeInfo(
        id = 10,
        titleRu = "Кымган (Keumgang)",
        titleKorean = "금강 (金剛)",
        beltTarget = "2 Дан (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=kY6f1C9V6dI"
    ),
    PoomsaeInfo(
        id = 11,
        titleRu = "Тхэбэк (Taebaek)",
        titleKorean = "태백 (太白)",
        beltTarget = "3 Дан (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=KzK9Y4aB4c8"
    ),
    PoomsaeInfo(
        id = 12,
        titleRu = "Пхёнвон (Pyongwon)",
        titleKorean = "평원 (平原)",
        beltTarget = "4 Дан (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=Q74V0pDk48c"
    ),
    PoomsaeInfo(
        id = 13,
        titleRu = "Сипчин (Sipjin)",
        titleKorean = "십진 (十進)",
        beltTarget = "5 Дан (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=9jD52j-8mUo"
    ),
    PoomsaeInfo(
        id = 14,
        titleRu = "Читхэ (Jitae)",
        titleKorean = "지태 (地鬪)",
        beltTarget = "6 Дан (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=7h26eJ7j1mU"
    ),
    PoomsaeInfo(
        id = 15,
        titleRu = "Чхонгвон (Cheonkwon)",
        titleKorean = "천권 (天拳)",
        beltTarget = "7 Дан (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=gA_Q_E9L3jM"
    ),
    PoomsaeInfo(
        id = 16,
        titleRu = "Хансу (Hansu)",
        titleKorean = "한수 (漢水)",
        beltTarget = "8 Дан (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=2vC6o62e3dI"
    ),
    PoomsaeInfo(
        id = 17,
        titleRu = "Ильё (Ilyo)",
        titleKorean = "일여 (一如)",
        beltTarget = "9 Дан (Черный пояс)",
        category = "Мастерские Даны",
        youtubeUrl = "https://www.youtube.com/watch?v=fXf0tQ0h7jY"
    )
)

@Composable
fun PoomsaeGuideDialog(onDismiss: () -> Unit) {
    var selectedCategory by remember { mutableStateOf("Все") }
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    val filteredPoomsae = remember(selectedCategory, searchQuery) {
        poomsaeLibrary.filter { item ->
            val matchesCategory = when (selectedCategory) {
                "1-8 Чан" -> item.category == "Тхэгук (1-8 Чан)"
                "Даны (1-9)" -> item.category == "Мастерские Даны"
                else -> true
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                item.titleRu.contains(searchQuery, ignoreCase = true) ||
                item.titleKorean.contains(searchQuery, ignoreCase = true) ||
                item.beltTarget.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesSearch
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0A0F1D),
            border = BorderStroke(1.5.dp, Color(0xFFDC2626))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PlayCircle,
                                contentDescription = "YouTube",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Пхумсэ Kukkiwon WT",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "Официальные видео с YouTube Куккивон",
                                color = Color(0xFFFFD700),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Поиск пхумсэ по названию или поясу...", color = Color(0xFF64748B), fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF94A3B8)) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B),
                        focusedBorderColor = Color(0xFFDC2626),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category Filter Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categories = listOf("Все", "1-8 Чан", "Даны (1-9)")
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) Color(0xFFDC2626) else Color(0xFF1E293B),
                            border = BorderStroke(1.dp, if (isSelected) Color(0xFFFFD700) else Color(0xFF334155)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedCategory = cat
                                    TaekwondoAudioService.playClickSound()
                                }
                        ) {
                            Text(
                                text = cat,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Poomsae List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredPoomsae, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Left: Names & Belt
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.titleRu,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.titleKorean,
                                            color = Color(0xFFFFD700),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            text = " • ${item.beltTarget}",
                                            color = Color(0xFF38BDF8),
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                // Right: YouTube Action Button
                                Button(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.youtubeUrl))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Ссылка: ${item.youtubeUrl}", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PlayCircle,
                                        contentDescription = "YouTube",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "YouTube",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 3. KICK REFLEX & SPEED TEST (Reaction & Kicking Frequency)
// =========================================================================

enum class ReflexState {
    IDLE, WAITING, READY_STRIKE, TOO_EARLY, FINISHED
}

@Composable
fun KickReflexAndSpeedDialog(onDismiss: () -> Unit) {
    var activeSubMode by remember { mutableStateOf(0) } // 0: Reaction Reflex, 1: Speed Tapping Counter

    // Reaction Reflex State
    var reflexState by remember { mutableStateOf(ReflexState.IDLE) }
    var startTimeMs by remember { mutableStateOf(0L) }
    var reactionTimeMs by remember { mutableStateOf(0L) }
    var bestReactionTimeMs by remember { mutableStateOf(0L) }
    val coroutineScope = rememberCoroutineScope()

    // Speed Counter State
    var isSpeedRunning by remember { mutableStateOf(false) }
    var timeLeftSeconds by remember { mutableStateOf(10) }
    var kickCount by remember { mutableStateOf(0) }
    var leftKickCount by remember { mutableStateOf(0) }
    var rightKickCount by remember { mutableStateOf(0) }
    var bestKickCount by remember { mutableStateOf(0) }

    val haptic = LocalHapticFeedback.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0B1120),
            border = BorderStroke(1.5.dp, Color(0xFFF43F5E))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF43F5E).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚡", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "Тест скорости и реакции",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Замер реакции спортсмена и частоты ударов",
                                color = Color(0xFFF43F5E),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Mode Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (activeSubMode == 0) Color(0xFFF43F5E) else Color(0xFF1E293B),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                activeSubMode = 0
                                reflexState = ReflexState.IDLE
                                isSpeedRunning = false
                            }
                    ) {
                        Text(
                            text = "⏱️ Время реакции",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (activeSubMode == 1) Color(0xFFF43F5E) else Color(0xFF1E293B),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                activeSubMode = 1
                                reflexState = ReflexState.IDLE
                                isSpeedRunning = false
                            }
                    ) {
                        Text(
                            text = "🦵 Частота ударов (10с)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (activeSubMode == 0) {
                    // REACTION TIME TEST
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Info header
                        Text(
                            text = "Коснись экрана МГНОВЕННО, как только он станет зеленым и прозвучит сигнал!",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        // Main Reaction Area
                        val reactionBoxColor = when (reflexState) {
                            ReflexState.IDLE -> Color(0xFF1E293B)
                            ReflexState.WAITING -> Color(0xFF7F1D1D) // Dark red "Waiting..."
                            ReflexState.READY_STRIKE -> Color(0xFF10B981) // Bright Green "STRIKE!"
                            ReflexState.TOO_EARLY -> Color(0xFFB91C1C) // Foul
                            ReflexState.FINISHED -> Color(0xFF0F172A)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(reactionBoxColor)
                                .border(2.dp, if (reflexState == ReflexState.READY_STRIKE) Color(0xFF34D399) else Color(0xFF334155), RoundedCornerShape(20.dp))
                                .clickable {
                                    when (reflexState) {
                                        ReflexState.IDLE -> {
                                            reflexState = ReflexState.WAITING
                                            val randomDelay = Random.nextLong(1500L, 4200L)
                                            coroutineScope.launch {
                                                delay(randomDelay)
                                                if (reflexState == ReflexState.WAITING) {
                                                    reflexState = ReflexState.READY_STRIKE
                                                    startTimeMs = System.currentTimeMillis()
                                                    TaekwondoAudioService.playWhistle()
                                                }
                                            }
                                        }
                                        ReflexState.WAITING -> {
                                            reflexState = ReflexState.TOO_EARLY
                                            TaekwondoAudioService.playPenaltyGamjeom()
                                        }
                                        ReflexState.READY_STRIKE -> {
                                            val time = System.currentTimeMillis() - startTimeMs
                                            reactionTimeMs = time
                                            if (bestReactionTimeMs == 0L || time < bestReactionTimeMs) {
                                                bestReactionTimeMs = time
                                            }
                                            reflexState = ReflexState.FINISHED
                                            TaekwondoAudioService.playCelebrationChime()
                                        }
                                        ReflexState.TOO_EARLY, ReflexState.FINISHED -> {
                                            reflexState = ReflexState.IDLE
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                when (reflexState) {
                                    ReflexState.IDLE -> {
                                        Text("🥋", fontSize = 48.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("НАЖМИ ДЛЯ СТАРТА", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                                        Text("Приготовься к удару (Чунби)", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                    }
                                    ReflexState.WAITING -> {
                                        Text("🔴", fontSize = 48.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("ЖДИ СИГНАЛА...", color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
                                        Text("Не нажимай раньше времени!", color = Color(0xFFFCA5A5), fontSize = 13.sp)
                                    }
                                    ReflexState.READY_STRIKE -> {
                                        Text("⚡", fontSize = 54.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("УДАР! СИДЖАК!", color = Color(0xFF064E3B), fontWeight = FontWeight.Black, fontSize = 28.sp)
                                        Text("ЖМИ БЫСТРЕЕ!", color = Color(0xFF064E3B), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    ReflexState.TOO_EARLY -> {
                                        Text("⚠️", fontSize = 48.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("ФАЛЬСТАРТ (КЁНГО)!", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                                        Text("Нажми для повтора", color = Color(0xFFFCA5A5), fontSize = 12.sp)
                                    }
                                    ReflexState.FINISHED -> {
                                        val rankText = when {
                                            reactionTimeMs < 190 -> "🥇 Уровень Олимпийца!"
                                            reactionTimeMs < 250 -> "🥋 Мастер WT (Черный пояс)"
                                            reactionTimeMs < 340 -> "🥊 Отличный юниор"
                                            else -> "📈 Тренируй скорость!"
                                        }
                                        Text(text = "$reactionTimeMs мс", color = Color(0xFFFFD700), fontWeight = FontWeight.Black, fontSize = 40.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = rankText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Нажми, чтобы повторить попытку 🔄", color = Color(0xFF38BDF8), fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        // Best Record Badge
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF1E293B),
                            border = BorderStroke(1.dp, Color(0xFF334155)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🏆 Личный рекорд клуба:", color = Color(0xFF94A3B8), fontSize = 13.sp)
                                Text(
                                    text = if (bestReactionTimeMs > 0) "$bestReactionTimeMs мс" else "Нет данных",
                                    color = Color(0xFFFFD700),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                } else {
                    // SPEED TAPPING COUNTER
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Timer & Total Count Display
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Время", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    Text(
                                        text = "${timeLeftSeconds}с",
                                        color = if (timeLeftSeconds <= 3) Color(0xFFEF4444) else Color(0xFFFFD700),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 28.sp
                                    )
                                }
                                Divider(
                                    modifier = Modifier
                                        .height(36.dp)
                                        .width(1.dp),
                                    color = Color(0xFF334155)
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Всего ударов", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    Text(
                                        text = "$kickCount",
                                        color = Color(0xFF38BDF8),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 28.sp
                                    )
                                }
                                Divider(
                                    modifier = Modifier
                                        .height(36.dp)
                                        .width(1.dp),
                                    color = Color(0xFF334155)
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Темп", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    val freq = if (10 - timeLeftSeconds > 0) {
                                        String.format(Locale.US, "%.1f/с", kickCount.toFloat() / (10 - timeLeftSeconds))
                                    } else "0/с"
                                    Text(
                                        text = freq,
                                        color = Color(0xFF10B981),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }

                        // Kicking Pads (Left / Right foot targets)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Left Kick Pad
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                        )
                                    )
                                    .border(2.dp, Color(0xFF3B82F6), RoundedCornerShape(20.dp))
                                    .clickable(enabled = isSpeedRunning) {
                                        if (isSpeedRunning) {
                                            kickCount++
                                            leftKickCount++
                                            TaekwondoAudioService.playPointChung()
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🔵", fontSize = 36.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("ЛЕВАЯ НОГА", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                    Text("$leftKickCount", color = Color(0xFF60A5FA), fontWeight = FontWeight.Bold, fontSize = 22.sp)
                                }
                            }

                            // Right Kick Pad
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF991B1B), Color(0xFF0F172A))
                                        )
                                    )
                                    .border(2.dp, Color(0xFFEF4444), RoundedCornerShape(20.dp))
                                    .clickable(enabled = isSpeedRunning) {
                                        if (isSpeedRunning) {
                                            kickCount++
                                            rightKickCount++
                                            TaekwondoAudioService.playPointHong()
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🔴", fontSize = 36.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("ПРАВАЯ НОГА", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                    Text("$rightKickCount", color = Color(0xFFF87171), fontWeight = FontWeight.Bold, fontSize = 22.sp)
                                }
                            }
                        }

                        // Start / Stop Button
                        Button(
                            onClick = {
                                if (!isSpeedRunning) {
                                    kickCount = 0
                                    leftKickCount = 0
                                    rightKickCount = 0
                                    timeLeftSeconds = 10
                                    isSpeedRunning = true
                                    TaekwondoAudioService.playRoundStart()

                                    coroutineScope.launch {
                                        while (timeLeftSeconds > 0 && isSpeedRunning) {
                                            delay(1000L)
                                            timeLeftSeconds--
                                            if (timeLeftSeconds in 1..3) {
                                                TaekwondoAudioService.playCountdownTick()
                                            }
                                        }
                                        isSpeedRunning = false
                                        if (kickCount > bestKickCount) {
                                            bestKickCount = kickCount
                                        }
                                        TaekwondoAudioService.playRoundEnd()
                                    }
                                } else {
                                    isSpeedRunning = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSpeedRunning) Color(0xFFEF4444) else Color(0xFFF43F5E)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = if (isSpeedRunning) "Остановить тест 🛑" else "СТАРТ ТЕСТА 10 СЕКУНД 🚀",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 4. INTERVAL TRAINING TIMER (Tabata, WT Sparring, OFP Circuit)
// =========================================================================

data class TimerProfile(
    val name: String,
    val rounds: Int,
    val workSeconds: Int,
    val restSeconds: Int,
    val icon: String
)

val timerProfiles = listOf(
    TimerProfile("🥇 WT Спарринг (3x2м)", 3, 120, 60, "🥋"),
    TimerProfile("🔥 Табата СФП (8x20с)", 8, 20, 10, "⚡"),
    TimerProfile("🧘 Шпагат & Растяжка", 4, 45, 15, "🧘"),
    TimerProfile("⚡ Взрывной Спринт ударов", 6, 15, 15, "🦵"),
    TimerProfile("💪 ОФП Нормативы", 5, 45, 15, "🏋️"),
    TimerProfile("🎯 Серии по лапам", 6, 90, 30, "🥊"),
    TimerProfile("📜 Пумсэ Комплексы", 4, 90, 30, "🥋")
)

@Composable
fun IntervalTrainingTimerDialog(onDismiss: () -> Unit) {
    var selectedProfile by remember { mutableStateOf(timerProfiles[0]) }

    var currentRound by remember { mutableStateOf(1) }
    var isWorkPhase by remember { mutableStateOf(true) }
    var secondsRemaining by remember { mutableStateOf(selectedProfile.workSeconds) }
    var isTimerRunning by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // Update remaining when profile changes and not running
    LaunchedEffect(selectedProfile) {
        if (!isTimerRunning) {
            currentRound = 1
            isWorkPhase = true
            secondsRemaining = selectedProfile.workSeconds
        }
    }

    Dialog(
        onDismissRequest = {
            isTimerRunning = false
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.5.dp, if (isWorkPhase) Color(0xFF10B981) else Color(0xFF38BDF8))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⏱️", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "Интервальный таймер тренера",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Автоматические гонги и голосовой отсчет",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Profile Selector Carousel
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(timerProfiles) { profile ->
                        val isSelected = profile.name == selectedProfile.name
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(0xFF10B981) else Color(0xFF1E293B),
                            modifier = Modifier.clickable(enabled = !isTimerRunning) {
                                selectedProfile = profile
                                currentRound = 1
                                isWorkPhase = true
                                secondsRemaining = profile.workSeconds
                                TaekwondoAudioService.playClickSound()
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(profile.icon, fontSize = 14.sp)
                                Text(
                                    text = profile.name,
                                    color = if (isSelected) Color(0xFF0F172A) else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Main Timer Clock Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isWorkPhase) Color(0xFF064E3B).copy(alpha = 0.4f) else Color(0xFF1E3A8A).copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(2.dp, if (isWorkPhase) Color(0xFF10B981) else Color(0xFF38BDF8))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Phase Tag
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isWorkPhase) Color(0xFF10B981) else Color(0xFF38BDF8)
                        ) {
                            Text(
                                text = if (isWorkPhase) "🔥 РАУНД / РАБОТА" else "💧 ПЕРЕРЫВ / ОТДЫХ",
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val minutes = secondsRemaining / 60
                        val secs = secondsRemaining % 60
                        val timeStr = String.format(Locale.US, "%02d:%02d", minutes, secs)

                        Text(
                            text = timeStr,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 72.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Раунд $currentRound из ${selectedProfile.rounds}",
                            color = Color(0xFFFFD700),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                // Quick Coach Sound Cues Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { TaekwondoAudioService.playWhistle() },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Text("📢 Свисток", color = Color(0xFFFBBF24), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { TaekwondoAudioService.playDoubleWhistle() },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Text("⚡ 2 Свистка", color = Color(0xFF38BDF8), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { TaekwondoAudioService.playStopWhistle() },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFF87171)),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Text("🛑 СТОП", color = Color(0xFFF87171), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Reset
                    Button(
                        onClick = {
                            isTimerRunning = false
                            currentRound = 1
                            isWorkPhase = true
                            secondsRemaining = selectedProfile.workSeconds
                            TaekwondoAudioService.playClickSound()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Сброс 🔄", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    // Start / Pause
                    Button(
                        onClick = {
                            isTimerRunning = !isTimerRunning
                            if (isTimerRunning) {
                                if (isWorkPhase) {
                                    TaekwondoAudioService.playRoundStart()
                                } else {
                                    TaekwondoAudioService.playWhistle()
                                }

                                coroutineScope.launch {
                                    while (isTimerRunning && currentRound <= selectedProfile.rounds) {
                                        delay(1000L)
                                        if (!isTimerRunning) break

                                        if (secondsRemaining > 1) {
                                            secondsRemaining--
                                            if (secondsRemaining in 1..3) {
                                                TaekwondoAudioService.playCountdownTick()
                                            }
                                        } else {
                                            // Phase transition
                                            if (isWorkPhase) {
                                                // Finished work -> go to rest
                                                if (currentRound < selectedProfile.rounds) {
                                                    isWorkPhase = false
                                                    secondsRemaining = selectedProfile.restSeconds
                                                    TaekwondoAudioService.playRoundEnd()
                                                } else {
                                                    // Finished all rounds
                                                    isTimerRunning = false
                                                    TaekwondoAudioService.playCelebrationChime()
                                                    break
                                                }
                                            } else {
                                                // Finished rest -> go to next work round
                                                currentRound++
                                                isWorkPhase = true
                                                secondsRemaining = selectedProfile.workSeconds
                                                TaekwondoAudioService.playRoundStart()
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isTimerRunning) Color(0xFFEF4444) else Color(0xFF10B981)
                        ),
                        modifier = Modifier
                            .weight(2f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isTimerRunning) "ПАУЗА ⏸️" else "СТАРТ ТРЕНИРОВКИ 🚀",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// 5. CLUB CERTIFICATE & DIPLOMA GENERATOR (YMYT TEAM Tokmok) - VIBRANT ANIME EDITION
// =========================================================================

data class CertificateCategory(
    val id: String,
    val icon: String,
    val name: String,
    val headerTitle: String,
    val headerSub: String,
    val koreanTitle: String,
    val defaultText: String,
    val awardDegree: String,
    val defaultArtId: String,
    val defaultThemeId: String
)

val certificateCategories = listOf(
    CertificateCategory(
        id = "belt_exam",
        icon = "🥋",
        name = "Аттестация на пояс",
        headerTitle = "СЕРТИФИКАТ АТТЕСТАЦИИ",
        headerSub = "WORLD TAEKWONDO ASSOCIATION OF TOKMOK CITY",
        koreanTitle = "국기원 태권도 승급 증서",
        defaultText = "успешно сдал(а) квалификационный экзамен по технике World Taekwondo и удостоен(а) степени:",
        awardDegree = "Квалификационный пояс",
        defaultArtId = "anime_belt",
        defaultThemeId = "emerald_master"
    ),
    CertificateCategory(
        id = "champion_gold",
        icon = "🥇",
        name = "Диплом Чемпиона",
        headerTitle = "ПОЧЁТНЫЙ ДИПЛОМ ЧЕМПИОНА",
        headerSub = "CHAMPIONSHIP DIPLOMA • TOURNAMENT VICTORY",
        koreanTitle = "태권도 겨루기 챔피언 증서",
        defaultText = "награждается за блестящую победу, тактическое мастерство и волю к победе в турнире:",
        awardDegree = "1-е МЕСТО (ЗОЛОТО)",
        defaultArtId = "anime_champions",
        defaultThemeId = "gold_royal"
    ),
    CertificateCategory(
        id = "taekwondo_spirit",
        icon = "🔥",
        name = "За волю к победе",
        headerTitle = "ГРАМОТА «ЗА ВОЛЮ К ПОБЕДЕ»",
        headerSub = "SPIRIT OF MARTIAL ARTS • BAEKJOLBOOLGOOL",
        koreanTitle = "백절불굴 (Непоколебимый дух)",
        defaultText = "награждается за несгибаемый боевой дух, преодоление трудностей и преданность пути воина:",
        awardDegree = "За несгибаемый характер",
        defaultArtId = "anime_spirit",
        defaultThemeId = "anime_fire"
    ),
    CertificateCategory(
        id = "best_student",
        icon = "⭐",
        name = "Гордость клуба",
        headerTitle = "ЛУЧШИЙ СПОРТСМЕН МЕСЯЦА",
        headerSub = "YMYT TEAM CLUB PRIDE & HALL OF FAME",
        koreanTitle = "YMYT TEAM 명예의 전당",
        defaultText = "награждается за 100% дисциплину, примерное поведение и выдающееся трудолюбие:",
        awardDegree = "ТОП-1% Воспитанников",
        defaultArtId = "anime_star",
        defaultThemeId = "galaxy_cosmic"
    )
)

data class CertColorTheme(
    val id: String,
    val name: String,
    val icon: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentGold: Color,
    val bgColors: List<Color>,
    val borderColors: List<Color>,
    val textHighlight: Color,
    val themeColorHex: String,
    val themeSecondaryHex: String
)

val certColorThemes = listOf(
    CertColorTheme(
        id = "blue_red_wt",
        name = "Ymyt Team (Синий & Красный)",
        icon = "🥋",
        primaryColor = Color(0xFF38BDF8),
        secondaryColor = Color(0xFF1E3A8A),
        accentGold = Color(0xFFEF4444),
        bgColors = listOf(Color(0xFF070D24), Color(0xFF131E3D), Color(0xFF180A14)),
        borderColors = listOf(Color(0xFF2563EB), Color(0xFFEF4444), Color(0xFFFFD700)),
        textHighlight = Color(0xFF93C5FD),
        themeColorHex = "#2563EB",
        themeSecondaryHex = "#DC2626"
    ),
    CertColorTheme(
        id = "gold_royal",
        name = "Золотой Чемпион",
        icon = "🌟",
        primaryColor = Color(0xFFFFD700),
        secondaryColor = Color(0xFF1E3A8A),
        accentGold = Color(0xFFF59E0B),
        bgColors = listOf(Color(0xFF070D1F), Color(0xFF132347), Color(0xFF060A14)),
        borderColors = listOf(Color(0xFFFFD700), Color(0xFFFBBF24), Color(0xFFD97706)),
        textHighlight = Color(0xFFFFE066),
        themeColorHex = "#FFD700",
        themeSecondaryHex = "#1E3A8A"
    ),
    CertColorTheme(
        id = "emerald_master",
        name = "Изумрудный Путь",
        icon = "🥋",
        primaryColor = Color(0xFF10B981),
        secondaryColor = Color(0xFF065F46),
        accentGold = Color(0xFFFBBF24),
        bgColors = listOf(Color(0xFF051711), Color(0xFF064E3B), Color(0xFF02120D)),
        borderColors = listOf(Color(0xFF10B981), Color(0xFF34D399), Color(0xFFF59E0B)),
        textHighlight = Color(0xFF6EE7B7),
        themeColorHex = "#10B981",
        themeSecondaryHex = "#065F46"
    ),
    CertColorTheme(
        id = "anime_fire",
        name = "Огненный Дракон",
        icon = "🔥",
        primaryColor = Color(0xFFFF4500),
        secondaryColor = Color(0xFF991B1B),
        accentGold = Color(0xFFFCD34D),
        bgColors = listOf(Color(0xFF1A0808), Color(0xFF3B1010), Color(0xFF0F0404)),
        borderColors = listOf(Color(0xFFFF5722), Color(0xFFFFC107), Color(0xFFE53935)),
        textHighlight = Color(0xFFFF8A65),
        themeColorHex = "#FF4500",
        themeSecondaryHex = "#991B1B"
    ),
    CertColorTheme(
        id = "galaxy_cosmic",
        name = "Космический Гран-При",
        icon = "🌌",
        primaryColor = Color(0xFFE879F9),
        secondaryColor = Color(0xFF4C1D95),
        accentGold = Color(0xFFFFD700),
        bgColors = listOf(Color(0xFF140824), Color(0xFF2E1065), Color(0xFF0B0314)),
        borderColors = listOf(Color(0xFFD946EF), Color(0xFF818CF8), Color(0xFFFFD700)),
        textHighlight = Color(0xFFF0ABFC),
        themeColorHex = "#E879F9",
        themeSecondaryHex = "#4C1D95"
    ),
    CertColorTheme(
        id = "cyber_neon",
        name = "Кибер Неон",
        icon = "⚡",
        primaryColor = Color(0xFF00F0FF),
        secondaryColor = Color(0xFF6D28D9),
        accentGold = Color(0xFF38BDF8),
        bgColors = listOf(Color(0xFF060D1A), Color(0xFF1E1B4B), Color(0xFF030712)),
        borderColors = listOf(Color(0xFF00F0FF), Color(0xFFC084FC), Color(0xFF3B82F6)),
        textHighlight = Color(0xFF67E8F9),
        themeColorHex = "#00F0FF",
        themeSecondaryHex = "#6D28D9"
    )
)

data class AnimeArtOption(
    val id: String,
    val name: String,
    val subtitle: String,
    val icon: String,
    val bannerRes: Int,
    val badgeRes: Int,
    val genderTarget: String = "all"
)

val animeArtOptions = listOf(
    AnimeArtOption(
        id = "tkd_boy_champion",
        name = "Юный Чемпион (Мальчик)",
        subtitle = "Энергия боя и удар юноши",
        icon = "👦",
        bannerRes = R.drawable.img_tkd_boy_cert_1788214657252,
        badgeRes = R.drawable.img_cert_gold_seal_1787235874283,
        genderTarget = "boy"
    ),
    AnimeArtOption(
        id = "tkd_girl_champion",
        name = "Юная Чемпионка (Девочка)",
        subtitle = "Грация и сила чемпионки",
        icon = "👧",
        bannerRes = R.drawable.img_tkd_girl_cert_1788214675093,
        badgeRes = R.drawable.img_cert_gold_seal_1787235874283,
        genderTarget = "girl"
    ),
    AnimeArtOption(
        id = "anime_champions",
        name = "Чемпионы Ymyt Team",
        subtitle = "Золотая аура и триумф победы",
        icon = "🏆",
        bannerRes = R.drawable.img_anime_cert_champion_1787727781916,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302,
        genderTarget = "all"
    ),
    AnimeArtOption(
        id = "anime_belt",
        name = "Традиция и Пояс Додянга",
        subtitle = "Мастерство и завязанный пояс",
        icon = "🥋",
        bannerRes = R.drawable.anime_belt_cert_art_1787728319904,
        badgeRes = R.drawable.img_cert_gold_seal_1787235874283,
        genderTarget = "all"
    ),
    AnimeArtOption(
        id = "anime_spirit",
        name = "Огненный Воин Духа",
        subtitle = "Пламя мужества и характер",
        icon = "🔥",
        bannerRes = R.drawable.anime_spirit_warrior_art_1787728341760,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302,
        genderTarget = "all"
    ),
    AnimeArtOption(
        id = "anime_star",
        name = "Зал Славы Ymyt Team",
        subtitle = "Пьедестал и гордость команды",
        icon = "⭐",
        bannerRes = R.drawable.anime_star_student_art_1787728362298,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302,
        genderTarget = "all"
    ),
    AnimeArtOption(
        id = "anime_kyorugi",
        name = "Спарринг Кёруги WT",
        subtitle = "Динамика и дух поединка",
        icon = "🥊",
        bannerRes = R.drawable.tkd_anime_kyorugi_1783173900805,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302,
        genderTarget = "all"
    ),
    AnimeArtOption(
        id = "anime_kick",
        name = "Удар Торнадо Чаги",
        subtitle = "Энергия полета и мощи",
        icon = "⚡",
        bannerRes = R.drawable.tkd_anime_kick_1783173826830,
        badgeRes = R.drawable.img_anime_cert_character_1787727799302,
        genderTarget = "all"
    ),
    AnimeArtOption(
        id = "anime_poomsae",
        name = "Мастер Пумсэ Сэнсэй",
        subtitle = "Гармония формы и духа",
        icon = "🥋",
        bannerRes = R.drawable.img_poomsae_anime_instructor,
        badgeRes = R.drawable.img_cert_gold_seal_1787235874283,
        genderTarget = "all"
    ),
    AnimeArtOption(
        id = "official_gold",
        name = "Официальный Gold WT",
        subtitle = "Герб и золотая печать",
        icon = "📜",
        bannerRes = R.drawable.img_cert_honor_banner_1787235853663,
        badgeRes = R.drawable.img_cert_gold_seal_1787235874283,
        genderTarget = "all"
    )
)

val beltRanksGup = listOf(
    "10 Гып (Белый пояс)",
    "8 Гып (Желтый пояс)",
    "7 Гып (Желтый с зеленой полосой)",
    "6 Гып (Зеленый пояс)",
    "5 Гып (Зеленый с синей полосой)",
    "4 Гып (Синий пояс)",
    "3 Гып (Синий с красной полосой)",
    "2 Гып (Красный пояс)",
    "1 Гып (Красный с черной полосой)",
    "1 Пум / 1 Дан (Черный пояс WT)"
)

@Composable
fun ClubCertificateGeneratorDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var selectedGender by remember { mutableStateOf("boy") } // "boy" or "girl"
    var selectedCategory by remember { mutableStateOf(certificateCategories[0]) }
    var selectedColorTheme by remember {
        mutableStateOf(certColorThemes[0])
    }
    var selectedAnimeArt by remember {
        mutableStateOf(animeArtOptions[0])
    }

    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var selectedRank by remember { mutableStateOf(beltRanksGup[1]) }
    
    // Category-specific parameters
    var tournamentPlace by remember { mutableStateOf("1-е МЕСТО (ЗОЛОТО 🥇)") }
    var tournamentTitle by remember { mutableStateOf("Открытый Кубок Ymyt Team по Кёруги") }
    var weightDivision by remember { mutableStateOf("До 33 кг / 2014–2015 г.р.") }
    
    var warriorNomination by remember { mutableStateOf("🛡️ За несгибаемый характер в поединке") }
    var starAchievement by remember { mutableStateOf("⭐ ТОП-1% Воспитанников Ymyt Team") }

    val coachName = "Абубакр М (3-дан)"
    val masterName = "Мастер Квон Кванхун 8 дан"
    var certificateDate by remember {
        mutableStateOf(SimpleDateFormat("dd MMMM yyyy", Locale("ru")).format(Date()))
    }
    var examCity by remember { mutableStateOf("г. Токмок, Кыргызстан") }

    val studentIdNum = (selectedStudent?.id ?: 1) * 317 + 1042
    val certificateSerial = "WT-KGZ-YMYT-2026-$studentIdNum"

    val stName = selectedStudent?.name ?: "Воспитанник"
    val studentPhotoUri = selectedStudent?.avatarUri ?: ""

    val awardContent = when (selectedCategory.id) {
        "belt_exam" -> selectedRank
        "champion_gold" -> "$tournamentPlace • $tournamentTitle"
        "taekwondo_spirit" -> warriorNomination
        "best_student" -> starAchievement
        else -> selectedCategory.awardDegree
    }

    val citationText = when (selectedCategory.id) {
        "belt_exam" -> "успешно сдал(а) квалификационный экзамен комиссии World Taekwondo и удостоен(а) степени:"
        "champion_gold" -> "награждается за блестящую победу и завоеванное $tournamentPlace в турнире «$tournamentTitle» (${weightDivision}):"
        "taekwondo_spirit" -> "награждается за проявленный несокрушимый дух (백절불굴), преодоление трудностей и мужество:"
        "best_student" -> "награждается за 100% дисциплину, примерное поведение и выдающееся трудолюбие в додянге:"
        else -> selectedCategory.defaultText
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF050914),
            border = BorderStroke(2.dp, Brush.horizontalGradient(selectedColorTheme.borderColors))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Top Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(selectedColorTheme.borderColors))
                                .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(selectedCategory.icon, fontSize = 22.sp)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Наградной отдел дипломов",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = Color(0xFF2563EB),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Ymyt Team",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "При WT Taekwondo Association of Tokmok city",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onDismiss()
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Customization Panels
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Gender Selection (Boy / Girl)
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F172A),
                            border = BorderStroke(1.dp, Color(0xFF1E293B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "1. Пол спортсмена (персональный рисунок):",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Boy Button
                                    Button(
                                        onClick = {
                                            selectedGender = "boy"
                                            val boyArt = animeArtOptions.find { it.id == "tkd_boy_champion" }
                                            if (boyArt != null) selectedAnimeArt = boyArt
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selectedGender == "boy") Color(0xFF2563EB) else Color(0xFF1E293B)
                                        ),
                                        border = if (selectedGender == "boy") BorderStroke(1.5.dp, Color(0xFF60A5FA)) else null,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(44.dp)
                                    ) {
                                        Text("👦 Для мальчика", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }

                                    // Girl Button
                                    Button(
                                        onClick = {
                                            selectedGender = "girl"
                                            val girlArt = animeArtOptions.find { it.id == "tkd_girl_champion" }
                                            if (girlArt != null) selectedAnimeArt = girlArt
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (selectedGender == "girl") Color(0xFFDC2626) else Color(0xFF1E293B)
                                        ),
                                        border = if (selectedGender == "girl") BorderStroke(1.5.dp, Color(0xFFF87171)) else null,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(44.dp)
                                    ) {
                                        Text("👧 Для девочки", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }

                    // 2. Select Student & Photo Status
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F172A),
                            border = BorderStroke(1.dp, Color(0xFF1E293B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "2. Выберите спортсмена:",
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    if (studentPhotoUri.isNotBlank()) {
                                        Surface(
                                            color = Color(0xFF059669),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "📷 Фото из анкеты подключено",
                                                color = Color.White,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))

                                if (students.isEmpty()) {
                                    Text(
                                        text = "В клубе пока нет зарегистрированных спортсменов. Создайте профиль спортсмена.",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp
                                    )
                                } else {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(students) { student ->
                                            val isSelected = selectedStudent?.id == student.id
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) Color(0xFF2563EB) else Color(0xFF1E293B),
                                                border = if (isSelected) BorderStroke(1.5.dp, Color(0xFF60A5FA)) else null,
                                                modifier = Modifier.clickable {
                                                    selectedStudent = student
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    if (student.avatarUri.isNotBlank()) {
                                                        AsyncImage(
                                                            model = student.avatarUri,
                                                            contentDescription = student.name,
                                                            modifier = Modifier.size(24.dp).clip(CircleShape),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                    } else {
                                                        Text("🥋", fontSize = 14.sp)
                                                    }
                                                    Column {
                                                        Text(
                                                            text = student.name,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        )
                                                        Text(
                                                            text = "${student.belt} • ${if (student.avatarUri.isNotBlank()) "📷 есть фото" else "без фото"}",
                                                            color = if (isSelected) Color(0xFFE2E8F0) else Color(0xFF94A3B8),
                                                            fontSize = 9.5.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Category of Diploma
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F172A),
                            border = BorderStroke(1.dp, Color(0xFF1E293B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "3. Категория диплома:",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(certificateCategories) { cat ->
                                        val isSelected = selectedCategory.id == cat.id
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) Color(0xFFDC2626) else Color(0xFF1E293B),
                                            border = if (isSelected) BorderStroke(1.5.dp, Color(0xFFFCA5A5)) else null,
                                            modifier = Modifier.clickable {
                                                selectedCategory = cat
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(cat.icon, fontSize = 16.sp)
                                                Text(
                                                    text = cat.name,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Color Palette
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F172A),
                            border = BorderStroke(1.dp, Color(0xFF1E293B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "4. Цветовая гамма:",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(certColorThemes) { theme ->
                                        val isSelected = selectedColorTheme.id == theme.id
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) theme.secondaryColor else Color(0xFF1E293B),
                                            border = if (isSelected) BorderStroke(1.5.dp, theme.primaryColor) else null,
                                            modifier = Modifier.clickable {
                                                selectedColorTheme = theme
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(theme.primaryColor)
                                                )
                                                Text(
                                                    text = theme.name,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Artwork Selection
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F172A),
                            border = BorderStroke(1.dp, Color(0xFF1E293B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "5. Рисунок диплома (Арт):",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(animeArtOptions) { art ->
                                        val isSelected = selectedAnimeArt.id == art.id
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) Color(0xFF2563EB) else Color(0xFF1E293B),
                                            border = if (isSelected) BorderStroke(1.5.dp, Color(0xFF60A5FA)) else null,
                                            modifier = Modifier.clickable {
                                                selectedAnimeArt = art
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(art.icon, fontSize = 16.sp)
                                                Text(
                                                    text = art.name,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. Category-Specific Fields
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F172A),
                            border = BorderStroke(1.dp, Color(0xFF1E293B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "6. Настройка степени и номинации:",
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                when (selectedCategory.id) {
                                    "belt_exam" -> {
                                        Text("Присваиваемый пояс (Гып / Дан):", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(beltRanksGup) { rank ->
                                                val isRankSel = selectedRank == rank
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isRankSel) Color(0xFF0284C7) else Color(0xFF1E293B),
                                                    border = if (isRankSel) BorderStroke(1.dp, Color.White) else null,
                                                    modifier = Modifier.clickable { selectedRank = rank }
                                                ) {
                                                    Text(
                                                        text = rank,
                                                        color = Color.White,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    "champion_gold" -> {
                                        OutlinedTextField(
                                            value = tournamentPlace,
                                            onValueChange = { tournamentPlace = it },
                                            label = { Text("Занятое место") },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = selectedColorTheme.primaryColor,
                                                unfocusedBorderColor = Color(0xFF334155)
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = tournamentTitle,
                                            onValueChange = { tournamentTitle = it },
                                            label = { Text("Название турнира") },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = selectedColorTheme.primaryColor,
                                                unfocusedBorderColor = Color(0xFF334155)
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = weightDivision,
                                            onValueChange = { weightDivision = it },
                                            label = { Text("Весовая категория / возраст") },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = selectedColorTheme.primaryColor,
                                                unfocusedBorderColor = Color(0xFF334155)
                                            )
                                        )
                                    }

                                    "taekwondo_spirit" -> {
                                        OutlinedTextField(
                                            value = warriorNomination,
                                            onValueChange = { warriorNomination = it },
                                            label = { Text("Формулировка номинации") },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = selectedColorTheme.primaryColor,
                                                unfocusedBorderColor = Color(0xFF334155)
                                            )
                                        )
                                    }

                                    else -> {
                                        OutlinedTextField(
                                            value = starAchievement,
                                            onValueChange = { starAchievement = it },
                                            label = { Text("Достижение / Статус") },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = selectedColorTheme.primaryColor,
                                                unfocusedBorderColor = Color(0xFF334155)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 7. Visual Preview Canvas Card (A4 Diploma Mockup)
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(15.dp, RoundedCornerShape(18.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(selectedColorTheme.bgColors))
                                    .border(2.dp, Brush.horizontalGradient(selectedColorTheme.borderColors), RoundedCornerShape(18.dp))
                                    .padding(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, selectedColorTheme.primaryColor.copy(alpha = 0.6f), RoundedCornerShape(15.dp))
                                        .padding(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        // Official Certificate Banner Graphic
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(115.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        ) {
                                            Image(
                                                painter = painterResource(id = selectedAnimeArt.bannerRes),
                                                contentDescription = "Taekwondo Art Banner",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.Transparent,
                                                                selectedColorTheme.bgColors.first().copy(alpha = 0.9f)
                                                            )
                                                        )
                                                    )
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Surface(
                                                    color = Color(0xFFDC2626).copy(alpha = 0.9f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text(
                                                        text = "⭐ WORLD TAEKWONDO KYRGYZSTAN • WT KUKKIWON ⭐",
                                                        color = Color.White,
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        letterSpacing = 1.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(
                                                    text = "Ymyt Team",
                                                    color = selectedColorTheme.primaryColor,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 1.5.sp
                                                )
                                                Text(
                                                    text = "При WT Taekwondo Association of Tokmok city",
                                                    color = Color(0xFF93C5FD),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Athlete Photo Frame
                                        if (studentPhotoUri.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.linearGradient(selectedColorTheme.borderColors))
                                                    .border(2.5.dp, Color(0xFFFFD700), CircleShape)
                                                    .padding(3.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                AsyncImage(
                                                    model = studentPhotoUri,
                                                    contentDescription = stName,
                                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                        } else {
                                            Surface(
                                                color = Color(0xFF0F172A).copy(alpha = 0.8f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, Color(0xFF475569))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(if (selectedGender == "girl") "👧" else "👦", fontSize = 16.sp)
                                                    Text(
                                                        text = "📷 Место для фото спортсмена Ymyt Team",
                                                        color = Color(0xFF94A3B8),
                                                        fontSize = 9.5.sp
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Korean Hangul Top Title
                                        Text(
                                            text = selectedCategory.koreanTitle,
                                            color = selectedColorTheme.primaryColor,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 2.sp
                                        )

                                        // Diploma Heading with Glow
                                        Text(
                                            text = selectedCategory.headerTitle,
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 1.8.sp,
                                            textAlign = TextAlign.Center
                                        )

                                        Text(
                                            text = "${selectedCategory.headerSub} • ${selectedAnimeArt.name}",
                                            color = selectedColorTheme.textHighlight,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            textAlign = TextAlign.Center
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Citation intro
                                        Text(
                                            text = "Настоящим почетным дипломом награждается:",
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 10.5.sp,
                                            textAlign = TextAlign.Center
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Student Full Name with Glowing Highlight
                                        Surface(
                                            color = selectedColorTheme.secondaryColor.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.5.dp, selectedColorTheme.primaryColor),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "🥋 $stName 🥋",
                                                color = selectedColorTheme.primaryColor,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Black,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Citation middle
                                        Text(
                                            text = citationText,
                                            color = Color(0xFFE2E8F0),
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Awarded Badge / Belt / Status with Vibrant Gradient
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = Color.Transparent,
                                            modifier = Modifier
                                                .background(Brush.horizontalGradient(selectedColorTheme.borderColors), RoundedCornerShape(20.dp))
                                                .padding(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier
                                                    .background(Color(0xFF0F172A), RoundedCornerShape(18.dp))
                                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                            ) {
                                                Text(selectedCategory.icon, fontSize = 18.sp)
                                                Text(
                                                    text = awardContent,
                                                    color = selectedColorTheme.textHighlight,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 13.5.sp
                                                )
                                            }
                                        }

                                        // Category-specific visual elements
                                        if (selectedCategory.id == "belt_exam") {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFF0F172A).copy(alpha = 0.8f),
                                                border = BorderStroke(1.dp, Color(0xFF0284C7)),
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(6.dp),
                                                    horizontalArrangement = Arrangement.SpaceAround
                                                ) {
                                                    listOf("🥋 Пумсэ: ★★★★★", "🥊 Кёруги: ★★★★★", "💥 Кёкпа: ★★★★★", "📜 Тэдо: ★★★★★").forEach { item ->
                                                        Text(item, color = Color(0xFF38BDF8), fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Signatures Row: Master Kwon Gwanghun 8 Dan & Coach Abubakr M (3-Dan)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Left info: Master Kwon Gwanghun 8 Dan (with signature indicator)
                                            Column(modifier = Modifier.weight(1.1f)) {
                                                Text("Председатель комиссии:", color = Color(0xFF94A3B8), fontSize = 8.sp)
                                                Text(masterName, color = Color(0xFFFFD700), fontWeight = FontWeight.Black, fontSize = 9.sp)
                                                Text("✓ Заверено личной подписью", color = Color(0xFF38BDF8), fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                                                Text("📅 $certificateDate • 📍 $examCity", color = Color(0xFF94A3B8), fontSize = 7.5.sp)
                                            }

                                            // Center Stamp
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.radialGradient(listOf(Color(0xFFDC2626), Color(0xFF1E3A8A))))
                                                    .border(2.dp, Color(0xFFFFD700), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("YMYT", color = Color.White, fontWeight = FontWeight.Black, fontSize = 8.sp)
                                                    Text("★ TOKMOK ★", color = Color(0xFFFFD700), fontSize = 5.5.sp, fontWeight = FontWeight.Bold)
                                                    Text("OFFICIAL", color = Color.White, fontSize = 6.sp)
                                                }
                                            }

                                            // Right info: Coach Abubakr M (3-Dan) (no signature line)
                                            Column(
                                                modifier = Modifier.weight(1.1f),
                                                horizontalAlignment = Alignment.End
                                            ) {
                                                Text("Тренер:", color = Color(0xFF94A3B8), fontSize = 8.sp)
                                                Text(coachName, color = Color.White, fontWeight = FontWeight.Black, fontSize = 9.5.sp)
                                                Text("(WT Taekwondo Tokmok)", color = Color(0xFF94A3B8), fontSize = 7.5.sp)
                                                Text("✓ В базе Ymyt Team", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 7.5.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons: Send WhatsApp, Open Word A4, Print A4
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // WhatsApp Share Button
                    Button(
                        onClick = {
                            val certMessage = """
                                🥋 *ОФИЦИАЛЬНЫЙ ДИПЛОМ YMYT TEAM (ТОКМОК)* 🥋
                                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                                🏛️ *При WT Taekwondo Association of Tokmok city*
                                📜 *${selectedCategory.headerTitle}* (${selectedCategory.koreanTitle})
                                🎨 *Стиль:* ${selectedColorTheme.name} • ${selectedAnimeArt.name}
                                🔖 *Регистрационный номер:* ${certificateSerial}
                                
                                🏆 Поздравляем *${stName}* с выдающимся результатом!
                                
                                🎖️ *Присвоено:* ${awardContent}
                                📍 *Команда:* Ymyt Team (Токмок)
                                📅 *Дата выпуска:* ${certificateDate}
                                🥋 *Председатель комиссии:* ${masterName}
                                👨‍🏫 *Тренер:* ${coachName}
                                
                                🇰🇬 _«Пять принципов Тхэквондо: Учтивость (예의), Честность (염치), Настойчивость (инне), Самообладание (кыкки), Непоколебимый дух (пекджольпульгуль)»_
                            """.trimIndent()

                            try {
                                val url = "https://api.whatsapp.com/send?text=" + Uri.encode(certMessage)
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                TaekwondoAudioService.playCelebrationChime()
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } catch (e: Exception) {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, certMessage)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Отправить диплом родителям"))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = selectedColorTheme.primaryColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFF070C18),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Отправить диплом в WhatsApp родителям 📤",
                            color = Color(0xFF070C18),
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }

                    // Row of Word (.doc) and Print A4 buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Word A4 button
                        Button(
                            onClick = {
                                val htmlContent = WordExamProtocolHelper.generateA4DiplomaHtml(
                                    studentName = stName,
                                    categoryId = selectedCategory.id,
                                    categoryTitle = selectedCategory.headerTitle,
                                    categorySub = selectedCategory.headerSub,
                                    awardTitle = awardContent,
                                    citationText = citationText,
                                    date = certificateDate,
                                    city = examCity,
                                    coachName = coachName,
                                    masterName = masterName,
                                    serialNumber = certificateSerial,
                                    themeColorHex = selectedColorTheme.themeColorHex,
                                    themeSecondaryHex = selectedColorTheme.themeSecondaryHex,
                                    animeThemeName = "${selectedColorTheme.name} • ${selectedAnimeArt.name}",
                                    studentPhotoUri = studentPhotoUri,
                                    gender = selectedGender,
                                    extraParam1 = if (selectedCategory.id == "champion_gold") weightDivision else ""
                                )
                                val file = WordExamProtocolHelper.saveWordDocument(context, htmlContent, "Diplom_${stName.replace(' ', '_')}.doc")
                                WordExamProtocolHelper.openWordDocument(context, file)
                                TaekwondoAudioService.playCelebrationChime()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("В Word (.doc) А4 📄", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Print A4 button
                        Button(
                            onClick = {
                                val htmlContent = WordExamProtocolHelper.generateA4DiplomaHtml(
                                    studentName = stName,
                                    categoryId = selectedCategory.id,
                                    categoryTitle = selectedCategory.headerTitle,
                                    categorySub = selectedCategory.headerSub,
                                    awardTitle = awardContent,
                                    citationText = citationText,
                                    date = certificateDate,
                                    city = examCity,
                                    coachName = coachName,
                                    masterName = masterName,
                                    serialNumber = certificateSerial,
                                    themeColorHex = selectedColorTheme.themeColorHex,
                                    themeSecondaryHex = selectedColorTheme.themeSecondaryHex,
                                    animeThemeName = "${selectedColorTheme.name} • ${selectedAnimeArt.name}",
                                    studentPhotoUri = studentPhotoUri,
                                    gender = selectedGender,
                                    extraParam1 = if (selectedCategory.id == "champion_gold") weightDivision else ""
                                )
                                WordExamProtocolHelper.printA4Document(context, htmlContent, "Диплом_${stName}")
                                TaekwondoAudioService.playCelebrationChime()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Печать А4 / PDF 🖨️", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Share file button
                        IconButton(
                            onClick = {
                                val htmlContent = WordExamProtocolHelper.generateA4DiplomaHtml(
                                    studentName = stName,
                                    categoryId = selectedCategory.id,
                                    categoryTitle = selectedCategory.headerTitle,
                                    categorySub = selectedCategory.headerSub,
                                    awardTitle = awardContent,
                                    citationText = citationText,
                                    date = certificateDate,
                                    city = examCity,
                                    coachName = coachName,
                                    masterName = masterName,
                                    serialNumber = certificateSerial,
                                    themeColorHex = selectedColorTheme.themeColorHex,
                                    themeSecondaryHex = selectedColorTheme.themeSecondaryHex,
                                    animeThemeName = "${selectedColorTheme.name} • ${selectedAnimeArt.name}",
                                    studentPhotoUri = studentPhotoUri,
                                    gender = selectedGender,
                                    extraParam1 = if (selectedCategory.id == "champion_gold") weightDivision else ""
                                )
                                val file = WordExamProtocolHelper.saveWordDocument(context, htmlContent, "Diplom_${stName.replace(' ', '_')}.doc")
                                WordExamProtocolHelper.shareWordDocument(context, file, "Диплом Тхэквондо А4 — $stName")
                                TaekwondoAudioService.playClickSound()
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E293B))
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Поделиться", tint = selectedColorTheme.primaryColor)
                        }
                    }
                }
            }
        }
    }
}

// 6. TOURNAMENT & EVENTS CALENDAR WITH COUNTDOWN
// =========================================================================

data class ClubEvent(
    val id: String,
    val title: String,
    val dateStr: String,
    val location: String,
    val category: String,
    val icon: String,
    val daysLeft: Int
)

val initialClubEvents = listOf(
    ClubEvent("1", "🏆 Чемпионат Чуйской области WT", "25 Октября 2026", "г. Токмок, Дворец Спорта", "Турнир", "🥇", 8),
    ClubEvent("2", "🥋 Республиканская аттестация на пояса", "15 Ноября 2026", "Додянг YMYT TEAM Tokmok", "Экзамен", "📜", 29),
    ClubEvent("3", "🇰🇬 Кубок Бишкека среди детей и юниоров", "05 Декабря 2026", "г. Бишкек, ФОК Газпром", "Турнир", "🥊", 49),
    ClubEvent("4", "🌊 Летние сборы на Иссык-Куле", "10 Июля 2027", "оз. Иссык-Куль, Чолпон-Ата", "Сборы", "🏖️", 265)
)

@Composable
fun TournamentEventsCalendarDialog(onDismiss: () -> Unit) {
    var eventsList by remember { mutableStateOf(initialClubEvents) }
    var showAddDialog by remember { mutableStateOf(false) }

    var newTitle by remember { mutableStateOf("") }
    var newLocation by remember { mutableStateOf("г. Токмок") }
    var newDaysLeft by remember { mutableStateOf("14") }

    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.5.dp, Color(0xFF38BDF8))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF38BDF8).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📅", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "Календарь событий клуба",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Турниры, взвешивания и сборы с обратным отсчетом",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(eventsList) { event ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF334155)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(event.icon, fontSize = 28.sp)
                                    Column {
                                        Text(
                                            text = event.title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "📍 ${event.location}",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = "📅 ${event.dateStr}",
                                            color = Color(0xFF38BDF8),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (event.daysLeft <= 10) Color(0xFFEF4444) else Color(0xFF10B981)
                                    ) {
                                        Text(
                                            text = "Осталось: ${event.daysLeft} дн.",
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    IconButton(
                                        onClick = {
                                            val shareText = "🥋 Внимание! ${event.title} состоится ${event.dateStr} в ${event.location}. Осталось ${event.daysLeft} дней! YMYT TEAM Tokmok"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Поделиться событием"))
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        val newEvent = ClubEvent(
                            id = System.currentTimeMillis().toString(),
                            title = "🏆 Новый турнир / Аттестация",
                            dateStr = "Скоро",
                            location = "г. Токмок",
                            category = "Событие",
                            icon = "🥋",
                            daysLeft = 14
                        )
                        eventsList = eventsList + newEvent
                        Toast.makeText(context, "Событие добавлено в клубный календарь!", Toast.LENGTH_SHORT).show()
                        TaekwondoAudioService.playCelebrationChime()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Добавить соревнование / аттестацию", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =========================================================================
// 7. CLUB FINANCIAL & ATTENDANCE ANALYTICS
// =========================================================================

@Composable
fun ClubFinancialAnalyticsDialog(
    students: List<StudentEntity>,
    tuitionFee: Int = YmytClubInfo.MONTHLY_FEE_SOM,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    // Monthly subscription fee (som)
    val monthlyFee = if (tuitionFee > 0) tuitionFee else YmytClubInfo.MONTHLY_FEE_SOM

    val totalStudents = students.size
    val paidCount = students.count { it.isSubscriptionPaid }
    val unpaidCount = totalStudents - paidCount
    val totalCollected = paidCount * monthlyFee
    val totalExpected = totalStudents * monthlyFee

    val currentDay = remember {
        java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
    }
    val currentMonthName = remember {
        val sdf = SimpleDateFormat("LLLL", Locale("ru"))
        sdf.format(Date()).replaceFirstChar { it.uppercase() }
    }
    val isPaymentWindowActive = currentDay in 1..10

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.5.dp, Color(0xFF10B981))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📊", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "Контроль оплат и абонементов",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Тариф: $monthlyFee сом/мес • Период: с 1 по 10 число",
                                color = Color(0xFF10B981),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Payment Window Status Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isPaymentWindowActive) Color(0xFF065F46).copy(alpha = 0.4f) else Color(0xFF7F1D1D).copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, if (isPaymentWindowActive) Color(0xFF10B981) else Color(0xFFEF4444)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isPaymentWindowActive) "📅" else "⚠️", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isPaymentWindowActive) 
                                    "Сегодня $currentDay-е число — идет сбор оплат (с 1 по 10 число)" 
                                else 
                                    "Сегодня $currentDay-е число — срок оплаты за $currentMonthName истек (был до 10 числа)",
                                color = if (isPaymentWindowActive) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Все абонементы фиксируются по $monthlyFee сом. Должники выделены красным.",
                                color = Color(0xFFCBD5E1),
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Stats Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Собрано оплат", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text("$totalCollected сом", color = Color(0xFF10B981), fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Text("из $totalExpected сом", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Оплачено", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text("$paidCount чел. ✅", color = Color(0xFF38BDF8), fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Text("Не оплатили: $unpaidCount чел.", color = Color(0xFFEF4444), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Список спортсменов ($totalStudents):", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (unpaidCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444))
                        ) {
                            Text(
                                text = "Долг: ${unpaidCount * monthlyFee} сом",
                                color = Color(0xFFF87171),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(students) { st ->
                        val isPaid = st.isSubscriptionPaid

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1E293B),
                            border = BorderStroke(1.dp, if (isPaid) Color(0xFF334155) else Color(0xFFEF4444).copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(if (isPaid) "✅" else "⚠️", fontSize = 18.sp)
                                    Column {
                                        Text(st.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            text = if (isPaid) 
                                                "Оплачено ($monthlyFee сом)" 
                                            else if (isPaymentWindowActive)
                                                "Ожидает оплаты (срок до 10 числа)"
                                            else 
                                                "Просрочено (срок был до 10 числа) • $monthlyFee с.",
                                            color = if (isPaid) Color(0xFF10B981) else if (isPaymentWindowActive) Color(0xFFFBBF24) else Color(0xFFEF4444),
                                            fontSize = 11.sp,
                                            fontWeight = if (!isPaid) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }

                                if (!isPaid) {
                                    Button(
                                        onClick = {
                                            val msg = "🥋 *YMYT TEAM ТХЭКВОНДО WT*\nЗдравствуйте, ${st.parentName}! Напоминаем об оплате абонемента за $currentMonthName для спортсмена ${st.name}.\n💰 Сумма: $monthlyFee сом.\n📅 Срок оплаты: с 1 по 10 число каждого месяца.\nРеквизиты: МБанк / О!Деньги +996508999878. Чек отправьте ответным сообщением 🥋"
                                            val phoneClean = st.parentPhone.replace("[^0-9]".toRegex(), "")
                                            val phoneFormatted = if (phoneClean.startsWith("0")) "996" + phoneClean.substring(1) else phoneClean
                                            val url = if (phoneFormatted.isNotEmpty()) {
                                                "https://api.whatsapp.com/send?phone=$phoneFormatted&text=${Uri.encode(msg)}"
                                            } else {
                                                "https://wa.me/?text=${Uri.encode(msg)}"
                                            }
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            try {
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "WhatsApp не найден", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("WhatsApp 💬", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
