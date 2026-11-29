package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import kotlin.math.roundToInt
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.StudentEntity
import com.example.ui.theme.*

// =========================================================================
// 1. REALISTIC TAEKWONDO BELT GRAPHIC BADGE
// =========================================================================
@Composable
fun RealisticBeltBadge(
    beltName: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val (baseColor, stripeColor, isMasterDan) = remember(beltName) {
        val lower = beltName.lowercase()
        when {
            lower.contains("бело-желт") || lower.contains("бело-жёлт") -> Triple(Color(0xFFF8FAFC), Color(0xFFEAB308), false)
            lower.contains("бел") -> Triple(Color(0xFFF8FAFC), null, false)
            lower.contains("желто-зелен") || lower.contains("жёлто-зелен") -> Triple(Color(0xFFEAB308), Color(0xFF16A34A), false)
            lower.contains("желт") || lower.contains("жёлт") -> Triple(Color(0xFFEAB308), null, false)
            lower.contains("оранж") -> Triple(Color(0xFFF97316), null, false)
            lower.contains("зелено-син") -> Triple(Color(0xFF16A34A), Color(0xFF2563EB), false)
            lower.contains("зелен") -> Triple(Color(0xFF16A34A), null, false)
            lower.contains("сине-красн") -> Triple(Color(0xFF2563EB), Color(0xFFDC2626), false)
            lower.contains("син") -> Triple(Color(0xFF2563EB), null, false)
            lower.contains("красно-черн") || lower.contains("пум") -> Triple(Color(0xFFDC2626), Color(0xFF0F172A), false)
            lower.contains("красн") -> Triple(Color(0xFFDC2626), null, false)
            lower.contains("дан") || lower.contains("черн") || lower.contains("чёрн") -> Triple(Color(0xFF090D16), Color(0xFFFFD700), true)
            else -> Triple(Color(0xFFF8FAFC), null, false)
        }
    }

    val height = if (compact) 24.dp else 30.dp
    val width = if (compact) 100.dp else 135.dp

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(2.dp, RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        baseColor.copy(alpha = 0.95f),
                        baseColor,
                        baseColor.copy(alpha = 0.85f)
                    )
                )
            )
            .border(
                width = 0.8.dp,
                color = if (baseColor == Color(0xFFF8FAFC)) Color(0xFFCBD5E1) else Color.Black.copy(alpha = 0.25f),
                shape = RoundedCornerShape(4.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        // Authentic Taekwondo Belt Texture lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 1f
            // Stitched seam lines
            drawLine(
                color = Color.Black.copy(alpha = 0.12f),
                start = Offset(0f, size.height * 0.25f),
                end = Offset(size.width, size.height * 0.25f),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = Color.Black.copy(alpha = 0.12f),
                start = Offset(0f, size.height * 0.75f),
                end = Offset(size.width, size.height * 0.75f),
                strokeWidth = strokeWidth
            )

            // Middle transition stripe (for intermediate gup belts)
            if (stripeColor != null && !isMasterDan) {
                drawRect(
                    color = stripeColor,
                    topLeft = Offset(0f, size.height * 0.35f),
                    size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.30f)
                )
            }

            // Dan Gold Bar or End Tab
            if (isMasterDan) {
                drawRect(
                    color = Color(0xFFFFD700),
                    topLeft = Offset(size.width - 16f, 0f),
                    size = androidx.compose.ui.geometry.Size(6f, size.height)
                )
            }
        }

        // Belt Label Text
        val textColor = when {
            baseColor == Color(0xFFF8FAFC) -> Color(0xFF0F172A)
            baseColor == Color(0xFFEAB308) -> Color(0xFF713F12)
            else -> Color.White
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Text(
                text = beltName,
                fontSize = if (compact) 10.sp else 11.5.sp,
                fontWeight = FontWeight.Black,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isMasterDan) {
                Spacer(modifier = Modifier.width(3.dp))
                Text("★", fontSize = 10.sp, color = Color(0xFFFFD700))
            }
        }
    }
}

// =========================================================================
// 2. ATHLETE PASSPORT CARD (VIBRANT & DETAILED)
// =========================================================================
@Composable
fun AthletePassportCard(
    student: StudentEntity,
    attendanceRate: Int = 92,
    onCardClick: () -> Unit,
    onOpenRoadmap: () -> Unit,
    onEdit: () -> Unit,
    onTogglePayment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    val beltGlowColor = remember(student.belt) {
        val lower = student.belt.lowercase()
        when {
            lower.contains("желт") || lower.contains("жёлт") -> Color(0xFFF59E0B)
            lower.contains("зелен") -> Color(0xFF10B981)
            lower.contains("син") -> Color(0xFF3B82F6)
            lower.contains("красн") -> Color(0xFFEF4444)
            lower.contains("дан") || lower.contains("черн") || lower.contains("чёрн") -> Color(0xFF6366F1)
            else -> Color(0xFF94A3B8)
        }
    }

    val studentCategory = remember(student.age) {
        when {
            student.age in 1..7 -> "Младшая группа (4-7 лет)"
            student.age in 8..12 -> "Средняя группа (8-12 лет)"
            student.age >= 13 -> "Старшая / Сборная (13+)"
            else -> "Спортсмен WT"
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCardClick()
            },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Avatar, Name, Age, Belt & Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar with glowing ring
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    beltGlowColor.copy(alpha = 0.8f),
                                    PrimaryBlue,
                                    beltGlowColor.copy(alpha = 0.8f)
                                )
                            )
                        )
                        .padding(2.5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (student.name.isNotBlank()) student.name.take(1).uppercase() else "🥋",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = PrimaryBlue
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${student.age} лет • $studentCategory",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }

                RealisticBeltBadge(beltName = student.belt, compact = true)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Info Grid: Attendance Meter + Payment Status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Attendance Indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (attendanceRate >= 85) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$attendanceRate%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = if (attendanceRate >= 85) Color(0xFF166534) else Color(0xFF92400E)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Посещаемость", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(
                            text = if (attendanceRate >= 85) "Отличник 🔥" else "В строю ⚡",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (attendanceRate >= 85) Color(0xFF16A34A) else Color(0xFFD97706)
                        )
                    }
                }

                // Payment Status Chip
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePayment()
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (student.isSubscriptionPaid) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                    border = BorderStroke(
                        0.8.dp,
                        if (student.isSubscriptionPaid) Color(0xFF86EFAC) else Color(0xFFFCA5A5)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (student.isSubscriptionPaid) "Оплачено ✅" else "Долг ⚠️",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (student.isSubscriptionPaid) Color(0xFF166534) else Color(0xFF991B1B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons: Belt Roadmap & Edit Profile
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenRoadmap,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Путь к поясу 🗺️", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                FilledTonalButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(0.75f)
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Профиль", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

// =========================================================================
// 3. SMART FILTER ROW FOR STUDENTS VIEW
// =========================================================================
@Composable
fun StudentSmartFiltersRow(
    selectedGroup: String,
    onGroupSelected: (String) -> Unit,
    selectedPayment: String,
    onPaymentSelected: (String) -> Unit,
    selectedBelt: String,
    onBeltSelected: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Search Input Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск ученика по имени или телефону...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryBlue) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Очистить", tint = Color.Gray)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Filter Chips Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Group filters
            val groups = listOf("Все группы", "Младшая (4-7)", "Средняя (8-12)", "Старшая/Сборная")
            items(groups) { group ->
                val isSelected = selectedGroup == group
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onGroupSelected(group)
                    },
                    label = { Text(group, fontSize = 11.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            // Payment filters
            val paymentFilters = listOf("Все статусы", "Оплачено ✅", "Долг ⚠️")
            items(paymentFilters) { pay ->
                val isSelected = selectedPayment == pay
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPaymentSelected(pay)
                    },
                    label = { Text(pay, fontSize = 11.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (pay.contains("Долг")) Color(0xFFDC2626) else Color(0xFF16A34A),
                        selectedLabelColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}

// =========================================================================
// 4. INTERACTIVE BELT PROGRESSION ROADMAP DIALOG
// =========================================================================
data class BeltStepInfo(
    val gup: String,
    val beltName: String,
    val color: Color,
    val stripeColor: Color? = null,
    val poomsae: String,
    val kicks: String,
    val physical: String,
    val theory: String,
    val description: String
)

@Composable
fun BeltProgressionRoadmapDialog(
    student: StudentEntity,
    onDismiss: () -> Unit
) {
    val steps = remember {
        listOf(
            BeltStepInfo("10 Гып", "Белый", Color(0xFFFFFFFF), null, "Саджу Джируги / База", "Ап-чаги (прямой), Миро-чаги", "15 отжиманий, 20 приседаний", "Этикет, поклон, значение тхэквондо", "Чистый лист. Начало пути воина."),
            BeltStepInfo("9 Гып", "Бело-желтый", Color(0xFFFFFFFF), Color(0xFFEAB308), "Саджу Маки / Блоки", "Долио-чаги (боковой удар)", "20 отжиманий, планка 45 сек", "Счет по-корейски (Хана, Туль, Сет)", "Освоение базовой геометрии удара."),
            BeltStepInfo("8 Гып", "Желтый", Color(0xFFEAB308), null, "Тэгук 1 Джан (Иль Джан)", "Нерио-чаги (сверху-вниз)", "25 отжиманий, 30 скручиваний", "Принципы Тхэквондо WT", "Земля. Первые крепкие корни знаний."),
            BeltStepInfo("7 Гып", "Желто-зеленый", Color(0xFFEAB308), Color(0xFF16A34A), "Тэгук 2 Джан (И Джан)", "Йоп-чаги (боковой проникающий)", "30 отжиманий, полушпагат", "Стойки Ап-соги, Ап-куби, Джучум-соги", "Появление первых ростков техники."),
            BeltStepInfo("6 Гып", "Зеленый", Color(0xFF16A34A), null, "Тэгук 3 Джан (Сам Джан)", "Ти-чаги (удар назад с разворота)", "35 отжиманий, шпагат", "Удары пальгаги и правила Керуги", "Дерево растет и крепнет."),
            BeltStepInfo("5 Гып", "Зелено-синий", Color(0xFF16A34A), Color(0xFF2563EB), "Тэгук 4 Джан (Са Джан)", "Твит-хурио-чаги (вертушка)", "40 отжиманий, взрывной темп", "Баллы и правила спарринга WT", "Переход к сложным прыжковым ударам."),
            BeltStepInfo("4 Гып", "Синий", Color(0xFF2563EB), null, "Тэгук 5 Джан (О Джан)", "Комбинации передней ноги (Апаль)", "45 отжиманий, 50 выпрыгиваний", "Тактика ведения боя и дистанция", "Небо. Высота тактического мастерства."),
            BeltStepInfo("3 Гып", "Сине-красный", Color(0xFF2563EB), Color(0xFFDC2626), "Тэгук 6 Джан (Юк Джан)", "Сложные связки атак и контратак", "50 отжиманий, спарринг 3 раунда", "Судейские термины (Чариот, Кёнэ, Сиджак)", "Высочайший самоконтроль."),
            BeltStepInfo("2 Гып", "Красный", Color(0xFFDC2626), null, "Тэгук 7 Джан (Чиль Джан)", "Удары в прыжках 360° (Твио)", "55 отжиманий, железный пресс", "Философия победы и уважения", "Опасность и колоссальная сила."),
            BeltStepInfo("1 Гып", "Красно-черный", Color(0xFFDC2626), Color(0xFF0F172A), "Тэгук 8 Джан (Паль Джан)", "Полный арсенал олимпийского WT", "60 отжиманий, 5 спаррингов подряд", "История мирового тхэквондо", "Кандидат в мастера. Шаг до Черного пояса."),
            BeltStepInfo("1 Дан", "Черный", Color(0xFF090D16), Color(0xFFFFD700), "Пумсэ Корё (Koryo)", "Мастерский уровень всех техник", "Тест на выносливость 100%", "Кодекс черного пояса и верность клубу", "Мастерство. Истинное начало бесконечного пути.")
        )
    }

    val currentStepIndex = remember(student.belt) {
        val lower = student.belt.lowercase()
        when {
            lower.contains("бело-желт") || lower.contains("бело-жёлт") -> 1
            lower.contains("бел") -> 0
            lower.contains("желто-зелен") || lower.contains("жёлто-зелен") -> 3
            lower.contains("желт") || lower.contains("жёлт") -> 2
            lower.contains("оранж") -> 2
            lower.contains("зелено-син") -> 5
            lower.contains("зелен") -> 4
            lower.contains("сине-красн") -> 7
            lower.contains("син") -> 6
            lower.contains("красно-черн") || lower.contains("пум") -> 9
            lower.contains("красн") -> 8
            lower.contains("дан") || lower.contains("черн") || lower.contains("чёрн") -> 10
            else -> 0
        }
    }

    var expandedStepIndex by remember { mutableStateOf<Int?>(currentStepIndex) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF0F172A)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🥋", fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Путь к Чёрному поясу",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "${student.name} • ${student.belt}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress summary banner
                val progressPercent = ((currentStepIndex.toFloat() / (steps.size - 1)) * 100).toInt()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Прогресс мастерства:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("$progressPercent% (Шаг ${currentStepIndex + 1} из ${steps.size})", fontSize = 12.sp, fontWeight = FontWeight.Black, color = PrimaryBlue)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { currentStepIndex.toFloat() / (steps.size - 1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryBlue,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Roadmap Steps Timeline
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(steps) { index, step ->
                        val isPassed = index < currentStepIndex
                        val isCurrent = index == currentStepIndex
                        val isExpanded = expandedStepIndex == index

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedStepIndex = if (isExpanded) null else index
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isCurrent -> PrimaryBlue.copy(alpha = 0.08f)
                                    isPassed -> Color(0xFFF0FDF4)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isCurrent) 2.dp else 1.dp,
                                color = when {
                                    isCurrent -> PrimaryBlue
                                    isPassed -> Color(0xFF86EFAC)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                }
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Status Badge Icon
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isPassed -> Color(0xFF16A34A)
                                                    isCurrent -> PrimaryBlue
                                                    else -> Color(0xFF94A3B8)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isPassed) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        } else if (isCurrent) {
                                            Text("★", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        } else {
                                            Text("${index + 1}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${step.gup} • ${step.beltName} пояс",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (isCurrent) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isCurrent) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = PrimaryBlue,
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = "Текущий",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = step.description,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                        )
                                    }

                                    RealisticBeltBadge(beltName = step.beltName, compact = true)
                                }

                                // Expanded Exam Requirements
                                AnimatedVisibility(visible = isExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp)
                                            .background(
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                RoundedCornerShape(10.dp)
                                            )
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("📋 Программа аттестации на этот пояс:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryBlue)

                                        RoadmapRequirementRow("🥋 Пумсэ / База", step.poomsae)
                                        RoadmapRequirementRow("🦵 Техника ударов", step.kicks)
                                        RoadmapRequirementRow("💪 Физподготовка (ОФП)", step.physical)
                                        RoadmapRequirementRow("📖 Теория и этикет", step.theory)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Понятно, тренироваться дальше! 🥋", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RoadmapRequirementRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$label:",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            modifier = Modifier.width(130.dp)
        )
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

// =========================================================================
// 5. OFFICIAL WT ATHLETE PASSPORT MODAL (FULL DOSSIER & WHATSAPP EXPORT)
// =========================================================================
@Composable
fun StudentDetailedPassportDialog(
    student: StudentEntity,
    attendanceRate: Int = 94,
    onDismiss: () -> Unit,
    onOpenRoadmap: () -> Unit,
    onEdit: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptic = LocalHapticFeedback.current

    val category = remember(student.age) {
        when {
            student.age in 1..7 -> "Младшая группа (4-7 лет) • Kids WT"
            student.age in 8..11 -> "Младшие кадеты (8-11 лет) • Cadets B"
            student.age in 12..14 -> "Кадеты WT (12-14 лет) • Cadets A"
            student.age in 15..17 -> "Юниоры WT (15-17 лет) • Juniors"
            student.age >= 18 -> "Взрослые / Сборная • Seniors"
            else -> "Спортсмен WT"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = BorderStroke(2.dp, Color(0xFFFFD700).copy(alpha = 0.85f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header: Kukkiwon WT Federation Emblem & Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1E293B),
                            border = BorderStroke(1.5.dp, Color(0xFFFFD700)),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🥋", fontSize = 22.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ПАСПОРТ СПОРТСМЕНА WT",
                                color = Color(0xFFFFD700),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "YMYT TAEKWONDO CLUB • TOKMOK",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Main Athlete Identity Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Large Avatar
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF2563EB),
                                    border = BorderStroke(2.dp, Color(0xFFFFD700)),
                                    modifier = Modifier.size(62.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (student.name.isNotBlank()) student.name.take(1).uppercase() else "🥋",
                                            fontSize = 26.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${student.age} лет • $category",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    RealisticBeltBadge(beltName = student.belt, compact = true)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Key Stats Row (Height, Weight, Category, Attendance)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("РОСТ", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (student.heightCm > 0) "${student.heightCm.roundToInt()} см" else "—",
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("ВЕС", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (student.weightKg > 0) "${student.weightKg} кг" else "—",
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("ВЕСОВАЯ КАТ.", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (student.weightCategory.isNotBlank()) student.weightCategory else "До 35 кг",
                                        color = Color(0xFF60A5FA),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("ПОСЕЩАЕМОСТЬ", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "$attendanceRate%",
                                        color = if (attendanceRate >= 85) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    // Contact & Guardian Information
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "👨‍👩‍👧 Контактные данные & Родители",
                                color = Color(0xFFFFD700),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            PassportInfoRow("Родитель / Опекун", if (student.parentName.isNotBlank()) student.parentName else "Не указано")
                            PassportInfoRow("Телефон родителя", if (student.parentPhone.isNotBlank()) student.parentPhone else "Не указан")
                            if (student.secondaryPhone.isNotBlank()) {
                                PassportInfoRow("Доп. телефон", student.secondaryPhone)
                            }
                            PassportInfoRow(
                                "Статус абонемента",
                                if (student.isSubscriptionPaid) "Оплачено ✅" else "Требуется оплата ⚠️"
                            )
                        }
                    }

                    // Medical notes & club achievements
                    if (student.injuries.isNotBlank() || student.achievements.isNotBlank() || student.notes.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "📋 Медстатус & Достижения",
                                    color = Color(0xFFFFD700),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (student.injuries.isNotBlank()) {
                                    PassportInfoRow("Травмы / Ограничения", student.injuries, isAlert = true)
                                }
                                if (student.achievements.isNotBlank()) {
                                    PassportInfoRow("Награды и медали", student.achievements)
                                }
                                if (student.notes.isNotBlank()) {
                                    PassportInfoRow("Заметки тренера", student.notes)
                                }
                            }
                        }
                    }

                    // Quick Actions (Roadmap / Edit Profile)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenRoadmap()
                            },
                            modifier = Modifier.weight(1f).height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Путь к поясу 🗺️", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onEdit()
                            },
                            modifier = Modifier.weight(0.9f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFD700))
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Редактировать", color = Color(0xFFFFD700), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Primary Action: WhatsApp Share Dossier
                Button(
                    onClick = {
                        val dossierText = """
🥋 *ПАСПОРТ СПОРТСМЕНА — YMYT TAEKWONDO CLUB* 🥋
📍 Город Токмок • World Taekwondo

👤 *Имя:* ${student.name}
🎂 *Возраст:* ${student.age} лет
🥋 *Текущий пояс:* ${student.belt}
📊 *Посещаемость тренировок:* $attendanceRate%
⚖️ *Весовая категория:* ${if (student.weightCategory.isNotBlank()) student.weightCategory else "—"}
📏 *Антропометрия:* ${if (student.heightCm > 0) "${student.heightCm.roundToInt()} см" else "—"} / ${if (student.weightKg > 0) "${student.weightKg} кг" else "—"}

👨‍👩‍👧 *Родитель:* ${student.parentName}
📞 *Телефон:* ${student.parentPhone}
💰 *Статус абонемента:* ${if (student.isSubscriptionPaid) "Оплачено ✅" else "Ожидается оплата ⚠️"}
${if (student.achievements.isNotBlank()) "🏆 *Достижения:* ${student.achievements}\n" else ""}${if (student.notes.isNotBlank()) "📝 *Заметка тренера:* ${student.notes}\n" else ""}
🙏 _YMYT WT Club Tokmok — Воспитываем чемпионов с сильным духом!_
                        """.trimIndent()

                        try {
                            val url = "https://api.whatsapp.com/send?text=" + Uri.encode(dossierText)
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: Exception) {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, dossierText)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Поделиться паспортом"))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Отправить досье в WhatsApp 💬", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun PassportInfoRow(label: String, value: String, isAlert: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$label:",
            fontSize = 11.5.sp,
            color = Color(0xFF94A3B8),
            modifier = Modifier.width(135.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isAlert) Color(0xFFEF4444) else Color.White,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
