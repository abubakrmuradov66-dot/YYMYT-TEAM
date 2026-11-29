package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AttendanceStatus
import com.example.data.Students

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsManagementScreen(
    viewModel: StudentsViewModel,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    val students by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val presentCount by viewModel.presentCount.collectAsStateWithLifecycle()
    val absentCount by viewModel.absentCount.collectAsStateWithLifecycle()
    val lateCount by viewModel.lateCount.collectAsStateWithLifecycle()
    val attendancePercentage by viewModel.attendancePercentage.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedBeltFilter by viewModel.selectedBeltFilter.collectAsStateWithLifecycle()
    val selectedAttendanceFilter by viewModel.selectedAttendanceFilter.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<Students?>(null) }
    var deletingStudent by remember { mutableStateOf<Students?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🥋 Taekwondo Students",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("back_button")
                        ) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Назад")
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.seedSampleTaekwondoStudents() },
                        modifier = Modifier.testTag("seed_students_button")
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Обновить / Заполнить")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_student_fab")
            ) {
                Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Добавить ученика")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // 1. Stats and Overview Card
            AttendanceSummaryCard(
                totalCount = totalCount,
                presentCount = presentCount,
                absentCount = absentCount,
                lateCount = lateCount,
                attendancePercentage = attendancePercentage,
                onMarkAllPresent = { viewModel.markAllPresent() },
                onMarkAllAbsent = { viewModel.markAllAbsent() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                label = { Text("Поиск ученика по имени...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Очистить поиск")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_students_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Belt Filters Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val belts = listOf("All", "White", "Yellow", "Green", "Blue", "Red", "Black")
                belts.forEach { belt ->
                    FilterChip(
                        selected = selectedBeltFilter.equals(belt, ignoreCase = true),
                        onClick = { viewModel.setBeltFilter(belt) },
                        label = { Text(belt) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(getBeltColorVisual(belt))
                                    .border(1.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                            )
                        },
                        modifier = Modifier.testTag("filter_belt_$belt")
                    )
                }
            }

            // 4. Attendance Status Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val statuses = listOf("All", "Present", "Absent", "Late", "Excused")
                statuses.forEach { status ->
                    FilterChip(
                        selected = selectedAttendanceFilter.equals(status, ignoreCase = true),
                        onClick = { viewModel.setAttendanceFilter(status) },
                        label = {
                            val emoji = when (status) {
                                "Present" -> "🟢 "
                                "Absent" -> "🔴 "
                                "Late" -> "🟡 "
                                "Excused" -> "🔵 "
                                else -> ""
                            }
                            Text("$emoji$status")
                        },
                        modifier = Modifier.testTag("filter_status_$status")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5. Students List
            if (students.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🥋",
                            fontSize = 48.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Ученики не найдены",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Измените фильтр или добавьте нового ученика",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("students_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp, top = 4.dp)
                ) {
                    items(students, key = { it.id }) { student ->
                        StudentCardItem(
                            student = student,
                            onToggleStatus = { viewModel.toggleAttendance(student) },
                            onSelectStatus = { newStatus ->
                                viewModel.updateAttendanceStatus(student.id, newStatus)
                            },
                            onEdit = { editingStudent = student },
                            onDelete = { deletingStudent = student }
                        )
                    }
                }
            }
        }
    }

    // Add Student Dialog
    if (showAddDialog) {
        StudentFormDialog(
            student = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, belt, status, age, phone, rank, notes ->
                viewModel.addStudent(
                    name = name,
                    beltColor = belt,
                    attendanceStatus = status,
                    age = age,
                    phone = phone,
                    rank = rank,
                    notes = notes
                )
                showAddDialog = false
            }
        )
    }

    // Edit Student Dialog
    editingStudent?.let { student ->
        StudentFormDialog(
            student = student,
            onDismiss = { editingStudent = null },
            onSave = { name, belt, status, age, phone, rank, notes ->
                viewModel.updateStudent(
                    student.copy(
                        name = name,
                        beltColor = belt,
                        attendanceStatus = status,
                        age = age,
                        phone = phone,
                        rank = rank,
                        notes = notes
                    )
                )
                editingStudent = null
            }
        )
    }

    // Delete Confirmation Dialog
    deletingStudent?.let { student ->
        AlertDialog(
            onDismissRequest = { deletingStudent = null },
            title = { Text("Удалить ученика?") },
            text = { Text("Вы уверены, что хотите удалить ученика ${student.name} из базы данных?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteStudent(student)
                        deletingStudent = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingStudent = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun AttendanceSummaryCard(
    totalCount: Int,
    presentCount: Int,
    absentCount: Int,
    lateCount: Int,
    attendancePercentage: Int,
    onMarkAllPresent: () -> Unit,
    onMarkAllAbsent: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("attendance_summary_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Посещаемость команды",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Всего учеников: $totalCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(
                        text = "$attendancePercentage%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (attendancePercentage / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (attendancePercentage >= 70) Color(0xFF10B981) else Color(0xFFF59E0B),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusBadge(count = presentCount, label = "Присутствуют", emoji = "🟢", color = Color(0xFF10B981))
                StatusBadge(count = absentCount, label = "Отсутствуют", emoji = "🔴", color = Color(0xFFEF4444))
                StatusBadge(count = lateCount, label = "Опоздали", emoji = "🟡", color = Color(0xFFF59E0B))
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onMarkAllPresent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mark_all_present_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text("Все здесь 🟢", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onMarkAllAbsent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mark_all_absent_button"),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text("Сбросить 🔴", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(
    count: Int,
    label: String,
    emoji: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = emoji, fontSize = 14.sp)
        Column {
            Text(
                text = "$count",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = color
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StudentCardItem(
    student: Students,
    onToggleStatus: () -> Unit,
    onSelectStatus: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val statusEnum = AttendanceStatus.fromString(student.attendanceStatus)
    val statusBg = when (statusEnum) {
        AttendanceStatus.PRESENT -> Color(0xFF10B981).copy(alpha = 0.15f)
        AttendanceStatus.ABSENT -> Color(0xFFEF4444).copy(alpha = 0.15f)
        AttendanceStatus.LATE -> Color(0xFFF59E0B).copy(alpha = 0.15f)
        AttendanceStatus.EXCUSED -> Color(0xFF3B82F6).copy(alpha = 0.15f)
    }
    val statusTextColor = when (statusEnum) {
        AttendanceStatus.PRESENT -> Color(0xFF047857)
        AttendanceStatus.ABSENT -> Color(0xFFB91C1C)
        AttendanceStatus.LATE -> Color(0xFFB45309)
        AttendanceStatus.EXCUSED -> Color(0xFF1D4ED8)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_card_${student.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Name & Rank
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Belt Color Indicator
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(getBeltColorVisual(student.beltColor))
                            .border(1.5.dp, Color.Gray.copy(alpha = 0.4f), CircleShape)
                    )

                    Column {
                        Text(
                            text = student.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = student.beltColor,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (student.rank.isNotBlank()) {
                                Text(
                                    text = "• ${student.rank}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (student.age > 0) {
                                Text(
                                    text = "• ${student.age} лет",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Attendance Status Pill (clickable to toggle)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusBg,
                    modifier = Modifier
                        .clickable { onToggleStatus() }
                        .testTag("status_pill_${student.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = statusEnum.emoji, fontSize = 12.sp)
                        Text(
                            text = student.attendanceStatus,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = statusTextColor
                        )
                    }
                }
            }

            if (student.notes.isNotBlank()) {
                Text(
                    text = "📝 ${student.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick status buttons and Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quick Attendance Chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        AttendanceStatus.PRESENT to "🟢",
                        AttendanceStatus.ABSENT to "🔴",
                        AttendanceStatus.LATE to "🟡",
                        AttendanceStatus.EXCUSED to "🔵"
                    ).forEach { (status, emoji) ->
                        val isSelected = statusEnum == status
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectStatus(status.displayName) }
                                .testTag("quick_status_${student.id}_${status.name}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                Text(text = emoji, fontSize = 15.sp)
                            }
                        }
                    }
                }

                // Edit and Delete Icons
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("edit_student_${student.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Редактировать",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("delete_student_${student.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Удалить",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentFormDialog(
    student: Students?,
    onDismiss: () -> Unit,
    onSave: (name: String, belt: String, status: String, age: Int, phone: String, rank: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf(student?.name ?: "") }
    var belt by remember { mutableStateOf(student?.beltColor ?: "Белый (White)") }
    var status by remember { mutableStateOf(student?.attendanceStatus ?: AttendanceStatus.PRESENT.displayName) }
    var ageText by remember { mutableStateOf(if ((student?.age ?: 0) > 0) student?.age.toString() else "") }
    var phone by remember { mutableStateOf(student?.phone ?: "") }
    var rank by remember { mutableStateOf(student?.rank ?: "") }
    var notes by remember { mutableStateOf(student?.notes ?: "") }
    var hasError by remember { mutableStateOf(false) }

    val beltOptions = listOf(
        "Белый (White)",
        "Жёлтый (Yellow)",
        "Зелёный (Green)",
        "Синий (Blue)",
        "Красный (Red)",
        "Чёрный (Black 1 Dan)",
        "Чёрный (Black 2 Dan)"
    )

    val statusOptions = listOf(
        AttendanceStatus.PRESENT.displayName,
        AttendanceStatus.ABSENT.displayName,
        AttendanceStatus.LATE.displayName,
        AttendanceStatus.EXCUSED.displayName
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (student == null) "🥋 Добавить ученика" else "🥋 Редактировать ученика")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) hasError = false
                    },
                    label = { Text("ФИО ученика *") },
                    isError = hasError,
                    supportingText = { if (hasError) Text("Имя обязательно для заполнения") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_student_name_input")
                )

                // Belt Selector
                Text(text = "Цвет пояса:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    beltOptions.forEach { option ->
                        FilterChip(
                            selected = belt == option,
                            onClick = { belt = option },
                            label = { Text(option) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(getBeltColorVisual(option))
                                        .border(1.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                                )
                            }
                        )
                    }
                }

                // Attendance Status Selector
                Text(text = "Статус посещаемости:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    statusOptions.forEach { opt ->
                        val emoji = when (opt) {
                            "Present" -> "🟢 "
                            "Absent" -> "🔴 "
                            "Late" -> "🟡 "
                            else -> "🔵 "
                        }
                        FilterChip(
                            selected = status == opt,
                            onClick = { status = opt },
                            label = { Text("$emoji$opt") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Возраст") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rank,
                        onValueChange = { rank = it },
                        label = { Text("Разряд (Кып/Дан)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Телефон родителя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметки (достижения, ОФП)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        hasError = true
                    } else {
                        val age = ageText.toIntOrNull() ?: 0
                        onSave(name, belt, status, age, phone, rank, notes)
                    }
                },
                modifier = Modifier.testTag("dialog_save_student_button")
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

private fun getBeltColorVisual(belt: String): Color {
    val lower = belt.lowercase()
    return when {
        lower.contains("white") || lower.contains("бел") -> Color(0xFFF1F5F9)
        lower.contains("yellow") || lower.contains("желт") || lower.contains("жёлт") -> Color(0xFFFACC15)
        lower.contains("green") || lower.contains("зелен") || lower.contains("зелён") -> Color(0xFF10B981)
        lower.contains("blue") || lower.contains("син") -> Color(0xFF3B82F6)
        lower.contains("red") || lower.contains("красн") -> Color(0xFFEF4444)
        lower.contains("black") || lower.contains("черн") || lower.contains("чёрн") || lower.contains("дан") -> Color(0xFF0F172A)
        else -> Color(0xFF94A3B8)
    }
}
