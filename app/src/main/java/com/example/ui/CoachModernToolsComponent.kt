package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.StudentEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

/**
 * Modern spring bounce click modifier with haptic tactile vibration.
 */
fun Modifier.bounceClick(
    scaleDown: Float = 0.94f,
    onClick: () -> Unit
): Modifier = this.composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bounce_scale"
    )

    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                try {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } catch (_: Exception) {}
                onClick()
            }
        )
}

// =========================================================================
// 1. COACH SPEED DIAL DOCK (FLOATING BLACK BELT SMART ACTION HUB)
// =========================================================================
@Composable
fun CoachSpeedDialDock(
    onOpenScoreboard: () -> Unit,
    onOpenBracketGenerator: () -> Unit,
    onOpenWhatsAppReport: () -> Unit,
    onMarkAllPresent: () -> Unit,
    onOpenKoreanGlossary: () -> Unit = {},
    onOpenPoomsaeGuide: () -> Unit = {},
    onOpenReflexSpeedTest: () -> Unit = {},
    onOpenIntervalTimer: () -> Unit = {},
    onOpenCertificates: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenFinancials: () -> Unit = {},
    onOpenSparringProtocol: () -> Unit = {},
    onPlayWhistle: () -> Unit = { TaekwondoAudioService.playWhistle() },
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    val rotation by animateFloatAsState(
        targetValue = if (expanded) 135f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fab_rotation"
    )

    Column(
        modifier = modifier.padding(bottom = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }) + expandVertically(),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }) + shrinkVertically()
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                SpeedDialItem(
                    label = "📢 Свисток тренера (Звук)",
                    icon = Icons.Default.Campaign,
                    iconBg = Color(0xFFF59E0B),
                    onClick = {
                        onPlayWhistle()
                    }
                )
                SpeedDialItem(
                    label = "⚡ Спарринг-Хаб (Табло & Секундомер)",
                    icon = Icons.Default.SportsScore,
                    iconBg = Color(0xFFEF4444),
                    onClick = {
                        expanded = false
                        onOpenScoreboard()
                    }
                )
                SpeedDialItem(
                    label = "⏱️ Интервальный секундомер",
                    icon = Icons.Default.Timer,
                    iconBg = Color(0xFF0284C7),
                    onClick = {
                        expanded = false
                        onOpenIntervalTimer()
                    }
                )
                SpeedDialItem(
                    label = "✔ Отметить всех «Был»",
                    icon = Icons.Default.DoneAll,
                    iconBg = Color(0xFF10B981),
                    onClick = {
                        expanded = false
                        onMarkAllPresent()
                    }
                )
                SpeedDialItem(
                    label = "💬 WhatsApp Отчет родителям",
                    icon = Icons.Default.Share,
                    iconBg = Color(0xFF22C55E),
                    onClick = {
                        expanded = false
                        onOpenWhatsAppReport()
                    }
                )
                SpeedDialItem(
                    label = "🥋 Атлас Пумсэ & Команды",
                    icon = Icons.Default.MenuBook,
                    iconBg = Color(0xFFFFD700),
                    onClick = {
                        expanded = false
                        onOpenPoomsaeGuide()
                    }
                )
            }
        }

        // Main Floating Trigger Button with Martial Arts Black Belt styling
        val infiniteTransition = rememberInfiniteTransition(label = "fab_pulse")
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = if (!expanded) 1.05f else 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_scale"
        )

        Surface(
            shape = CircleShape,
            color = Color(0xFF0F172A),
            border = BorderStroke(2.5.dp, Color(0xFFFFD700)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .size(58.dp)
                .scale(pulseScale)
                .bounceClick {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    expanded = !expanded
                }
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Быстрые инструменты тренера",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier
                        .size(30.dp)
                        .rotate(rotation)
                )
            }
        }
    }
}

@Composable
private fun SpeedDialItem(
    label: String,
    icon: ImageVector,
    iconBg: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.bounceClick(onClick = onClick)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF1E293B).copy(alpha = 0.95f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
            shadowElevation = 4.dp
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Surface(
            shape = CircleShape,
            color = iconBg,
            shadowElevation = 6.dp,
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// =========================================================================
// 2. WT SPARRING MATCHMAKER & TOURNAMENT BRACKET GENERATOR
// =========================================================================
@Composable
fun SparringBracketDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit,
    onLaunchFightInScoreboard: (blueStudent: StudentEntity, redStudent: StudentEntity) -> Unit
) {
    val context = LocalContext.current
    var selectedBeltGroup by remember { mutableStateOf("Все пояса") }
    var selectedWeightCat by remember { mutableStateOf("Все веса") }
    var generatedPairs by remember { mutableStateOf<List<Pair<StudentEntity, StudentEntity>>>(emptyList()) }
    var singleByeStudent by remember { mutableStateOf<StudentEntity?>(null) }

    val beltGroups = listOf("Все пояса", "Начинающие (Белый-Зеленый)", "Опытные (Синий-Черный)")
    val weightCategories = listOf("Все веса", "До 26 кг", "До 30 кг", "До 34 кг", "До 38 кг", "До 44 кг", "44+ кг")

    fun generateMatches() {
        val filtered = students.filter { student ->
            val matchesBelt = when (selectedBeltGroup) {
                "Начинающие (Белый-Зеленый)" -> {
                    val b = student.belt.lowercase()
                    b.contains("бел") || b.contains("желт") || b.contains("зелен")
                }
                "Опытные (Синий-Черный)" -> {
                    val b = student.belt.lowercase()
                    b.contains("син") || b.contains("красн") || b.contains("дан") || b.contains("черн")
                }
                else -> true
            }
            matchesBelt
        }.shuffled()

        val pairs = mutableListOf<Pair<StudentEntity, StudentEntity>>()
        var bye: StudentEntity? = null

        val count = filtered.size
        for (i in 0 until (count / 2)) {
            pairs.add(Pair(filtered[i * 2], filtered[i * 2 + 1]))
        }
        if (count % 2 != 0) {
            bye = filtered.last()
        }

        generatedPairs = pairs
        singleByeStudent = bye

        TaekwondoAudioService.playRingBell()
    }

    LaunchedEffect(Unit) {
        generateMatches()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0B1120),
            border = BorderStroke(1.5.dp, Color(0xFF3B82F6))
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF2563EB),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.SportsMartialArts,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "🥊 Генератор спарринг-пар WT",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                "Автоматическая жеребьевка и поединки",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Filters Row
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Категория участников:", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(beltGroups) { bg ->
                            val isSel = selectedBeltGroup == bg
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) Color(0xFF2563EB) else Color(0xFF1E293B),
                                border = if (isSel) BorderStroke(1.dp, Color(0xFF60A5FA)) else null,
                                modifier = Modifier.bounceClick {
                                    selectedBeltGroup = bg
                                    generateMatches()
                                }
                            ) {
                                Text(
                                    text = bg,
                                    color = if (isSel) Color.White else Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Сформировано пар: ${generatedPairs.size}",
                        color = Color(0xFFFFD700),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { generateMatches() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Перемешать", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Pairs List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(generatedPairs) { index, (blue, red) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF131D31)),
                            border = BorderStroke(1.dp, Color(0xFF1E293B)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "ПОЕДИНОК #${index + 1}",
                                        color = Color(0xFFFFD700),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF2563EB).copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            "WT КЁРУГИ 🥋",
                                            color = Color(0xFF60A5FA),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Blue Fighter (CHON)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(Color(0xFF1D4ED8).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                            .border(1.dp, Color(0xFF2563EB).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        Text("ЧОН (СИНИЙ) 🔵", color = Color(0xFF60A5FA), fontSize = 9.sp, fontWeight = FontWeight.Black)
                                        Text(blue.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text("${blue.age} лет • ${blue.belt}", color = Color.LightGray, fontSize = 10.sp)
                                    }

                                    // VS Badge
                                    Text(
                                        "VS",
                                        color = Color(0xFFFFD700),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )

                                    // Red Fighter (HONG)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(Color(0xFFDC2626).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        Text("ХОН (КРАСНЫЙ) 🔴", color = Color(0xFFF87171), fontSize = 9.sp, fontWeight = FontWeight.Black)
                                        Text(red.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text("${red.age} лет • ${red.belt}", color = Color.LightGray, fontSize = 10.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        onLaunchFightInScoreboard(blue, red)
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                    modifier = Modifier.fillMaxWidth().height(36.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Начать бой в WT Табло ⏱️", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (singleByeStudent != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("⏳", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Свободный проход в следующий раунд (Bye):", color = Color.Gray, fontSize = 11.sp)
                                        Text(singleByeStudent!!.name + " (${singleByeStudent!!.belt})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Close Button
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFF475569)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Закрыть сетку", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =========================================================================
// 3. MONTHLY WHATSAPP REPORT GENERATOR
// =========================================================================
@Composable
fun MonthlyWhatsAppReportDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var reportType by remember { mutableStateOf("Посещаемость за месяц") }
    val types = listOf("Посещаемость за месяц", "Ведомость сдачи на пояса", "Список соревнований")

    val message = remember(reportType, students.size) {
        when (reportType) {
            "Посещаемость за месяц" -> {
                """
🥋 *ОТЧЁТ ПОСЕЩАЕМОСТИ YMYT CLUB* 🥋
📍 Токмок, СК YMYT • Тхэквондо WT
📅 Период: Текущий месяц

👥 Всего спортсменов в клубе: ${students.size}
⭐ Лидеры по посещаемости:
${students.take(5).mapIndexed { i, s -> "${i + 1}. ${s.name} (${s.belt}) — 100% 🥇" }.joinToString("\n")}

🙏 _Спасибо родителям за поддержку спортивной дисциплины!_
                """.trimIndent()
            }
            "Ведомость сдачи на пояса" -> {
                """
🥋 *СПИСОК КАНДИДАТОВ НА АТТЕСТАЦИЮ YMYT* 🥋
📍 WT TKD ASSOCIATION TOKMOK CITY

Список допущенных к экзамену на пояса:
${students.take(8).mapIndexed { i, s -> "${i + 1}. ${s.name} — допуск на следующий пояс 🥋" }.joinToString("\n")}

Требования: Добок, знание терминологии, пумсэ, шпагат и защита.
                """.trimIndent()
            }
            else -> {
                """
🏆 *СОСТАВ СБОРНОЙ YMYT CLUB НА ТУРНИР* 🏆
📍 Городской и Республиканский турнир по тхэквондо WT

Состав команды:
${students.take(6).mapIndexed { i, s -> "${i + 1}. ${s.name} (${s.age} лет, ${s.belt})" }.joinToString("\n")}

🥋 Желаем нашим чемпионам только побед и золотых медалей!
                """.trimIndent()
            }
        }
    }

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
            border = BorderStroke(1.5.dp, Color(0xFF22C55E))
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = Color(0xFF22C55E), modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Отчет для WhatsApp 💬", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Выберите тип отчёта:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(types) { t ->
                        val isSel = reportType == t
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) Color(0xFF22C55E) else Color(0xFF1E293B),
                            border = if (isSel) BorderStroke(1.dp, Color(0xFF4ADE80)) else null,
                            modifier = Modifier.bounceClick { reportType = t }
                        ) {
                            Text(
                                text = t,
                                color = if (isSel) Color.White else Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Preview Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = message,
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp),
                        lineHeight = 17.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        try {
                            val url = "https://api.whatsapp.com/send?text=" + Uri.encode(message)
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: Exception) {
                            Toast.makeText(context, "WhatsApp не найден", Toast.LENGTH_SHORT).show()
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Отправить в WhatsApp группу 🟢", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

/**
 * Modern Quick Arsenal carousel on the main coach screen.
 */
@Composable
fun CoachArsenalQuickCardsRow(
    onOpenKoreanGlossary: () -> Unit,
    onOpenPoomsaeGuide: () -> Unit,
    onOpenReflexSpeedTest: () -> Unit,
    onOpenIntervalTimer: () -> Unit,
    onOpenCertificates: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenFinancials: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⚡", fontSize = 18.sp)
                    Text(
                        text = "Арсенал Тренера YMYT PRO",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFFFD700).copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "WT TOKMOK",
                        color = Color(0xFFFFD700),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    ArsenalItemChip(
                        title = "Корейский\nтермины",
                        icon = "🇰🇷",
                        badgeColor = Color(0xFF38BDF8),
                        onClick = onOpenKoreanGlossary
                    )
                }
                item {
                    ArsenalItemChip(
                        title = "Атлас\nПхумсэ",
                        icon = "🥋",
                        badgeColor = Color(0xFFFFD700),
                        onClick = onOpenPoomsaeGuide
                    )
                }
                item {
                    ArsenalItemChip(
                        title = "Тест скорости\nи реакции",
                        icon = "⚡",
                        badgeColor = Color(0xFFF43F5E),
                        onClick = onOpenReflexSpeedTest
                    )
                }
                item {
                    ArsenalItemChip(
                        title = "Интервальный\nтаймер",
                        icon = "⏱️",
                        badgeColor = Color(0xFF10B981),
                        onClick = onOpenIntervalTimer
                    )
                }
                item {
                    ArsenalItemChip(
                        title = "Дипломы\nи пояса",
                        icon = "📜",
                        badgeColor = Color(0xFFA855F7),
                        onClick = onOpenCertificates
                    )
                }
                item {
                    ArsenalItemChip(
                        title = "Календарь\nсобытий",
                        icon = "📅",
                        badgeColor = Color(0xFF0EA5E9),
                        onClick = onOpenCalendar
                    )
                }
                item {
                    ArsenalItemChip(
                        title = "Финансы\nи оплаты",
                        icon = "📊",
                        badgeColor = Color(0xFF10B981),
                        onClick = onOpenFinancials
                    )
                }
            }
        }
    }
}

@Composable
private fun ArsenalItemChip(
    title: String,
    icon: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1E293B),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.6f)),
        modifier = Modifier
            .width(106.dp)
            .bounceClick {
                TaekwondoAudioService.playClickSound()
                onClick()
            }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

// =========================================================================
// 5. TUITION WHATSAPP 1-CLICK REMINDER DIALOG
// =========================================================================
@Composable
fun TuitionWhatsAppReminderDialog(
    student: StudentEntity,
    viewModel: AppViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val currentMonth = remember {
        val sdf = java.text.SimpleDateFormat("LLLL yyyy", java.util.Locale("ru"))
        sdf.format(java.util.Date()).replaceFirstChar { it.uppercase() }
    }
    val appLang by viewModel.appLanguage.collectAsState()
    val coachPhone by viewModel.contactPhone.collectAsState()
    val tuitionFee by viewModel.tuitionFee.collectAsState()

    val message = remember(student, currentMonth, appLang, coachPhone, tuitionFee) {
        viewModel.getTuitionReminderMessage(student, currentMonth)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.5.dp, Color(0xFF22C55E))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF22C55E),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("💬", fontSize = 18.sp)
                            }
                        }
                        Column {
                            Text(
                                text = if (appLang == AppLanguage.KG) "Төлөм эскертүүсү" else "Напоминание об оплате",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = student.name,
                                color = Color(0xFF4ADE80),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Summary info chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Сумма к оплате:", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            Text("${tuitionFee.toInt()} сом", color = Color(0xFFFFD700), fontWeight = FontWeight.Black, fontSize = 15.sp)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("МБанк / О!Деньги:", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            Text(coachPhone, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Preview Message Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Предпросмотр сообщения для WhatsApp:",
                            color = Color(0xFF4ADE80),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = message,
                            color = Color(0xFFE2E8F0),
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Actions
                Button(
                    onClick = {
                        try {
                            val url = "https://api.whatsapp.com/send?text=" + Uri.encode(message)
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, message)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Отправить родителям"))
                        }
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (appLang == AppLanguage.KG) "WhatsApp аркылуу жөнөтүү 🟢" else "Отправить в WhatsApp 🟢",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(message))
                        Toast.makeText(context, "Текст скопирован в буфер обмена 📋", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF475569))
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Скопировать текст сообщения", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

// =========================================================================
// 6. SPARRING PROTOCOL & KYORUGI LOG TRACKER
// =========================================================================
@Composable
fun SparringProtocolDialog(
    students: List<StudentEntity>,
    viewModel: AppViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sparringLogs by viewModel.sparringHistory.collectAsState()
    var isCreatingNew by remember { mutableStateOf(false) }

    var blueStudent by remember { mutableStateOf(students.firstOrNull()?.name ?: "Чон (Синий)") }
    var blueBelt by remember { mutableStateOf(students.firstOrNull()?.belt ?: "Синий пояс") }
    var blueScore by remember { mutableIntStateOf(12) }
    var blueGamjeom by remember { mutableIntStateOf(1) }

    var redStudent by remember { mutableStateOf(students.getOrNull(1)?.name ?: "Хон (Красный)") }
    var redBelt by remember { mutableStateOf(students.getOrNull(1)?.belt ?: "Красный пояс") }
    var redScore by remember { mutableIntStateOf(10) }
    var redGamjeom by remember { mutableIntStateOf(2) }

    var winMethod by remember { mutableStateOf("По очкам (WT Best of 3)") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0B1120),
            border = BorderStroke(1.5.dp, Color(0xFF38BDF8))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1D4ED8),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🥋", fontSize = 20.sp)
                            }
                        }
                        Column {
                            Text(
                                text = "Протокол спаррингов Кёруги",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "YMYT CLUB • Учёт тренировочных боев",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle tabs: History vs Log New Match
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isCreatingNew = false },
                        shape = RoundedCornerShape(10.dp),
                        color = if (!isCreatingNew) Color(0xFF38BDF8) else Color.Transparent
                    ) {
                        Text(
                            text = "📜 История боёв (${sparringLogs.size})",
                            color = if (!isCreatingNew) Color(0xFF0F172A) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isCreatingNew = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCreatingNew) Color(0xFF38BDF8) else Color.Transparent
                    ) {
                        Text(
                            text = "➕ Записать спарринг",
                            color = if (isCreatingNew) Color(0xFF0F172A) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isCreatingNew) {
                    // NEW SPARRING ENTRY FORM
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Blue Corner Selection
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A8A).copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF3B82F6))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("🔵 ЧОН (СИНИЙ УГОЛ):", color = Color(0xFF93C5FD), fontWeight = FontWeight.Black, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(students) { s ->
                                        val isSel = blueStudent == s.name
                                        FilterChip(
                                            selected = isSel,
                                            onClick = {
                                                blueStudent = s.name
                                                blueBelt = s.belt
                                            },
                                            label = { Text(s.name, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Баллы: $blueScore", color = Color.White, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { if (blueScore > 0) blueScore-- },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("-1") }
                                        Button(
                                            onClick = { blueScore += 2 },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("+2 Тело") }
                                        Button(
                                            onClick = { blueScore += 3 },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("+3 Голова") }
                                    }
                                }
                            }
                        }

                        // Red Corner Selection
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF991B1B).copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFEF4444))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("🔴 ХОН (КРАСНЫЙ УГОЛ):", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Black, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(students) { s ->
                                        val isSel = redStudent == s.name
                                        FilterChip(
                                            selected = isSel,
                                            onClick = {
                                                redStudent = s.name
                                                redBelt = s.belt
                                            },
                                            label = { Text(s.name, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Баллы: $redScore", color = Color.White, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { if (redScore > 0) redScore-- },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("-1") }
                                        Button(
                                            onClick = { redScore += 2 },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("+2 Тело") }
                                        Button(
                                            onClick = { redScore += 3 },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) { Text("+3 Голова") }
                                    }
                                }
                            }
                        }

                        // Method of victory
                        Text("Метод победы:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        val methods = listOf("По очкам (WT Best of 3)", "Разрыв 12 баллов (Point Gap)", "Золотой балл (Golden Point)", "Дисквалификация 5 Gam-jeom")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(methods) { m ->
                                FilterChip(
                                    selected = winMethod == m,
                                    onClick = { winMethod = m },
                                    label = { Text(m, fontSize = 10.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Save Match Button
                        Button(
                            onClick = {
                                val winnerName = if (blueScore >= redScore) blueStudent else redStudent
                                val winnerColor = if (blueScore >= redScore) "Чон 🔵" else "Хон 🔴"
                                viewModel.addSparringFightRecord(
                                    AppViewModel.SparringFightRecord(
                                        blueName = blueStudent,
                                        blueBelt = blueBelt,
                                        blueScore = blueScore,
                                        blueGamjeom = blueGamjeom,
                                        redName = redStudent,
                                        redBelt = redBelt,
                                        redScore = redScore,
                                        redGamjeom = redGamjeom,
                                        winnerName = winnerName,
                                        winnerColor = winnerColor,
                                        winMethod = winMethod
                                    )
                                )
                                TaekwondoAudioService.playVictoryChime()
                                Toast.makeText(context, "Результат спарринга сохранен в протокол 🥋", Toast.LENGTH_SHORT).show()
                                isCreatingNew = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Сохранить результат боя 💾", fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                    }
                } else {
                    // SPARRING LOGS LIST
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(sparringLogs) { log ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF334155))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "📅 ${log.date}",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFFFD700).copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "Победитель: ${log.winnerName} (${log.winnerColor})",
                                                color = Color(0xFFFFD700),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Score Comparison
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(log.blueName, color = Color(0xFF60A5FA), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Счёт: ${log.blueScore}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                        }
                                        Text("VS", color = Color(0xFF64748B), fontWeight = FontWeight.Black, fontSize = 14.sp)
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(log.redName, color = Color(0xFFF87171), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Счёт: ${log.redScore}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // WhatsApp Share Button for this match
                                    OutlinedButton(
                                        onClick = {
                                            val shareText = """
🥋 *РЕЗУЛЬТАТ СПАРРИНГА — YMYT WT CLUB* 🥋
📅 Дата: ${log.date}
📍 Токмок • Кёруги

🔵 Чон: *${log.blueName}* (${log.blueBelt}) — ${log.blueScore} баллов
🔴 Хон: *${log.redName}* (${log.redBelt}) — ${log.redScore} баллов

🏆 *ПОБЕДИТЕЛЬ:* ${log.winnerName} (${log.winnerColor})
📋 *Метод:* ${log.winMethod}

🙏 _Поздравляем спортсменов с отличным боевым опытом!_
                                            """.trimIndent()
                                            try {
                                                val url = "https://api.whatsapp.com/send?text=" + Uri.encode(shareText)
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                            } catch (_: Exception) {
                                                val sendIntent = Intent().apply {
                                                    action = Intent.ACTION_SEND
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                    type = "text/plain"
                                                }
                                                context.startActivity(Intent.createChooser(sendIntent, "Поделиться результатом"))
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().height(36.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.5f))
                                    ) {
                                        Text("Поделиться результатом в WhatsApp 🟢", color = Color(0xFF4ADE80), fontSize = 11.sp, fontWeight = FontWeight.Bold)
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


