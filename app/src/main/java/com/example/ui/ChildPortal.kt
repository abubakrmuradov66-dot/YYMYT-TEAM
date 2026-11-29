package com.example.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.StudentEntity
import com.example.ui.theme.PrimaryBlue

/**
 * Dedicated Child / Young Champion Portal ("Юный Чемпион").
 * Features gamification:
 * - Dynamic level & belt display
 * - Daily Taekwondo Homework tasks with interactive checkboxes
 * - Instant submission with automatic notification sent to parents
 * - Reflex reaction & speed drill game
 * - Interactive Korean Taekwondo Dictionary with sound & quiz
 * - Poomsae video learning & step guide
 * - Belt tying interactive guide
 * - Virtual Trophy & Achievement Shelf
 */
@Composable
fun ChildPortal(
    viewModel: AppViewModel,
    student: StudentEntity
) {
    val context = LocalContext.current
    val appLang by viewModel.appLanguage.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val headCoachName by viewModel.headCoachName.collectAsStateWithLifecycle()
    val contactPhone by viewModel.contactPhone.collectAsStateWithLifecycle()
    val clubAddress by viewModel.clubAddress.collectAsStateWithLifecycle()
    val schedule by viewModel.schedule.collectAsStateWithLifecycle()
    val tuitionFee by viewModel.tuitionFee.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) } // 0: ДЗ (Homework), 1: Тренировки & Пумсэ, 2: Тест реакции, 3: Словарь, 4: Достижения
    var showExitDialog by remember { mutableStateOf(false) }

    // Dialog shortcuts
    var showReflexDialog by remember { mutableStateOf(false) }
    var showPoomsaeDialog by remember { mutableStateOf(false) }
    var showGlossaryDialog by remember { mutableStateOf(false) }
    var showBeltTyingDialog by remember { mutableStateOf(false) }
    var showDigitalPassDialog by remember { mutableStateOf(false) }
    var showCoachContactDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    // Homework states
    val todayDate = remember { AppViewModel.getTodayDateString() }
    val submissions by viewModel.getSubmissionsForStudent(student.id).collectAsStateWithLifecycle(emptyList())
    val todaySubmission = submissions.firstOrNull { it.date == todayDate }

    var task1Done by remember { mutableStateOf(false) }
    var task2Done by remember { mutableStateOf(false) }
    var task3Done by remember { mutableStateOf(false) }
    var childComment by remember { mutableStateOf("") }

    LaunchedEffect(todaySubmission) {
        if (todaySubmission != null) {
            task1Done = todaySubmission.task1Completed
            task2Done = todaySubmission.task2Completed
            task3Done = todaySubmission.task3Completed
            if (childComment.isEmpty() && todaySubmission.notes.isNotEmpty()) {
                childComment = todaySubmission.notes
            }
        }
    }

    val completedCount = (if (task1Done) 1 else 0) + (if (task2Done) 1 else 0) + (if (task3Done) 1 else 0)
    val isAllHomeworkDone = completedCount == 3

    BackHandler {
        if (showScheduleDialog || showReflexDialog || showPoomsaeDialog || showGlossaryDialog || showBeltTyingDialog || showDigitalPassDialog || showCoachContactDialog) {
            showScheduleDialog = false
            showReflexDialog = false
            showPoomsaeDialog = false
            showGlossaryDialog = false
            showBeltTyingDialog = false
            showDigitalPassDialog = false
            showCoachContactDialog = false
        } else if (selectedTab != 0) {
            selectedTab = 0
        } else {
            showExitDialog = true
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF1E3A8A),
                                Color(0xFF2563EB),
                                Color(0xFFDC2626)
                            )
                        )
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(2.dp, Color(0xFFFFD700)),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_ymyt_taekwondo_logo_1787945750092),
                                contentDescription = "Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (appLang == AppLanguage.KG) "ЖАШ ЧЕМПИОН 🥋" else "ЮНЫЙ ЧЕМПИОН 🥋",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Text(
                                text = "YMYT CLUB • ДЕТСКИЙ КАБИНЕТ",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Pass button
                        IconButton(
                            onClick = { showDigitalPassDialog = true },
                            modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = "Пропуск", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        // Logout button
                        IconButton(
                            onClick = { showExitDialog = true },
                            modifier = Modifier.background(Color(0xFFEF4444).copy(alpha = 0.4f), CircleShape)
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Выйти", tint = Color.White)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Student Hero Banner Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF1E293B) else Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.5.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val beltColor = getBeltColorRaw(student.belt)
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(3.dp, beltColor, CircleShape)
                        ) {
                            StudentAvatarImage(
                                student = student,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = beltColor.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, beltColor)
                                ) {
                                    Text(
                                        text = "🥋 ${student.belt}",
                                        color = if (student.belt.contains("Белый") && !isDarkMode) Color.Black else beltColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = Color(0xFFFEF3C7),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "⭐ Уровень: 5",
                                        color = Color(0xFFB45309),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Quick Action Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showReflexDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text("⚡ Реакция", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { showGlossaryDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text("📚 Словарь", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { showPoomsaeDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text("🥋 Пхумсэ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showScheduleDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("child_open_schedule_button")
                    ) {
                        Text(
                            text = "📅 Расписание тренировок • 📍 $clubAddress",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Tab Hub
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9), RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Pair("📝 ДЗ Чемпиона", 0),
                    Pair("🥋 Пхумсэ & Удары", 1),
                    Pair("🏆 Награды", 2)
                ).forEach { (title, idx) ->
                    val isSel = selectedTab == idx
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) PrimaryBlue else Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontWeight = if (isSel) FontWeight.Black else FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (isSel) Color.White else Color(0xFF475569)
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // --- TAB 0: HOMEWORK COMPLETION & PARENT NOTIFICATION ---
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (todaySubmission != null) Color(0xFFF0FDF4) else Color(0xFFFFFBEB)
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            if (todaySubmission != null) Color(0xFF22C55E) else Color(0xFFF59E0B)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (todaySubmission != null) "🎉" else "🥋",
                                fontSize = 32.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column {
                                Text(
                                    text = if (todaySubmission != null) 
                                        "МОЛОДЕЦ! ДЗ ОТПРАВЛЕНО РОДИТЕЛЯМ!" 
                                        else "ЗАДАНИЕ НА СЕГОДНЯ: ВЫПОЛНЯЙ!",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.5.sp,
                                    color = if (todaySubmission != null) Color(0xFF15803D) else Color(0xFFB45309)
                                )
                                Text(
                                    text = if (todaySubmission != null) 
                                        "Родитель видит статус: ${if (isAllHomeworkDone) "Выполнено на 100% ✅" else "Частично ($completedCount/3) ⏳"}" 
                                        else "Отмечай галочки по мере выполнения, затем нажми кнопку внизу!",
                                    fontSize = 12.sp,
                                    color = if (todaySubmission != null) Color(0xFF166534) else Color(0xFF92400E)
                                )
                            }
                        }
                    }

                    // Interactive Checklist of Exercises
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Упражнения от Сабомнима 🥋",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "Дата задания: $todayDate",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Task 1
                            TaskCheckRow(
                                title = "1. Сила и выносливость (ОФП)",
                                desc = "• 50 приседаний с прыжком\n• 50 отжиманий от пола\n• Планка на локтях 2 минуты",
                                checked = task1Done,
                                onCheckedChange = { task1Done = it }
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFE2E8F0))

                            // Task 2
                            TaskCheckRow(
                                title = "2. Удары и техника (СФП)",
                                desc = "• Ап-чаги (прямой удар ногой) — по 30 раз на каждую ногу\n• Долио-чаги (круговой удар) — по 30 раз\n• Повторить Пхумсэ своего пояса 3 раза подряд",
                                checked = task2Done,
                                onCheckedChange = { task2Done = it }
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFE2E8F0))

                            // Task 3
                            TaskCheckRow(
                                title = "3. Растяжка и Дисциплина",
                                desc = "• Поперечный и продольный шпагат (15 минут)\n• Помощь родителям дома (убрать кровать/помыть посуду)\n• Повторить 5 корейских команд",
                                checked = task3Done,
                                onCheckedChange = { task3Done = it }
                            )
                        }
                    }

                    // Notes from Child
                    OutlinedTextField(
                        value = childComment,
                        onValueChange = { childComment = it },
                        label = { Text("Сообщение для родителей и тренера 💬") },
                        placeholder = { Text("Например: 'Я сделал все 50 отжиманий без перерыва!'") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Big Submit Button
                    Button(
                        onClick = {
                            viewModel.submitHomework(
                                studentId = student.id,
                                variant = "Домашнее задание ученика",
                                task1 = task1Done,
                                task2 = task2Done,
                                task3 = task3Done,
                                notes = childComment,
                                date = todayDate
                            )
                            TaekwondoAudioService.playVictoryChime()
                            Toast.makeText(
                                context,
                                "Отлично! Задание отправлено родителям и тренеру! 🥋🔥",
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAllHomeworkDone) Color(0xFF16A34A) else PrimaryBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = if (isAllHomeworkDone) Icons.Default.Verified else Icons.Default.Send,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAllHomeworkDone) "ОТПРАВИТЬ: 100% ВЫПОЛНЕНО! 🚀" else "ОТПРАВИТЬ СТАТУС ВЫПОЛНЕНИЯ 📲",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }

                    // Motivation Quote
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("💡", fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
                            Text(
                                text = "«Чемпионы тренируются не тогда, когда есть настроение, а каждый день!» — Сабомним",
                                fontSize = 12.sp,
                                color = Color(0xFF1E40AF),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                1 -> {
                    // --- TAB 1: POOMSAE & TECHNIQUES ---
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Академия Таэквондо WT 🥋", fontWeight = FontWeight.Black, fontSize = 16.sp, color = PrimaryBlue)
                            Text("Изучай технику, видеоуроки и терминологию", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                    .clickable { showPoomsaeDialog = true }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🥋", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Интерактивный справочник Пхумсэ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Тхэгук 1-8 Иль Чжан, И Чжан, Сам Чжан...", fontSize = 12.sp, color = Color.Gray)
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PrimaryBlue)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                    .clickable { showGlossaryDialog = true }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🇰🇷", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Корейский словарь и команды", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Чарет, Кённе, Сичжак, Калё, Кесок...", fontSize = 12.sp, color = Color.Gray)
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PrimaryBlue)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF8FAFC))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                    .clickable { showBeltTyingDialog = true }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🎀", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Как правильно завязать пояс", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Пошаговый гид с картинками и правилами", fontSize = 12.sp, color = Color.Gray)
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = PrimaryBlue)
                            }
                        }
                    }
                }

                2 -> {
                    // --- TAB 2: ACHIEVEMENTS & TROPHIES ---
                    AchievementsCard(student)
                    Spacer(modifier = Modifier.height(12.dp))
                    TrophyShelfCard(
                        student = student,
                        onOpenAddTrophy = {
                            TaekwondoAudioService.playVictoryChime()
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    BeltProgressRoadmap(student.belt)
                }
            }
        }
    }

    // Dialogs
    if (showReflexDialog) {
        KickReflexAndSpeedDialog(onDismiss = { showReflexDialog = false })
    }

    if (showPoomsaeDialog) {
        PoomsaeGuideDialog(onDismiss = { showPoomsaeDialog = false })
    }

    if (showGlossaryDialog) {
        KoreanTerminologyDialog(onDismiss = { showGlossaryDialog = false })
    }

    if (showBeltTyingDialog) {
        BeltTyingGuideDialog(onDismiss = { showBeltTyingDialog = false })
    }

    if (showDigitalPassDialog) {
        StudentDigitalPassDialog(
            student = student,
            headCoachName = headCoachName,
            contactPhone = contactPhone,
            onDismiss = { showDigitalPassDialog = false }
        )
    }

    if (showScheduleDialog) {
        ClubScheduleAndAddressDialog(
            scheduleList = schedule,
            clubAddress = clubAddress,
            contactPhone = contactPhone,
            tuitionFee = tuitionFee.toInt(),
            onDismiss = { showScheduleDialog = false }
        )
    }

    if (showCoachContactDialog) {
        CoachContactDialog(
            headCoachName = headCoachName,
            contactPhone = contactPhone,
            clubAddress = clubAddress,
            studentName = student.name,
            onDismiss = { showCoachContactDialog = false }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Выход из детского кабинета") },
            text = { Text("Вы уверены, что хотите выйти?") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Выйти")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun TaskCheckRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF16A34A),
                uncheckedColor = Color(0xFF94A3B8)
            )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (checked) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                fontSize = 12.sp,
                color = if (checked) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp
            )
        }
    }
}
