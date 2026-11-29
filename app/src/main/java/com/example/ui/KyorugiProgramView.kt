package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.KyorugiPhaseInfo
import com.example.data.KyorugiProgramRepository
import com.example.data.KyorugiWeekDetail
import com.example.data.KyorugiWeekWithTasks
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KyorugiProgramView(
    viewModel: AppViewModel,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        "Обзор 12 недель 🗺️",
        "План тренировки 📋",
        "Логистика 2 групп ⏱️",
        "Видео-метрики 📹",
        "Принципы ℹ️"
    )

    // Current selection for day plan
    var selectedWeekNumber by remember { mutableStateOf(1) }
    var selectedDayIndex by remember { mutableStateOf(0) } // 0: Пн, 1: Ср, 2: Пт
    var showStationTimerDialog by remember { mutableStateOf(false) }

    val kyorugiWeeksWithTasks by viewModel.kyorugiWeeksWithTasks.collectAsStateWithLifecycle()
    val kyorugiPhases by viewModel.kyorugiPhases.collectAsStateWithLifecycle()

    val currentWeek = remember(selectedWeekNumber) {
        KyorugiProgramRepository.weeks.find { it.weekNumber == selectedWeekNumber }
            ?: KyorugiProgramRepository.weeks.first()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // TOP HEADER
        Surface(
            color = Color(0xFF1E293B),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFDC2626),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🥋", fontSize = 22.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "3-месячный план кёруги",
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = Color.White
                            )
                            Text(
                                text = "12 недель · Пн/Ср/Пт · 2 часа · 5-8 лет & от 8 лет",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF0F172A),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = "💾 Room DB: ${if (kyorugiPhases.isNotEmpty()) kyorugiPhases.size else 3} фазы · 12 нед · ${if (kyorugiWeeksWithTasks.isNotEmpty()) kyorugiWeeksWithTasks.sumOf { it.tasks.size } else 72} задач",
                                    fontSize = 9.5.sp,
                                    color = Color(0xFF38BDF8),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (onClose != null) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable SubTabs
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 0.dp,
                    containerColor = Color(0xFF1E293B),
                    contentColor = Color.White,
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) Color(0xFF38BDF8) else Color(0xFFCBD5E1)
                                )
                            }
                        )
                    }
                }
            }
        }

        // TAB CONTENT
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> KyorugiWeeksRoadmapTab(
                    onSelectWeek = { weekNum ->
                        selectedWeekNumber = weekNum
                        selectedTab = 1 // Switch to day plan tab
                    }
                )
                1 -> KyorugiDayPlanTab(
                    week = currentWeek,
                    allWeeks = KyorugiProgramRepository.weeks,
                    selectedDayIndex = selectedDayIndex,
                    kyorugiWeeksWithTasks = kyorugiWeeksWithTasks,
                    viewModel = viewModel,
                    onToggleTask = { taskId, isCompleted ->
                        viewModel.toggleKyorugiTask(taskId, isCompleted)
                    },
                    onSelectWeek = { selectedWeekNumber = it },
                    onSelectDay = { selectedDayIndex = it },
                    onApplyToToday = {
                        applyPlanToToday(
                            context = context,
                            viewModel = viewModel,
                            week = currentWeek,
                            dayIndex = selectedDayIndex
                        )
                    },
                    onOpenStationTimer = { showStationTimerDialog = true }
                )
                2 -> KyorugiLogisticsTab(
                    onOpenStationTimer = { showStationTimerDialog = true }
                )
                3 -> KyorugiMetricsCalculatorTab()
                4 -> KyorugiPrinciplesAndDisclaimerTab()
            }
        }
    }

    if (showStationTimerDialog) {
        KyorugiStationRotationTimerDialog(
            onDismiss = { showStationTimerDialog = false }
        )
    }
}

// =========================================================================
// TAB 0: WEEKS ROADMAP (12-WEEK OVERVIEW & PHASES)
// =========================================================================
@Composable
private fun KyorugiWeeksRoadmapTab(
    onSelectWeek: (Int) -> Unit
) {
    var selectedPhaseFilter by remember { mutableStateOf<Int?>(null) }
    val filteredWeeks = remember(selectedPhaseFilter) {
        if (selectedPhaseFilter == null) KyorugiProgramRepository.weeks
        else KyorugiProgramRepository.weeks.filter { it.phaseNumber == selectedPhaseFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Periodization summary cards
        Text(
            text = "Периодизация подготовки (3 Фазы)",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color(0xFF0F172A)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KyorugiProgramRepository.phases.forEach { phase ->
                val isSelected = selectedPhaseFilter == phase.phaseNumber
                val phaseBgColor = Color(phase.colorHex)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            selectedPhaseFilter = if (isSelected) null else phase.phaseNumber
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) phaseBgColor else phaseBgColor.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (isSelected) phaseBgColor else phaseBgColor.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = phase.weeksRange,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = if (isSelected) Color.White else phaseBgColor
                        )
                        Text(
                            text = phase.title.substringAfter("— "),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (isSelected) Color.White else Color(0xFF1E293B)
                        )
                        Text(
                            text = phase.intensity,
                            fontSize = 9.sp,
                            color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // Non-linear load note
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFEF3C7),
            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📈", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Нелинейная нагрузка: внутри каждой недели среда и пятница интенсивнее понедельника, чтобы избежать накопленной усталости к концу недели.",
                    fontSize = 11.5.sp,
                    color = Color(0xFF92400E),
                    lineHeight = 16.sp
                )
            }
        }

        Text(
            text = "Программа по неделям (нажмите для подробного плана):",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF0F172A)
        )

        // Week list
        filteredWeeks.forEach { week ->
            WeekSummaryCard(
                week = week,
                onClick = { onSelectWeek(week.weekNumber) }
            )
        }
    }
}

@Composable
private fun WeekSummaryCard(
    week: KyorugiWeekDetail,
    onClick: () -> Unit
) {
    val phaseColor = when (week.phaseNumber) {
        1 -> Color(0xFF2563EB)
        2 -> Color(0xFFD97706)
        else -> Color(0xFFDC2626)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            1.dp,
            if (week.isCheckpoint) Color(0xFFEF4444) else Color(0xFFE2E8F0)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = phaseColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "НЕДЕЛЯ ${week.weekNumber}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Интенс: ${week.intensity}",
                            fontSize = 10.sp,
                            color = Color(0xFF475569),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                if (week.isCheckpoint) {
                    Surface(
                        color = Color(0xFFFEE2E2),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text("📹", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Контроль",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Group A (5-8 yrs)
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "👶 5-8 лет: ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = Color(0xFF0369A1)
                )
                Text(
                    text = week.groupATheme,
                    fontSize = 11.5.sp,
                    color = Color(0xFF334155),
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Group B (8+ yrs)
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "🥋 от 8 лет: ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = Color(0xFF4338CA)
                )
                Text(
                    text = week.groupBTheme,
                    fontSize = 11.5.sp,
                    color = Color(0xFF1E293B),
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp
                )
            }

            if (week.isCheckpoint && week.checkpointTitle != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFFFF1F2),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFE4E6)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🎯", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = week.checkpointTitle,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBE123C)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Открыть план Пн/Ср/Пт →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = phaseColor
                )
            }
        }
    }
}

// =========================================================================
// TAB 1: DAY PLAN VIEW (MON / WED / FRI DUAL GROUP LESSON PLAN)
// =========================================================================
@Composable
private fun KyorugiDayPlanTab(
    week: KyorugiWeekDetail,
    allWeeks: List<KyorugiWeekDetail>,
    selectedDayIndex: Int,
    kyorugiWeeksWithTasks: List<KyorugiWeekWithTasks>,
    viewModel: AppViewModel,
    onToggleTask: (Int, Boolean) -> Unit,
    onSelectWeek: (Int) -> Unit,
    onSelectDay: (Int) -> Unit,
    onApplyToToday: () -> Unit,
    onOpenStationTimer: () -> Unit
) {
    val context = LocalContext.current
    val dayNames = listOf("Понедельник (Пн)", "Среда (Ср)", "Пятница (Пт)")
    val currentDayPlanA = when (selectedDayIndex) {
        0 -> week.mondayPlanA
        1 -> week.wednesdayPlanA
        else -> week.fridayPlanA
    }
    val currentDayPlanB = when (selectedDayIndex) {
        0 -> week.mondayPlanB
        1 -> week.wednesdayPlanB
        else -> week.fridayPlanB
    }

    val dayCode = when (selectedDayIndex) {
        0 -> "MONDAY"
        1 -> "WEDNESDAY"
        else -> "FRIDAY"
    }
    val currentWeekData = kyorugiWeeksWithTasks.find { it.week.weekNumber == week.weekNumber }
    val taskGroupA = currentWeekData?.tasks?.find { it.targetGroup == "GROUP_A" && it.dayOfWeek == dayCode }
    val taskGroupB = currentWeekData?.tasks?.find { it.targetGroup == "GROUP_B" && it.dayOfWeek == dayCode }

    // Group Filter State: "ALL" | "GROUP_A" | "GROUP_B"
    var groupFilter by remember { mutableStateOf("ALL") }

    // Coach Notes State for Current Week
    var coachNoteText by remember(week.weekNumber) {
        mutableStateOf(currentWeekData?.week?.coachNotes ?: "")
    }

    // Determine today's day of week (Mon=2, Wed=4, Fri=6 in Calendar)
    val todayCalendar = remember { Calendar.getInstance() }
    val todayDayOfWeek = remember { todayCalendar.get(Calendar.DAY_OF_WEEK) }
    val recommendedDayIndex = remember(todayDayOfWeek) {
        when (todayDayOfWeek) {
            Calendar.MONDAY, Calendar.TUESDAY -> 0
            Calendar.WEDNESDAY, Calendar.THURSDAY -> 1
            Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY -> 2
            else -> 0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Week Selector Row with Header & Quick Prev / Next Week
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Неделя тренировочного цикла:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF475569)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = {
                        if (week.weekNumber > 1) onSelectWeek(week.weekNumber - 1)
                    },
                    enabled = week.weekNumber > 1,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.ChevronLeft,
                        contentDescription = "Предыдущая неделя",
                        tint = if (week.weekNumber > 1) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                    )
                }

                IconButton(
                    onClick = {
                        if (week.weekNumber < allWeeks.size) onSelectWeek(week.weekNumber + 1)
                    },
                    enabled = week.weekNumber < allWeeks.size,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Следующая неделя",
                        tint = if (week.weekNumber < allWeeks.size) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                    )
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = week.weekNumber - 1,
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {}
        ) {
            allWeeks.forEach { w ->
                val isSelected = w.weekNumber == week.weekNumber
                val badgeColor = when (w.phaseNumber) {
                    1 -> Color(0xFF2563EB)
                    2 -> Color(0xFFD97706)
                    else -> Color(0xFFDC2626)
                }

                Tab(
                    selected = isSelected,
                    onClick = { onSelectWeek(w.weekNumber) },
                    text = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Неделя ${w.weekNumber}",
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (isSelected) badgeColor else Color(0xFF64748B)
                            )
                            if (w.isCheckpoint) {
                                Text("📹", fontSize = 9.sp)
                            }
                        }
                    }
                )
            }
        }

        // Day of Week Selector with Quick "Сегодня" Button
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "День тренировки (Пн · Ср · Пт):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF64748B)
                )

                // Quick Today Button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedDayIndex == recommendedDayIndex) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, if (selectedDayIndex == recommendedDayIndex) Color(0xFF86EFAC) else Color(0xFFCBD5E1)),
                    modifier = Modifier.clickable {
                        onSelectDay(recommendedDayIndex)
                        Toast.makeText(context, "Выбран день по календарю: ${dayNames[recommendedDayIndex]}", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚡", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Сегодня (${dayNames[recommendedDayIndex].substringBefore(" ")})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedDayIndex == recommendedDayIndex) Color(0xFF15803D) else Color(0xFF334155)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Prev Day Arrow
                IconButton(
                    onClick = {
                        if (selectedDayIndex > 0) onSelectDay(selectedDayIndex - 1)
                    },
                    enabled = selectedDayIndex > 0,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Предыдущий день",
                        tint = if (selectedDayIndex > 0) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                    )
                }

                dayNames.forEachIndexed { idx, name ->
                    val isSelected = selectedDayIndex == idx
                    val isTodayDay = idx == recommendedDayIndex
                    Button(
                        onClick = { onSelectDay(idx) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) Color(0xFF1E293B) else Color(0xFFE2E8F0),
                            contentColor = if (isSelected) Color.White else Color(0xFF334155)
                        ),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = name.substringBefore(" "),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                            if (isTodayDay) {
                                Text(
                                    text = "сегодня",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color(0xFF4ADE80) else Color(0xFF16A34A)
                                )
                            }
                        }
                    }
                }

                // Next Day Arrow
                IconButton(
                    onClick = {
                        if (selectedDayIndex < dayNames.lastIndex) onSelectDay(selectedDayIndex + 1)
                    },
                    enabled = selectedDayIndex < dayNames.lastIndex,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = "Следующий день",
                        tint = if (selectedDayIndex < dayNames.lastIndex) Color(0xFF1E293B) else Color(0xFFCBD5E1)
                    )
                }
            }
        }

        // Action Buttons Row: [В план на сегодня] [Таймер станций]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onApplyToToday,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.DownloadDone, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("В план на сегодня 📥", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            Button(
                onClick = onOpenStationTimer,
                modifier = Modifier.weight(0.9f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Таймер станций ⏱️", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Summary of Week Header + Quick Share & Copy Buttons
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Неделя ${week.weekNumber} · ${dayNames[selectedDayIndex]}",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Фаза ${week.phaseNumber} · Интенсивность: ${week.intensity} · Время: 2 часа",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    // Share and Copy action icons
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                copyKyorugiPlanToClipboard(context, week, selectedDayIndex)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = "Копировать план",
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                shareKyorugiPlan(context, week, selectedDayIndex)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Поделиться планом",
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (week.isCheckpoint && week.checkpointDescription != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFFFEF2F2),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📹", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = week.checkpointTitle ?: "Контрольная точка",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF991B1B)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = week.checkpointDescription,
                                fontSize = 11.sp,
                                color = Color(0xFF7F1D1D),
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }

        // Quick Group View Filter: [Обе группы] [Младшие 5-8] [Старшие 8+]
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Фильтр групп:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF475569)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    Triple("ALL", "Обе группы 👥", Color(0xFF1E293B)),
                    Triple("GROUP_A", "5-8 лет 👶", Color(0xFF0284C7)),
                    Triple("GROUP_B", "8+ лет 🥋", Color(0xFF7C3AED))
                ).forEach { (code, label, activeColor) ->
                    val isFilterActive = groupFilter == code
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isFilterActive) activeColor else Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, if (isFilterActive) activeColor else Color(0xFFCBD5E1)),
                        modifier = Modifier.clickable { groupFilter = code }
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.5.sp,
                            fontWeight = if (isFilterActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isFilterActive) Color.White else Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // DUAL GROUP SCHEDULE BREAKDOWN (SIMULTANEOUS 2 HOURS)
        Text(
            text = when (groupFilter) {
                "GROUP_A" -> "Программа блока Группы А (5-8 лет):"
                "GROUP_B" -> "Программа блока Группы Б (от 8 лет):"
                else -> "Программа двух групп параллельно (2 часа):"
            },
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF0F172A)
        )

        // 1. Общая разминка (15 мин) - always shown
        CommonBlockCard(
            title = "0:00 - 0:15 | Общая разминка вместе (15 мин)",
            desc = "Суставная разминка, легкий бег, координация, динамическая растяжка. Обе группы вместе под прямым контролем главного тренера.",
            icon = "🤸"
        )

        // 2. Группа А (5-8 лет) - shown if ALL or GROUP_A
        if (groupFilter == "ALL" || groupFilter == "GROUP_A") {
            GroupExerciseCard(
                groupName = "Группа А (5-8 лет)",
                tag = "Младшие · Игровая база",
                tagBg = Color(0xFFE0F2FE),
                tagTextColor = Color(0xFF0369A1),
                timeRange = "0:15 - 1:10 (55 мин с ротацией)",
                theme = week.groupATheme,
                content = currentDayPlanA,
                borderColor = Color(0xFFBAE6FD),
                isCompleted = taskGroupA?.isCompleted ?: false,
                onToggleCompleted = { completed ->
                    taskGroupA?.let { t -> onToggleTask(t.id, completed) }
                }
            )
        }

        // 3. Группа Б (от 8 лет) - shown if ALL or GROUP_B
        if (groupFilter == "ALL" || groupFilter == "GROUP_B") {
            GroupExerciseCard(
                groupName = "Группа Б (от 8 лет)",
                tag = "Старшие · Кёруги & Свитч",
                tagBg = Color(0xFFEDE9FE),
                tagTextColor = Color(0xFF5B21B6),
                timeRange = "0:15 - 1:10 (55 мин с ротацией)",
                theme = week.groupBTheme,
                content = currentDayPlanB,
                borderColor = Color(0xFFDDD6FE),
                isCompleted = taskGroupB?.isCompleted ?: false,
                onToggleCompleted = { completed ->
                    taskGroupB?.let { t -> onToggleTask(t.id, completed) }
                }
            )
        }

        // 4. Станции и спарринг
        CommonBlockCard(
            title = "1:10 - 1:45 | Спарринговая практика & Станции (35 мин)",
            desc = "Старшие: вольный / условный спарринг раундами по 1.5-2 мин. Младшие: мини-спарринг в жилетах / подвижные пятнашки ногами со сменой пар под контролем помощника.",
            icon = "🥊"
        )

        // 5. Общая заминка + обратная связь
        CommonBlockCard(
            title = "1:45 - 2:00 | Общая заминка + Обратная связь (15 мин)",
            desc = "Статическая растяжка, шпагаты, дыхание. 5 минут общей обратной связи: похвала за характер, отметка успехов недели, поклон додянгу.",
            icon = "🧘"
        )

        // 6. Coach Notes Card for Week (Room Local DB)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📝", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Заметки Сабомнима (Неделя ${week.weekNumber})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A)
                        )
                    }

                    TextButton(
                        onClick = {
                            viewModel.updateKyorugiWeekNotes(
                                weekNumber = week.weekNumber,
                                status = currentWeekData?.week?.status ?: "IN_PROGRESS",
                                notes = coachNoteText
                            )
                            Toast.makeText(context, "Заметки недели ${week.weekNumber} сохранены в базу!", Toast.LENGTH_SHORT).show()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Сохранить", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = coachNoteText,
                    onValueChange = { coachNoteText = it },
                    placeholder = {
                        Text(
                            "Например: Амир — подтянуть реакцию на свитч; младшим понравилось упражнение с ракетками...",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    minLines = 2,
                    maxLines = 4,
                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = Color(0xFF1E293B)),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF2563EB),
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    )
                )
            }
        }
    }
}

@Composable
private fun CommonBlockCard(
    title: String,
    desc: String,
    icon: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF1F5F9),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF1E293B)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = Color(0xFF475569),
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun GroupExerciseCard(
    groupName: String,
    tag: String,
    tagBg: Color,
    tagTextColor: Color,
    timeRange: String,
    theme: String,
    content: String,
    borderColor: Color,
    isCompleted: Boolean = false,
    onToggleCompleted: ((Boolean) -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.5.dp, if (isCompleted) Color(0xFF10B981) else borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = groupName,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF0F172A)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isCompleted) Color(0xFFD1FAE5) else tagBg
                ) {
                    Text(
                        text = if (isCompleted) "Выполнено ✅" else tag,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) Color(0xFF047857) else tagTextColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Хронометраж: $timeRange",
                fontSize = 10.5.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = if (isCompleted) Color(0xFFF0FDF4) else Color(0xFFF8FAFC),
                shape = RoundedCornerShape(8.dp),
                border = if (isCompleted) BorderStroke(1.dp, Color(0xFFA7F3D0)) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "🎯 Тема: $theme",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = content,
                        fontSize = 12.sp,
                        color = Color(0xFF334155),
                        lineHeight = 17.sp
                    )

                    if (onToggleCompleted != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = Color(0xFFE2E8F0), thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleCompleted(!isCompleted) }
                        ) {
                            Checkbox(
                                checked = isCompleted,
                                onCheckedChange = onToggleCompleted,
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF10B981))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isCompleted) "Задание выполнено и зафиксировано в Room" else "Отметить выполнение Сабомнимом (Room)",
                                fontSize = 11.5.sp,
                                fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCompleted) Color(0xFF047857) else Color(0xFF475569)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 2: LOGISTICS & SIMULTANEOUS DUAL-GROUP TIMELINE
// =========================================================================
@Composable
private fun KyorugiLogisticsTab(
    onOpenStationTimer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FeatureHeaderBanner(
            title = "Логистика двух групп ⏱️",
            subtitle = "Как эффективно вести 5-8 лет и от 8 лет одновременно на одном додянге",
            icon = Icons.Default.AltRoute,
            badgeText = "2 часа · 4 станции",
            badgeColor = Color(0xFF0284C7)
        )

        Button(
            onClick = onOpenStationTimer,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Запустить таймер ротации станций (7.5 мин) ⏱️", fontWeight = FontWeight.Bold)
        }

        // Timeline visualization card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Хронометраж 2-часового занятия (120 мин):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.height(12.dp))

                val timelineItems = listOf(
                    Triple("0:00 - 0:15", "Общая разминка (15 мин)", "Обе группы вместе под прямым контролем главного тренера"),
                    Triple("0:15 - 0:40", "Блок 1 чередования (25 мин)", "Тренер ведет заднюю ногу/свитч у Старших; Помощник ведет игровую ОФП у Младших"),
                    Triple("0:40 - 1:10", "4 Станции по 7.5 мин (30 мин)", "Ротация по свистку: лапы с тренером, координационная лестница, пары, баланс"),
                    Triple("1:10 - 1:45", "Спарринговый блок (35 мин)", "Старшие: вольный спарринг по правилам WT; Младшие: мини-поединки на касание"),
                    Triple("1:45 - 2:00", "Заминка + Рефлексия (15 мин)", "Шпагаты, дыхание, 5 мин общей обратной связи и поклон")
                )

                timelineItems.forEachIndexed { index, (time, title, desc) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(30.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF2563EB),
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${index + 1}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (index < timelineItems.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(38.dp)
                                        .background(Color(0xFFCBD5E1))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0F172A))
                                Text(time, fontSize = 10.5.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.SemiBold)
                            }
                            Text(desc, fontSize = 11.sp, color = Color(0xFF475569), lineHeight = 15.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        // Logistics Rules
        Text(
            text = "Ключевые правила одновременного ведения:",
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = Color(0xFF0F172A)
        )

        KyorugiProgramRepository.logisticsGuidelines.forEach { (title, desc) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        fontSize = 11.5.sp,
                        color = Color(0xFF475569),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// =========================================================================
// TAB 3: VIDEO METRICS & FRONT/BACK LEG CALCULATOR
// =========================================================================
@Composable
private fun KyorugiMetricsCalculatorTab() {
    val context = LocalContext.current
    var frontLegKicks by remember { mutableStateOf("14") }
    var backLegKicks by remember { mutableStateOf("6") }
    var studentName by remember { mutableStateOf("") }
    var selectedCheckpointWeek by remember { mutableStateOf(1) }

    val frontCount = frontLegKicks.toIntOrNull() ?: 0
    val backCount = backLegKicks.toIntOrNull() ?: 0
    val totalCount = frontCount + backCount

    val frontPct = if (totalCount > 0) (frontCount.toFloat() / totalCount * 100).toInt() else 0
    val backPct = if (totalCount > 0) 100 - frontPct else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FeatureHeaderBanner(
            title = "Видеоконтроль & Метрики 📹",
            subtitle = "Объективный подсчет соотношения ударов передней и задней ногой на неделях 1, 4, 8, 12",
            icon = Icons.Default.Videocam,
            badgeText = "Недели 1, 4, 8, 12",
            badgeColor = Color(0xFFDC2626)
        )

        // Checkpoint selector
        Text(
            text = "Контрольная точка цикла:",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color(0xFF0F172A)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(1, 4, 8, 12).forEach { weekNum ->
                val isSelected = selectedCheckpointWeek == weekNum
                Button(
                    onClick = { selectedCheckpointWeek = weekNum },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color(0xFFDC2626) else Color(0xFFF1F5F9),
                        contentColor = if (isSelected) Color.White else Color(0xFF334155)
                    ),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text("Нед. $weekNum", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
            }
        }

        // Calculator Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Калькулятор ударов спарринга (по видео):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Имя спортсмена") },
                    placeholder = { Text("Например: Азамат Темиров") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Front Leg Kicks
                    OutlinedTextField(
                        value = frontLegKicks,
                        onValueChange = { frontLegKicks = it.filter { c -> c.isDigit() } },
                        label = { Text("Передняя нога (Апаль)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    // Back Leg Kicks
                    OutlinedTextField(
                        value = backLegKicks,
                        onValueChange = { backLegKicks = it.filter { c -> c.isDigit() } },
                        label = { Text("Задняя нога / Свитч") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Bar of Ratio
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Передняя: $frontPct% ($frontCount)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF0284C7)
                        )
                        Text(
                            text = "Задняя: $backPct% ($backCount)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFFD97706)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(if (frontPct > 0) frontPct.toFloat() else 0.01f)
                                .fillMaxHeight()
                                .background(Color(0xFF0284C7))
                        )
                        Box(
                            modifier = Modifier
                                .weight(if (backPct > 0) backPct.toFloat() else 0.01f)
                                .fillMaxHeight()
                                .background(Color(0xFFD97706))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Objective Benchmark feedback
                val analysisText = when (selectedCheckpointWeek) {
                    1 -> "Неделя 1 (База): Обычно у начинающих 70-80% передней ноги из-за страха контакта. Цель — зафиксировать исходную точку."
                    4 -> "Неделя 4 (Проверка Фазы 1): Задняя нога должна вырасти хотя бы до 25-35%. Удары со свитча становятся осознанными."
                    8 -> "Неделя 8 (Проверка Фазы 2): Баланс приближается к 50/50. Появился финт передней с силовым ударом задней ногой."
                    else -> "Неделя 12 (Финал): Вариативность атак. Высокий боевой интеллект, использование обеих ног в зависимости от дистанции."
                }

                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "💡 Анализ Сабомнима:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = analysisText,
                            fontSize = 11.sp,
                            color = Color(0xFF334155),
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val name = if (studentName.isBlank()) "Спортсмен" else studentName
                        val shareText = """
                            📹 Видеоанализ Кёруги (Неделя $selectedCheckpointWeek)
                            🥋 $name
                            • Всего ударов: $totalCount
                            • Передняя нога: $frontPct% ($frontCount)
                            • Задняя нога / Свитч: $backPct% ($backCount)
                            • Вывод: $analysisText
                            YMYT CLUB Тхэквондо WT
                        """.trimIndent()
                        Toast.makeText(context, "Отчет скопирован в буфер", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Сохранить результат замера", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =========================================================================
// TAB 4: PRINCIPLES, DISCLAIMER & WHAT BOOSTS RESULTS
// =========================================================================
@Composable
private fun KyorugiPrinciplesAndDisclaimerTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Disclaimer Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            border = BorderStroke(1.5.dp, Color(0xFFFDE68A))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚠️", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Важная оговорка для тренера и родителей",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp,
                        color = Color(0xFF92400E)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = KyorugiProgramRepository.importantDisclaimer,
                    fontSize = 11.5.sp,
                    color = Color(0xFF78350F),
                    lineHeight = 17.sp
                )
            }
        }

        Text(
            text = "Что усилит результат сверх самого плана:",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFF0F172A)
        )

        KyorugiProgramRepository.performanceBoosters.forEach { (title, desc) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        fontSize = 11.5.sp,
                        color = Color(0xFF475569),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Periodization Principles Detailed
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
            border = BorderStroke(1.dp, Color(0xFFBBF7D0))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Принцип построения микроцикла недели:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF166534)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Понедельник: Вводная нагрузка после выходных. Наработка правильного двигательного стереотипа, изолированная техника.\n\n" +
                            "• Среда: Пик технической интенсивности недели. Работа на лапах в парах, максимальная концентрация на реакции.\n\n" +
                            "• Пятница: Практическое применение и закрепление. Спарринги, станции, контрольные эстафеты и позитивная рефлексия перед отдыхом.",
                    fontSize = 11.5.sp,
                    color = Color(0xFF14532D),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

// =========================================================================
// HELPER: APPLY PROGRAM LESSON DIRECTLY INTO TODAY'S APP PLAN
// =========================================================================
private fun applyPlanToToday(
    context: android.content.Context,
    viewModel: AppViewModel,
    week: KyorugiWeekDetail,
    dayIndex: Int
) {
    val dayName = when (dayIndex) {
        0 -> "Понедельник"
        1 -> "Среда"
        else -> "Пятница"
    }
    val planA = when (dayIndex) {
        0 -> week.mondayPlanA
        1 -> week.wednesdayPlanA
        else -> week.fridayPlanA
    }
    val planB = when (dayIndex) {
        0 -> week.mondayPlanB
        1 -> week.wednesdayPlanB
        else -> week.fridayPlanB
    }

    val noteContent = buildString {
        append("🥋 3-МЕСЯЧНЫЙ ПЛАН КЁРУГИ | НЕДЕЛЯ ${week.weekNumber} ($dayName)\n")
        append("Фаза ${week.phaseNumber}: ${week.intensity} интенсивность\n\n")
        append("👶 ГРУППА А (5-8 лет):\n$planA\n\n")
        append("🥋 ГРУППА Б (от 8 лет):\n$planB\n\n")
        if (week.isCheckpoint && week.checkpointTitle != null) {
            append("📹 КОНТРОЛЬНАЯ ТОЧКА:\n${week.checkpointTitle}\n")
        }
        append("⏱️ Ротация станций каждые 7.5 мин. Помощник ведет блок младших.")
    }

    val focusPillars = when (week.phaseNumber) {
        1 -> "1. Понимание, 2. Step, 5. Пальгаги"
        2 -> "2. Step, 4. Атака-Защита-Атака, 7. Апаль"
        else -> "1. Понимание, 3. Центр, 4. Атака-Защита-Атака, 7. Апаль"
    }

    viewModel.saveTrainingPlan(
        warmup = 15,
        stretching = 15,
        technique = 25,
        poomsae = 0,
        sparring = 35,
        strength = 15,
        cooldown = 15,
        notes = noteContent,
        focusPillars = focusPillars,
        behavioralPrinciple = "Благодарность, Этикет, Терпение"
    )

    Toast.makeText(
        context,
        "План: Неделя ${week.weekNumber} ($dayName) успешно применен на 2 часа!",
        Toast.LENGTH_LONG
    ).show()
}

// =========================================================================
// HELPER: SHARE & COPY KYORUGI PLAN
// =========================================================================
private fun getFormattedDayPlanText(
    week: KyorugiWeekDetail,
    dayIndex: Int
): String {
    val dayName = when (dayIndex) {
        0 -> "Понедельник"
        1 -> "Среда"
        else -> "Пятница"
    }
    val planA = when (dayIndex) {
        0 -> week.mondayPlanA
        1 -> week.wednesdayPlanA
        else -> week.fridayPlanA
    }
    val planB = when (dayIndex) {
        0 -> week.mondayPlanB
        1 -> week.wednesdayPlanB
        else -> week.fridayPlanB
    }

    return buildString {
        append("🥋 ПЛАН ТРЕНИРОВКИ КЁРУГИ (2 ЧАСА)\n")
        append("📅 Неделя ${week.weekNumber} · $dayName (Фаза ${week.phaseNumber})\n")
        append("⚡ Интенсивность: ${week.intensity}\n\n")
        append("⏰ РАСПИСАНИЕ СЕССИИ:\n")
        append("• 0:00 - 0:15: Общая суставная разминка и координация\n")
        append("• 0:15 - 1:10: Основной блок с ротацией станций (55 мин):\n\n")
        append("👶 ГРУППА А (5-8 лет):\n")
        append("Тема: ${week.groupATheme}\n")
        append("$planA\n\n")
        append("🥋 ГРУППА Б (от 8 лет):\n")
        append("Тема: ${week.groupBTheme}\n")
        append("$planB\n\n")
        append("• 1:10 - 1:45: Спарринговая практика & 4 Станции (35 мин)\n")
        append("• 1:45 - 2:00: Общая заминка, шпагаты и рефлексия (15 мин)\n")
        if (week.isCheckpoint && week.checkpointTitle != null) {
            append("\n📹 КОНТРОЛЬНАЯ ТОЧКА:\n${week.checkpointTitle}\n${week.checkpointDescription ?: ""}\n")
        }
    }
}

private fun copyKyorugiPlanToClipboard(
    context: android.content.Context,
    week: KyorugiWeekDetail,
    dayIndex: Int
) {
    val text = getFormattedDayPlanText(week, dayIndex)
    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
    val clip = android.content.ClipData.newPlainText("План тренировки", text)
    clipboard?.setPrimaryClip(clip)
    Toast.makeText(context, "План скопирован в буфер обмена 📋", Toast.LENGTH_SHORT).show()
}

private fun shareKyorugiPlan(
    context: android.content.Context,
    week: KyorugiWeekDetail,
    dayIndex: Int
) {
    val text = getFormattedDayPlanText(week, dayIndex)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Поделиться планом тренировки")
    context.startActivity(shareIntent)
}

// =========================================================================
// 4-STATION ROTATION TIMER DIALOG (7.5 MIN PER STATION)
// =========================================================================
@Composable
fun KyorugiStationRotationTimerDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var activeStation by remember { mutableStateOf(1) }
    var stationMinutes by remember { mutableStateOf(7) }
    var stationSeconds by remember { mutableStateOf(30) } // 7:30
    var secondsRemaining by remember { mutableStateOf(450) } // 7.5 * 60
    var isRunning by remember { mutableStateOf(false) }
    var soundEnabled by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(true) }

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
        }
    }

    val playSound = remember {
        { toneType: Int, durationMs: Int ->
            if (soundEnabled) {
                try {
                    val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                    toneGen.startTone(toneType, durationMs)
                } catch (_: Exception) {}
            }
        }
    }

    val triggerVibrate = remember {
        { pattern: LongArray ->
            if (vibrationEnabled && vibrator != null && vibrator.hasVibrator()) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(pattern, -1)
                    }
                } catch (_: Exception) {}
            }
        }
    }

    LaunchedEffect(isRunning, secondsRemaining) {
        if (isRunning && secondsRemaining > 0) {
            // Check for 30s alert
            if (secondsRemaining == 30) {
                playSound(ToneGenerator.TONE_PROP_BEEP, 300)
                triggerVibrate(longArrayOf(0, 200, 100, 200))
            }
            delay(1000L)
            secondsRemaining -= 1
        } else if (isRunning && secondsRemaining == 0) {
            // Station finished signal!
            playSound(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 800)
            triggerVibrate(longArrayOf(0, 400, 200, 400, 200, 600))

            // Station finished! Move to next
            if (activeStation < 4) {
                activeStation += 1
                secondsRemaining = stationMinutes * 60 + stationSeconds
            } else {
                isRunning = false
            }
        }
    }

    val displayMin = secondsRemaining / 60
    val displaySec = secondsRemaining % 60

    val stationTitles = listOf(
        "Станция 1: Лапы с главным тренером (Изоляция/Свитч)",
        "Станция 2: Координационная лестница & ОФП прыгучести",
        "Станция 3: Отработка связок в парах (Ракетки/Мишени)",
        "Станция 4: Реакция, челночный степ & балансиры"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Таймер ротации 4 станций ⏱️",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Color(0xFF0F172A)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sound & Vibration Toggles Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (soundEnabled) Color(0xFFEFF6FF) else Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, if (soundEnabled) Color(0xFF93C5FD) else Color(0xFFCBD5E1)),
                        modifier = Modifier.clickable { soundEnabled = !soundEnabled }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (soundEnabled) "🔔 Звук ВКЛ" else "🔕 Звук ВЫКЛ", fontSize = 11.sp, color = if (soundEnabled) Color(0xFF1D4ED8) else Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (vibrationEnabled) Color(0xFFECFDF5) else Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, if (vibrationEnabled) Color(0xFFA7F3D0) else Color(0xFFCBD5E1)),
                        modifier = Modifier.clickable { vibrationEnabled = !vibrationEnabled }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (vibrationEnabled) "📳 Вибро ВКЛ" else "📵 Вибро ВЫКЛ", fontSize = 11.sp, color = if (vibrationEnabled) Color(0xFF047857) else Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Station indicator 1..4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..4).forEach { st ->
                        val isCurr = st == activeStation
                        val isDone = st < activeStation
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    activeStation = st
                                    secondsRemaining = stationMinutes * 60 + stationSeconds
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isCurr -> Color(0xFF2563EB)
                                isDone -> Color(0xFF10B981)
                                else -> Color(0xFFF1F5F9)
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Станция $st",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurr || isDone) Color.White else Color(0xFF475569)
                                )
                                Text(
                                    text = if (isDone) "Готово" else if (isCurr) "Идет" else "Ожидание",
                                    fontSize = 8.5.sp,
                                    color = if (isCurr || isDone) Color.White.copy(alpha = 0.85f) else Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Current station name
                Surface(
                    color = Color(0xFFEFF6FF),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stationTitles[activeStation - 1],
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF1D4ED8),
                        modifier = Modifier.padding(10.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Digital Timer
                Text(
                    text = String.format("%02d:%02d", displayMin, displaySec),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = if (secondsRemaining <= 30 && secondsRemaining > 0) Color(0xFFDC2626) else Color(0xFF0F172A)
                )

                if (secondsRemaining <= 30 && secondsRemaining > 0) {
                    Text(
                        text = "📢 Внимание! 30 секунд до свистка ротации!",
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Timer Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) Color(0xFFEF4444) else Color(0xFF10B981)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRunning) "Пауза" else "Старт свистка", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            secondsRemaining = stationMinutes * 60 + stationSeconds
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Сброс")
                    }
                }
            }
        }
    }
}

@Composable
fun KyorugiProgramDialog(
    viewModel: AppViewModel,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KyorugiProgramView(
            viewModel = viewModel,
            onClose = onDismiss
        )
    }
}

