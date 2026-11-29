package com.example.ui

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.StudentEntity
import com.example.data.ScheduleSlotEntity

// =========================================================================
// 1. INTERACTIVE BELT TYING GUIDE DIALOG (4-STEP DOJAN MASTER GUIDE)
// =========================================================================
@Composable
fun BeltTyingGuideDialog(
    onDismiss: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }

    val steps = listOf(
        TyingStep(
            stepNumber = 1,
            title = "1. Центровка пояса",
            description = "Сложите пояс пополам, чтобы найти середину (Тти). Приложите центр пояса к пупку поверх Добока и оберните оба конца вокруг талии за спину.",
            koreanTerm = "ТТИ (띠) — Пояс тхэквондо",
            tip = "Следите, чтобы левая пола добока была поверх правой!"
        ),
        TyingStep(
            stepNumber = 2,
            title = "2. Перекрест и первый захват",
            description = "Перекрестите концы за спиной и выведите их вперед. Наложите правый конец на левый. Верхний конец проденьте снизу вверх под ОБА слоя пояса.",
            koreanTerm = "ОПХО (엎어) — Верхний захват",
            tip = "Подтягивайте пояс плотно, чтобы он не сползал во время прыжков и ударов ног."
        ),
        TyingStep(
            stepNumber = 3,
            title = "3. Формирование узла",
            description = "Выровняйте длину обоих концов. Нижний конец загните влево, а верхний перекиньте через него и проденьте в образовавшуюся петлю.",
            koreanTerm = "МЭДУП (매듭) — Узел пояса",
            tip = "Узел должен образовывать форму ромба или стрелы, смотрящей вправо."
        ),
        TyingStep(
            stepNumber = 4,
            title = "4. Финальная затяжка",
            description = "Резким уверенным движением потяните оба конца в противоположные стороны по горизонтали. Проверьте, чтобы концы пояса были одинаковой длины.",
            koreanTerm = "СИДЖАК (시작) — Готов к тренировке!",
            tip = "Одинаковая длина концов символизирует баланс разума и тела (Ым и Ян)."
        )
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.5.dp, Color(0xFFFFD700))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = Color(0xFFFFD700), modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🥋", fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Как завязать пояс 🥋", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Text("Интерактивный 4-шаговый мастер-класс", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Step Indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..4).forEach { stepNum ->
                        val isCurrent = stepNum == currentStep
                        val isDone = stepNum < currentStep

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isCurrent -> Color(0xFFFFD700)
                                isDone -> Color(0xFF10B981)
                                else -> Color(0xFF1E293B)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .bounceClick { currentStep = stepNum }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (isDone) "Шаг $stepNum ✔" else "Шаг $stepNum",
                                    color = if (isCurrent) Color(0xFF0F172A) else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Current Step Card
                val active = steps[currentStep - 1]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF334155))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(active.title, color = Color(0xFFFFD700), fontSize = 16.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(active.description, color = Color(0xFFF1F5F9), fontSize = 13.sp, lineHeight = 19.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Korean term pronunciation chip
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1E3A8A).copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.5f)),
                            modifier = Modifier.bounceClick {
                                TaekwondoAudioService.speakKorean(active.koreanTerm)
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(active.koreanTerm, color = Color(0xFF93C5FD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.VolumeUp, contentDescription = "Озвучить", tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Pro-Tip
                        Row(verticalAlignment = Alignment.Top) {
                            Text("💡", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(active.tip, color = Color(0xFFFCD34D), fontSize = 11.5.sp, lineHeight = 15.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            modifier = Modifier.weight(1f).height(44.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFF475569)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("◀ Назад")
                        }
                    }

                    Button(
                        onClick = {
                            if (currentStep < 4) {
                                currentStep++
                                TaekwondoAudioService.playRingBell()
                            } else {
                                TaekwondoAudioService.playVictoryChime()
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (currentStep < 4) "Далее ▶" else "Готово! 🥋",
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

private data class TyingStep(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val koreanTerm: String,
    val tip: String
)

// =========================================================================
// 2. VIRTUAL TROPHY & MEDALS DISPLAY SHELF
// =========================================================================
@Composable
fun TrophyShelfCard(
    student: StudentEntity,
    onOpenAddTrophy: () -> Unit
) {
    val trophies = remember(student.achievements) {
        listOf(
            TrophyItem("🥇", "Золото (1 место)", "Открытый Кубок Токмока", "2025", Color(0xFFFFD700)),
            TrophyItem("🥈", "Серебро (2 место)", "Чемпионат Чуйской области WT", "2024", Color(0xFFE2E8F0)),
            TrophyItem("🥉", "Бронза (3 место)", "YMYT Winter Cup", "2024", Color(0xFFCD7F32)),
            TrophyItem("🏆", "Лучшая техника", "Новогодний турнир СК YMYT", "2024", Color(0xFFFFD700))
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color(0xFFFEF3C7), modifier = Modifier.size(32.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🏆", fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Витрина трофеев и наград 🥇",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF2563EB).copy(alpha = 0.1f),
                    modifier = Modifier.bounceClick(onClick = onOpenAddTrophy)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ Награда", color = Color(0xFF2563EB), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Medals Row Shelf
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(trophies) { trophy ->
                    Card(
                        modifier = Modifier
                            .width(130.dp)
                            .shadow(2.dp, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, trophy.accentColor.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(trophy.icon, fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = trophy.place,
                                color = trophy.accentColor,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = trophy.tournament,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                lineHeight = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = trophy.year,
                                color = Color.Gray,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class TrophyItem(
    val icon: String,
    val place: String,
    val tournament: String,
    val year: String,
    val accentColor: Color
)

// =========================================================================
// 3. WEIGHT CATEGORY CONTROL & PRE-COMPETITION TRACKER
// =========================================================================
@Composable
fun WeightCategoryCard(
    student: StudentEntity
) {
    var targetCategory by remember { mutableStateOf("До 33 кг (Кадеты)") }
    var currentWeightStr by remember { mutableStateOf("32.6") }
    var showEditDialog by remember { mutableStateOf(false) }

    val currentWeight = currentWeightStr.toDoubleOrNull() ?: 32.6
    val targetLimit = 33.0
    val delta = currentWeight - targetLimit
    val isInWeight = delta <= 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color(0xFFE0E7FF), modifier = Modifier.size(32.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("⚖️", fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Весовая категория WT ⚖️",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text("Контроль перед взвешиванием", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isInWeight) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                    border = BorderStroke(1.dp, if (isInWeight) Color(0xFF16A34A) else Color(0xFFDC2626))
                ) {
                    Text(
                        text = if (isInWeight) "В НОРМЕ ✔" else "ПЕРЕВЕС ⚠️",
                        color = if (isInWeight) Color(0xFF16A34A) else Color(0xFFDC2626),
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Gauge Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Категория: $targetCategory", color = Color(0xFF1E293B), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = "Текущий вес: ${String.format("%.1f", currentWeight)} кг (Лимит: ${targetLimit.toInt()} кг)",
                            color = Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isInWeight) "${String.format("%.1f", delta)} кг" else "+${String.format("%.1f", delta)} кг",
                            color = if (isInWeight) Color(0xFF16A34A) else Color(0xFFDC2626),
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text("запас до лимита", color = Color.Gray, fontSize = 9.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Hydration Advice
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💧", fontSize = 12.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Пейте чистую воду небольшими глотками и избегайте соленого за 2 дня до взвешивания.",
                    fontSize = 11.sp,
                    color = Color(0xFF475569)
                )
            }
        }
    }
}

// =========================================================================
// 4. PRE-TRAINING CHECKLIST CARD
// =========================================================================
@Composable
fun PreTrainingChecklistCard() {
    var item1 by remember { mutableStateOf(true) }
    var item2 by remember { mutableStateOf(true) }
    var item3 by remember { mutableStateOf(false) }
    var item4 by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color(0xFFEFF6FF), modifier = Modifier.size(32.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🎒", fontSize = 16.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Чек-лист сборов в Додянг 🥋",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text("Проверьте экипировку перед выходом", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                val allDone = item1 && item2 && item3 && item4
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (allDone) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = if (allDone) "ГОТОВ 💯" else "СБОРЫ 🎒",
                        color = if (allDone) Color(0xFF16A34A) else Color(0xFFD97706),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            ChecklistRow(title = "Добок (форма) и пояс", checked = item1, onCheckedChange = { item1 = it })
            ChecklistRow(title = "Защита (щитки на ноги и руки)", checked = item2, onCheckedChange = { item2 = it })
            ChecklistRow(title = "Перчатки WT и капа для спаррингов", checked = item3, onCheckedChange = { item3 = it })
            ChecklistRow(title = "Бутылка воды и сменная обувь", checked = item4, onCheckedChange = { item4 = it })
        }
    }
}

/**
 * Quick access cards for parents and young martial artists.
 */
@Composable
fun ParentAthleticPortalShortcutsRow(
    onOpenBeltGuide: () -> Unit,
    onOpenKoreanGlossary: () -> Unit,
    onOpenPoomsaeGuide: () -> Unit,
    onOpenReflexTest: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🥋", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Обучение и подготовка спортсмена",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF1E293B)
                    )
                }
                Text("WT Tokmok", fontSize = 10.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    ParentToolChip(
                        title = "Как завязать\nпояс",
                        icon = "🥋",
                        bgColor = Color(0xFFEFF6FF),
                        textColor = Color(0xFF1D4ED8),
                        onClick = onOpenBeltGuide
                    )
                }
                item {
                    ParentToolChip(
                        title = "Корейские\nслова и тест",
                        icon = "🇰🇷",
                        bgColor = Color(0xFFF0FDF4),
                        textColor = Color(0xFF15803D),
                        onClick = onOpenKoreanGlossary
                    )
                }
                item {
                    ParentToolChip(
                        title = "Справочник\nПхумсэ",
                        icon = "📖",
                        bgColor = Color(0xFFFEF3C7),
                        textColor = Color(0xFFB45309),
                        onClick = onOpenPoomsaeGuide
                    )
                }
                item {
                    ParentToolChip(
                        title = "Тест скорости\nударов",
                        icon = "⚡",
                        bgColor = Color(0xFFFFF1F2),
                        textColor = Color(0xFFBE123C),
                        onClick = onOpenReflexTest
                    )
                }
                item {
                    ParentToolChip(
                        title = "Календарь\nсобытий",
                        icon = "📅",
                        bgColor = Color(0xFFF5F3FF),
                        textColor = Color(0xFF6D28D9),
                        onClick = onOpenCalendar
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentToolChip(
    title: String,
    icon: String,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.2f)),
        modifier = Modifier
            .width(96.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun ChecklistRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF2563EB))
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                color = if (checked) Color(0xFF1E293B) else Color(0xFF64748B),
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

// =========================================================================
// 8. PARENT QUICK TOOLS ACTION CARD & HUBS (ORDERED & STRUCTURED)
// =========================================================================
@Composable
fun ParentQuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ParentSchoolHub(
    student: StudentEntity,
    onOpenBeltGuide: () -> Unit,
    onOpenKoreanGlossary: () -> Unit,
    onOpenPoomsaeGuide: () -> Unit,
    onOpenReflexTest: () -> Unit,
    onOpenSyllabus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick summary banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFEFF6FF),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF2563EB),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🥋", fontSize = 18.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Академия и аттестации Taekwondo WT",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF1E3A8A)
                    )
                    Text(
                        text = "Пояс спортсмена: ${student.belt} • Всё для экзаменов и домашних занятий",
                        fontSize = 11.sp,
                        color = Color(0xFF3B82F6)
                    )
                }
            }
        }

        // Tools cards
        ParentQuickActionCard(
            title = "Программа аттестации на пояс 📜",
            subtitle = "Требования на пояса (гып): удары, стойки, теория и нормативы",
            icon = Icons.Default.MenuBook,
            color = Color(0xFFF59E0B),
            onClick = onOpenSyllabus
        )

        ParentQuickActionCard(
            title = "Инструкция: как правильно завязать пояс 🥋",
            subtitle = "Пошаговый фото-гайд из 4 шагов с корейскими терминами",
            icon = Icons.Default.SportsMartialArts,
            color = Color(0xFF2563EB),
            onClick = onOpenBeltGuide
        )

        ParentQuickActionCard(
            title = "Корейский словарь и викторина 🇰🇷",
            subtitle = "Команды в додянге, счёт 1-10, этикет и интерактивный тест знаний",
            icon = Icons.Default.Translate,
            color = Color(0xFF10B981),
            onClick = onOpenKoreanGlossary
        )

        ParentQuickActionCard(
            title = "Справочник Пхумсэ (Формальные комплексы) 📖",
            subtitle = "Схемы Тэгук 1-8 Чан, диаграммы шагов и критерии выполнения",
            icon = Icons.Default.LibraryBooks,
            color = Color(0xFF8B5CF6),
            onClick = onOpenPoomsaeGuide
        )

        ParentQuickActionCard(
            title = "Тренажер реакции и скорости ударов ⚡",
            subtitle = "Интерактивный тест реакции бойца в миллисекундах для дома",
            icon = Icons.Default.FlashOn,
            color = Color(0xFFEF4444),
            onClick = onOpenReflexTest
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Pre-training checklist before heading to Dojang
        PreTrainingChecklistCard()
    }
}

@Composable
fun ParentClubHub(
    student: StudentEntity,
    schedule: List<ScheduleSlotEntity>,
    gallery: List<AppViewModel.GalleryAlbum>,
    clubAddress: String = YmytClubInfo.CLUB_ADDRESS_TOKMOK,
    contactPhone: String = YmytClubInfo.TRIAL_BOOKING_PHONE,
    tuitionFee: Int = YmytClubInfo.MONTHLY_FEE_SOM,
    onOpenCalendar: () -> Unit,
    onOpenDigitalPass: () -> Unit,
    onOpenAbsenceNote: () -> Unit,
    onOpenCoachContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick service actions grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenDigitalPass),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🪪", fontSize = 22.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("ID Паспорт", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFF59E0B))
                    Text("Электронный бейдж", fontSize = 10.sp, color = Color(0xFF94A3B8))
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenAbsenceNote),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFEFF6FF),
                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📝", fontSize = 22.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Предупредить", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1D4ED8))
                    Text("Записка тренеру", fontSize = 10.sp, color = Color(0xFF60A5FA))
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenCoachContact),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFDCFCE7),
                border = BorderStroke(1.dp, Color(0xFF86EFAC))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("💬", fontSize = 22.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Тренер", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF15803D))
                    Text("Связаться", fontSize = 10.sp, color = Color(0xFF16A34A))
                }
            }
        }

        ParentQuickActionCard(
            title = "Календарь турниров и сборов 📅",
            subtitle = "Даты соревнований, аттестаций и клубных мероприятий",
            icon = Icons.Default.CalendarMonth,
            color = Color(0xFF8B5CF6),
            onClick = onOpenCalendar
        )

        // Training schedule, dojo address & price list
        TrainingScheduleComponent(
            scheduleList = schedule,
            clubAddress = clubAddress,
            contactPhone = contactPhone,
            tuitionFee = tuitionFee
        )

        // Photo gallery
        Text("Фотогалерея YMYT CLUB 📸", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))

        if (gallery.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                    Text("Фотографии с турниров скоро появятся здесь", fontSize = 12.sp, color = Color.Gray)
                }
            }
        } else {
            gallery.forEach { album ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(50.dp),
                        color = Color(0xFF2563EB).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🥋", fontSize = 24.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(album.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(album.date, fontSize = 11.sp, color = Color.Gray)
                            Text("•", fontSize = 11.sp, color = Color.LightGray)
                            Text("${album.photoCount} фото", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B82F6))
                        }
                    }
                }
            }
        }

        // Taekwondo WT Information
        Text("Информация о Taekwondo WT 🥋", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
        TaekwondoWTInfoView()
    }
}

/**
 * Floating / docked quick action button for Parent portal
 */
@Composable
fun ParentQuickFabDock(
    onOpenAi: () -> Unit,
    onOpenPass: () -> Unit,
    onOpenCoach: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Coach contact
                FloatingActionButton(
                    onClick = {
                        isExpanded = false
                        onOpenCoach()
                    },
                    containerColor = Color(0xFF16A34A),
                    contentColor = Color.White,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Тренер", modifier = Modifier.size(20.dp))
                }

                // Digital pass
                FloatingActionButton(
                    onClick = {
                        isExpanded = false
                        onOpenPass()
                    },
                    containerColor = Color(0xFF0F172A),
                    contentColor = Color(0xFFF59E0B),
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Badge, contentDescription = "ID Паспорт", modifier = Modifier.size(20.dp))
                }

                // AI Assistant
                FloatingActionButton(
                    onClick = {
                        isExpanded = false
                        onOpenAi()
                    },
                    containerColor = Color(0xFF2563EB),
                    contentColor = Color(0xFFFFD700),
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.SmartToy, contentDescription = "ИИ Сабомним", modifier = Modifier.size(20.dp))
                }
            }
        }

        FloatingActionButton(
            onClick = { isExpanded = !isExpanded },
            containerColor = Color(0xFF0F172A),
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier.size(54.dp)
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.Close else Icons.Default.Bolt,
                contentDescription = "Быстрые функции",
                tint = Color(0xFFFFD700),
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

