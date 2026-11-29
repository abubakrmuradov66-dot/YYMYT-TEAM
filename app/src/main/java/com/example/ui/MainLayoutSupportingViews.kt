package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

object TaekwondoCategories {
    val BELTS_AND_GUPS = listOf(
        Pair("Белый", "10 Кып"),
        Pair("Бело-жёлтый", "9 Кып"),
        Pair("Жёлтый", "8 Кып"),
        Pair("Жёлто-зелёный", "7 Кып"),
        Pair("Зелёный", "6 Кып"),
        Pair("Зелёно-синий", "5 Кып"),
        Pair("Синий", "4 Кып"),
        Pair("Сине-красный", "3 Кып"),
        Pair("Красный", "2 Кып"),
        Pair("Красно-чёрный (Пхум)", "1 Кып"),
        Pair("1 Дан / Пхум", "1 Дан"),
        Pair("2 Дан", "2 Дан"),
        Pair("3 Дан", "3 Дан")
    )

    val AGE_CATEGORIES = listOf(
        "Дети (6-9 лет)",
        "Младшие кадеты (10-11 лет)",
        "Кадеты (12-14 лет)",
        "Юниоры (15-17 лет)",
        "Взрослые (18+ лет)"
    )

    val WEIGHT_CATEGORIES_BY_AGE = mapOf(
        "Дети (6-9 лет)" to listOf("до 22 кг", "до 24 кг", "до 26 кг", "до 28 кг", "до 30 кг", "до 33 кг", "до 36 кг", "до 40 кг", "+40 кг"),
        "Младшие кадеты (10-11 лет)" to listOf("-27 кг", "-30 кг", "-33 кг", "-36 кг", "-40 кг", "-44 кг", "-48 кг", "+48 кг"),
        "Кадеты (12-14 лет)" to listOf("-33 кг", "-37 кг", "-41 кг", "-45 кг", "-49 кг", "-53 кг", "-57 кг", "-61 кг", "-65 кг", "+65 кг"),
        "Юниоры (15-17 лет)" to listOf("-45 кг", "-48 кг", "-51 кг", "-55 кг", "-59 кг", "-63 кг", "-68 кг", "-73 кг", "-78 кг", "+78 кг"),
        "Взрослые (18+ лет)" to listOf("-54 кг", "-58 кг", "-63 кг", "-68 кг", "-74 кг", "-80 кг", "-87 кг", "+87 кг")
    )

    fun suggestAgeCategory(age: Int): String {
        return when {
            age in 1..9 -> "Дети (6-9 лет)"
            age in 10..11 -> "Младшие кадеты (10-11 лет)"
            age in 12..14 -> "Кадеты (12-14 лет)"
            age in 15..17 -> "Юниоры (15-17 лет)"
            age >= 18 -> "Взрослые (18+ лет)"
            else -> "Дети (6-9 лет)"
        }
    }

    fun suggestWeightCategory(ageCategory: String, weightKg: Double): String {
        if (weightKg <= 0.0) return ""
        return when (ageCategory) {
            "Дети (6-9 лет)" -> when {
                weightKg <= 22 -> "до 22 кг"
                weightKg <= 24 -> "до 24 кг"
                weightKg <= 26 -> "до 26 кг"
                weightKg <= 28 -> "до 28 кг"
                weightKg <= 30 -> "до 30 кг"
                weightKg <= 33 -> "до 33 кг"
                weightKg <= 36 -> "до 36 кг"
                weightKg <= 40 -> "до 40 кг"
                else -> "+40 кг"
            }
            "Младшие кадеты (10-11 лет)" -> when {
                weightKg <= 27 -> "-27 кг"
                weightKg <= 30 -> "-30 кг"
                weightKg <= 33 -> "-33 кг"
                weightKg <= 36 -> "-36 кг"
                weightKg <= 40 -> "-40 кг"
                weightKg <= 44 -> "-44 кг"
                weightKg <= 48 -> "-48 кг"
                else -> "+48 кг"
            }
            "Кадеты (12-14 лет)" -> when {
                weightKg <= 33 -> "-33 кг"
                weightKg <= 37 -> "-37 кг"
                weightKg <= 41 -> "-41 кг"
                weightKg <= 45 -> "-45 кг"
                weightKg <= 49 -> "-49 кг"
                weightKg <= 53 -> "-53 кг"
                weightKg <= 57 -> "-57 кг"
                weightKg <= 61 -> "-61 кг"
                weightKg <= 65 -> "-65 кг"
                else -> "+65 кг"
            }
            "Юниоры (15-17 лет)" -> when {
                weightKg <= 45 -> "-45 кг"
                weightKg <= 48 -> "-48 кг"
                weightKg <= 51 -> "-51 кг"
                weightKg <= 55 -> "-55 кг"
                weightKg <= 59 -> "-59 кг"
                weightKg <= 63 -> "-63 кг"
                weightKg <= 68 -> "-68 кг"
                weightKg <= 73 -> "-73 кг"
                weightKg <= 78 -> "-78 кг"
                else -> "+78 кг"
            }
            "Взрослые (18+ лет)" -> when {
                weightKg <= 54 -> "-54 кг"
                weightKg <= 58 -> "-58 кг"
                weightKg <= 63 -> "-63 кг"
                weightKg <= 68 -> "-68 кг"
                weightKg <= 74 -> "-74 кг"
                weightKg <= 80 -> "-80 кг"
                weightKg <= 87 -> "-87 кг"
                else -> "+87 кг"
            }
            else -> ""
        }
    }
}

fun getTaekwondoRank(belt: String, customRank: String = ""): String {
    if (customRank.isNotBlank() && customRank != "Без разряда") return customRank
    val clean = belt.replace("ё", "е").trim()
    return when {
        clean.contains("Бело-желтый", ignoreCase = true) -> "9 Кып"
        clean.contains("Белый", ignoreCase = true) -> "10 Кып"
        clean.contains("Желто-зеленый", ignoreCase = true) -> "7 Кып"
        clean.contains("Желтый", ignoreCase = true) -> "8 Кып"
        clean.contains("Зелено-синий", ignoreCase = true) -> "5 Кып"
        clean.contains("Зеленый", ignoreCase = true) -> "6 Кып"
        clean.contains("Сине-красный", ignoreCase = true) -> "3 Кып"
        clean.contains("Синий", ignoreCase = true) -> "4 Кып"
        clean.contains("Красно-черный", ignoreCase = true) -> "1 Кып"
        clean.contains("Красный", ignoreCase = true) -> "2 Кып"
        clean.contains("1 Дан", ignoreCase = true) || clean.contains("1 Пхум", ignoreCase = true) -> "1 Дан"
        clean.contains("2 Дан", ignoreCase = true) || clean.contains("2 Пхум", ignoreCase = true) -> "2 Дан"
        clean.contains("3 Дан", ignoreCase = true) || clean.contains("3 Пхум", ignoreCase = true) -> "3 Дан"
        clean.contains("Черный", ignoreCase = true) -> "1 Дан"
        else -> if (customRank.isNotBlank()) customRank else "10 Кып"
    }
}

@Composable
fun StudentAvatarImage(
    student: StudentEntity,
    modifier: Modifier = Modifier
) {
    if (student.avatarUri.isNotBlank()) {
        AsyncImage(
            model = student.avatarUri,
            contentDescription = student.name,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(PrimaryBlue.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = student.name.take(1).uppercase(),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = PrimaryBlue
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementFeedScreen(
    viewModel: AppViewModel,
    isCoach: Boolean,
    scrollable: Boolean = true
) {
    val announcements by viewModel.announcements.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val contentBody = @Composable {
        if (announcements.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Пока нет объявлений", color = Color.Gray, fontSize = 14.sp)
            }
        } else {
            announcements.forEach { item ->
                val isUrgent = item.priority.contains("Срочно", ignoreCase = true) || item.priority.contains("Важно", ignoreCase = true)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUrgent) Color(0xFFFEF2F2) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isUrgent) Color(0xFFF87171) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (isUrgent) Color(0xFFB91C1C) else MaterialTheme.colorScheme.onSurface
                            )
                            if (isUrgent) {
                                Surface(
                                    color = Color(0xFFDC2626),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = item.priority.uppercase(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.content,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            lineHeight = 19.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.date,
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            if (isCoach) {
                                IconButton(
                                    onClick = { viewModel.deleteAnnouncement(item.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Объявления клуба 📢",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Новости, турниры и важные события YMYT CLUB",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            if (isCoach) {
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .background(PrimaryBlue, CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить", tint = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (scrollable) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(announcements, key = { it.id }) { item ->
                    val isUrgent = item.priority.contains("Срочно", ignoreCase = true) || item.priority.contains("Важно", ignoreCase = true)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUrgent) Color(0xFFFEF2F2) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isUrgent) Color(0xFFF87171) else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (isUrgent) Color(0xFFB91C1C) else MaterialTheme.colorScheme.onSurface
                                )
                                if (isUrgent) {
                                    Surface(
                                        color = Color(0xFFDC2626),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = item.priority.uppercase(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.content,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                lineHeight = 19.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.date,
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                if (isCoach) {
                                    IconButton(
                                        onClick = { viewModel.deleteAnnouncement(item.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column {
                contentBody()
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var isImportant by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Новое объявление 📢", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Заголовок") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Текст объявления") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isImportant, onCheckedChange = { isImportant = it })
                        Text("Отметить как важное", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            viewModel.addAnnouncement(
                                title = title.trim(),
                                content = content.trim(),
                                priority = if (isImportant) "Важно" else "Информация",
                                category = "Общее"
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Опубликовать")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
fun CalendarSection(
    viewModel: AppViewModel,
    isCoach: Boolean,
    scrollable: Boolean = true
) {
    val clubEvents by viewModel.clubEvents.collectAsState()
    var showAddEventDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Календарь событий 🥋",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Text(
                    text = "Турниры, аттестации, сборы и семинары",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            if (isCoach) {
                FilledTonalButton(
                    onClick = { showAddEventDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Событие", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (clubEvents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("В календаре пока нет запланированных событий", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            val contentList = @Composable {
                clubEvents.forEach { event ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PrimaryBlue.copy(alpha = 0.1f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = event.type.take(2).uppercase(),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = PrimaryBlue
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "📅 ${event.date} • 📍 ${event.location}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                if (event.description.isNotBlank()) {
                                    Text(
                                        text = event.description,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                            if (isCoach) {
                                IconButton(
                                    onClick = { viewModel.deleteClubEvent(event) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (scrollable) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(clubEvents, key = { it.id }) { event ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PrimaryBlue.copy(alpha = 0.1f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = event.type.take(2).uppercase(),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = PrimaryBlue
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = event.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "📅 ${event.date} • 📍 ${event.location}",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                                if (isCoach) {
                                    IconButton(
                                        onClick = { viewModel.deleteClubEvent(event) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column {
                    contentList()
                }
            }
        }
    }

    if (showAddEventDialog) {
        var title by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("СК Токмок") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddEventDialog = false },
            title = { Text("Запланировать событие 🥋", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название события") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Дата (ДД.ММ.ГГГГ)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Место проведения") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Описание / Регламент") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && date.isNotBlank()) {
                            viewModel.addClubEvent(
                                title = title.trim(),
                                description = desc.trim(),
                                type = "Турнир",
                                date = date.trim(),
                                location = location.trim()
                            )
                            showAddEventDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEventDialog = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
fun LibrarySection(
    viewModel: AppViewModel,
    isCoach: Boolean
) {
    val libraryItems by viewModel.libraryItems.collectAsState()
    var selectedCategory by remember { mutableStateOf("Все") }

    val categories = listOf("Все", "Пхумсе", "Правила WT", "Терминология", "Питание")
    val filtered = if (selectedCategory == "Все") libraryItems else libraryItems.filter { it.category.contains(selectedCategory, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Библиотека Taekwondo WT 📚",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryBlue
        )
        Text(
            text = "Методические материалы, пхумсе, термины и правила",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PrimaryBlue
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = PrimaryBlue.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = item.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.description,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentDetailsDialog(
    student: StudentEntity,
    onDismiss: () -> Unit,
    viewModel: AppViewModel,
    onProgressClick: () -> Unit,
    onBeltClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(3.dp, PrimaryBlue, CircleShape)
                ) {
                    StudentAvatarImage(student = student, modifier = Modifier.fillMaxSize())
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = student.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${student.belt} • ${getTaekwondoRank(student.belt, student.rank)}",
                    fontSize = 13.sp,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("👤 Родитель: ${student.parentName}", fontSize = 13.sp)
                        Text("📞 Телефон: ${student.parentPhone}", fontSize = 13.sp)
                        Text("🎂 Возраст: ${student.age} лет", fontSize = 13.sp)
                        Text("💰 Абонемент: ${if (student.isSubscriptionPaid) "Оплачен ✅" else "Не оплачен ❌"}", fontSize = 13.sp)
                        if (student.notes.isNotBlank()) {
                            Text("📝 Заметки: ${student.notes}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onProgressClick,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text("Успехи 📊", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = onBeltClick,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text("Пояс 🥋", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text("Изменить ✏️", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text("Удалить 🗑️", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Закрыть", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun EditStudentProfileDialog(
    student: StudentEntity,
    onDismiss: () -> Unit,
    viewModel: AppViewModel
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(student.name) }
    var ageText by remember { mutableStateOf(if (student.age > 0) student.age.toString() else "") }
    var birthDate by remember { mutableStateOf(student.birthDate) }
    var heightText by remember { mutableStateOf(if (student.heightCm > 0.0) student.heightCm.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } else "") }
    var weightText by remember { mutableStateOf(if (student.weightKg > 0.0) student.weightKg.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } else "") }
    var belt by remember { mutableStateOf(student.belt.ifBlank { "Белый" }) }
    var rank by remember { mutableStateOf(if (student.rank.isNotBlank()) student.rank else getTaekwondoRank(student.belt)) }
    var ageCategory by remember { 
        mutableStateOf(
            if (student.ageCategory.isNotBlank()) student.ageCategory 
            else TaekwondoCategories.suggestAgeCategory(student.age)
        ) 
    }
    var weightCategory by remember { 
        mutableStateOf(
            if (student.weightCategory.isNotBlank()) student.weightCategory 
            else TaekwondoCategories.suggestWeightCategory(ageCategory, student.weightKg)
        ) 
    }
    var avatarUri by remember { mutableStateOf(student.avatarUri) }
    var parentPhone by remember { mutableStateOf(student.parentPhone) }
    var secondaryPhone by remember { mutableStateOf(student.secondaryPhone) }
    var injuries by remember { mutableStateOf(student.injuries) }

    // Photo picker launcher for picking photo in Taekwondo WT uniform
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flag)
            } catch (_: Exception) {}
            avatarUri = uri.toString()
            Toast.makeText(context, "Фото в форме WT выбрано! 🥋", Toast.LENGTH_SHORT).show()
        }
    }

    // Auto-calculate age from birth date if in format dd.MM.yyyy or yyyy-MM-dd
    LaunchedEffect(birthDate) {
        val trimmed = birthDate.trim()
        if (trimmed.length == 10) {
            try {
                val parts = if (trimmed.contains(".")) trimmed.split(".") else trimmed.split("-")
                val year = if (parts[0].length == 4) parts[0].toInt() else parts[2].toInt()
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                val calcAge = currentYear - year
                if (calcAge in 3..60) {
                    ageText = calcAge.toString()
                    val suggested = TaekwondoCategories.suggestAgeCategory(calcAge)
                    if (ageCategory.isBlank() || ageCategory == "Дети (6-9 лет)") {
                        ageCategory = suggested
                    }
                }
            } catch (_: Exception) {}
        }
    }

    // Auto-suggest weight category when weight or ageCategory changes
    LaunchedEffect(weightText, ageCategory) {
        val w = weightText.toDoubleOrNull() ?: 0.0
        if (w > 0.0 && (weightCategory.isBlank() || weightCategory.startsWith("до") || weightCategory.startsWith("-") || weightCategory.startsWith("+"))) {
            val suggested = TaekwondoCategories.suggestWeightCategory(ageCategory, w)
            if (suggested.isNotBlank()) {
                weightCategory = suggested
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = PrimaryBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🥋", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Анкета спортсмена Taekwondo WT",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Данные для аттестаций и турниров",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                        }
                    }
                }

                // Scrollable content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Photo in WT Uniform Section
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🥋 Фото спортсмена в форме (Добок WT)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF1E293B)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            val beltColor = getBeltColorRaw(belt)
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, beltColor, CircleShape)
                                    .background(Color(0xFF0F172A)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (avatarUri.isNotBlank()) {
                                    AsyncImage(
                                        model = avatarUri,
                                        contentDescription = "Фото в форме",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.SportsMartialArts,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            "Taekwondo WT",
                                            fontSize = 8.sp,
                                            color = Color(0xFFFFD700),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (avatarUri.isBlank()) "Загрузить фото в добок 📸" else "Изменить фото 📸", fontSize = 12.sp)
                                }

                                if (avatarUri.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { avatarUri = "" },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить фото", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Рекомендуется фото в белом кимоно / добок с поясом",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    // 2. Personal Info & Anthropometrics
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "👤 Основные данные ребенка",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF0F172A)
                            )

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("ФИО спортсмена *") },
                                placeholder = { Text("Алихан Асанбеков") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = birthDate,
                                    onValueChange = { birthDate = it },
                                    label = { Text("Дата рождения *") },
                                    placeholder = { Text("15.06.2014") },
                                    leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null, tint = PrimaryBlue) },
                                    modifier = Modifier.weight(1.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                OutlinedTextField(
                                    value = ageText,
                                    onValueChange = { ageText = it },
                                    label = { Text("Возраст (лет)") },
                                    placeholder = { Text("11") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.9f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = heightText,
                                    onValueChange = { heightText = it },
                                    label = { Text("Рост (см) 📏") },
                                    placeholder = { Text("142") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    leadingIcon = { Icon(Icons.Default.Height, contentDescription = null, tint = PrimaryBlue) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                OutlinedTextField(
                                    value = weightText,
                                    onValueChange = { weightText = it },
                                    label = { Text("Вес (кг) ⚖️") },
                                    placeholder = { Text("36.5") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    leadingIcon = { Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = PrimaryBlue) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    // 3. Taekwondo Belt & Gup Selection
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🥋 Пояс и Кып (Разряд WT)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0F172A)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = getBeltColorRaw(belt).copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, getBeltColorRaw(belt))
                                ) {
                                    Text(
                                        text = "$belt • $rank",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color(0xFF0F172A),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text("Выберите текущую ступень:", fontSize = 11.sp, color = Color(0xFF64748B))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(TaekwondoCategories.BELTS_AND_GUPS) { item ->
                                    val (bName, gName) = item
                                    val isSelected = belt == bName
                                    val bColor = getBeltColorRaw(bName)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) bColor.copy(alpha = 0.25f) else Color(0xFFF1F5F9),
                                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) bColor else Color(0xFFE2E8F0)),
                                        modifier = Modifier.clickable {
                                            belt = bName
                                            rank = gName
                                        }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = bName,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color(0xFF0F172A) else Color(0xFF475569)
                                            )
                                            Text(
                                                text = gName,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Age and Weight Category
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "🏆 Соревновательные категории WT",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF0F172A)
                            )

                            Text("Возрастная категория (дети, кадеты, юниоры):", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(TaekwondoCategories.AGE_CATEGORIES) { cat ->
                                    val isSelected = ageCategory == cat
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { 
                                            ageCategory = cat
                                            val w = weightText.toDoubleOrNull() ?: 0.0
                                            val sug = TaekwondoCategories.suggestWeightCategory(cat, w)
                                            if (sug.isNotBlank()) weightCategory = sug
                                        },
                                        label = { Text(cat, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PrimaryBlue.copy(alpha = 0.15f),
                                            selectedLabelColor = PrimaryBlue
                                        )
                                    )
                                }
                            }

                            Text("Весовая категория (${ageCategory}):", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)

                            val categoryWeights = TaekwondoCategories.WEIGHT_CATEGORIES_BY_AGE[ageCategory] ?: emptyList()
                            if (categoryWeights.isNotEmpty()) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(categoryWeights) { wCat ->
                                        val isSelected = weightCategory == wCat
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) PrimaryBlue else Color(0xFFF1F5F9),
                                            border = BorderStroke(1.dp, if (isSelected) PrimaryBlue else Color(0xFFE2E8F0)),
                                            modifier = Modifier.clickable { weightCategory = wCat }
                                        ) {
                                            Text(
                                                text = wCat,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) Color.White else Color(0xFF334155),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = weightCategory,
                                onValueChange = { weightCategory = it },
                                label = { Text("Уточнение весовой категории") },
                                placeholder = { Text("например: -37 кг или до 28 кг") },
                                leadingIcon = { Icon(Icons.Default.SportsMma, contentDescription = null, tint = PrimaryBlue) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // 5. Contacts & Medical Notes
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "📞 Контакты и здоровье",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF0F172A)
                            )

                            OutlinedTextField(
                                value = parentPhone,
                                onValueChange = { parentPhone = it },
                                label = { Text("Основной телефон родителя *") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = PrimaryBlue) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = secondaryPhone,
                                onValueChange = { secondaryPhone = it },
                                label = { Text("Дополнительный номер / WhatsApp") },
                                leadingIcon = { Icon(Icons.Default.ContactPhone, contentDescription = null, tint = PrimaryBlue) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = injuries,
                                onValueChange = { injuries = it },
                                label = { Text("Медицинские ограничения / травмы") },
                                placeholder = { Text("Нет или указать особенности") },
                                leadingIcon = { Icon(Icons.Default.MedicalServices, contentDescription = null, tint = PrimaryBlue) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }

                // Footer Actions
                Surface(
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Отмена", color = Color(0xFF64748B))
                        }

                        Button(
                            onClick = {
                                val parsedAge = ageText.toIntOrNull() ?: student.age
                                val parsedHeight = heightText.toDoubleOrNull() ?: student.heightCm
                                val parsedWeight = weightText.toDoubleOrNull() ?: student.weightKg

                                viewModel.addOrUpdateStudent(
                                    student.copy(
                                        name = name.trim().ifBlank { student.name },
                                        age = parsedAge,
                                        birthDate = birthDate.trim(),
                                        heightCm = parsedHeight,
                                        weightKg = parsedWeight,
                                        belt = belt,
                                        rank = rank,
                                        ageCategory = ageCategory.trim(),
                                        weightCategory = weightCategory.trim(),
                                        avatarUri = avatarUri,
                                        parentPhone = parentPhone.trim(),
                                        secondaryPhone = secondaryPhone.trim(),
                                        injuries = injuries.trim()
                                    )
                                )
                                Toast.makeText(context, "Данные спортсмена успешно сохранены! 🥋", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Text("Сохранить 🥋", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentDigitalPassDialog(
    student: StudentEntity,
    headCoachName: String,
    contactPhone: String = "",
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0F172A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🥋 YMYT CLUB TAEKWONDO WT",
                            color = Color(0xFFFFD700),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "ЭЛЕКТРОННЫЙ ПАСПОРТ СПОРТСМЕНА",
                            color = Color(0xFF94A3B8),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        val beltColor = getBeltColorRaw(student.belt)
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .border(3.dp, beltColor, CircleShape)
                        ) {
                            StudentAvatarImage(student = student, modifier = Modifier.fillMaxSize())
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = student.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = beltColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, beltColor)
                        ) {
                            Text(
                                text = "Пояс: ${student.belt} • ${getTaekwondoRank(student.belt, student.rank)}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Athletic Specs Grid
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.07f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("🎂 Д/Р (Возраст):", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    Text(
                                        if (student.birthDate.isNotBlank()) "${student.birthDate} (${student.age} л.)" else "${student.age} лет",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("📏 Рост / ⚖️ Вес:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    val hStr = if (student.heightCm > 0.0) "${student.heightCm.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }} см" else "не указан"
                                    val wStr = if (student.weightKg > 0.0) "${student.weightKg.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }} кг" else "не указан"
                                    Text(
                                        "$hStr • $wStr",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (student.ageCategory.isNotBlank()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("🥋 Категория:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                        Text(
                                            student.ageCategory,
                                            color = Color(0xFF38BDF8),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (student.weightCategory.isNotBlank()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("🥊 Вес. категория:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                        Text(
                                            student.weightCategory,
                                            color = Color(0xFFFFD700),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.05f)
                        ) {
                            Text(
                                text = "ID: WT-YMYT-${student.id.toString().padStart(4, '0')} • Сабомним: $headCoachName",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Закрыть")
                }
            }
        }
    }
}

@Composable
fun ParentAbsenceNoteDialog(
    student: StudentEntity,
    onDismiss: () -> Unit,
    viewModel: AppViewModel
) {
    var reason by remember { mutableStateOf("По болезни") }
    var notes by remember { mutableStateOf("") }
    val reasons = listOf("По болезни", "Семейные обстоятельства", "Школа / экзамены", "Другое")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Уведомление о пропуске 📋", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Выберите причину отсутствия:", fontSize = 13.sp, color = Color.Gray)
                reasons.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { reason = r },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = reason == r, onClick = { reason = r })
                        Text(r, fontSize = 13.sp)
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Комментарий для тренера") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val today = sdf.format(Date())
                    viewModel.sendAbsenceNotice(student, today, reason, notes)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Отправить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
fun BeltExamSyllabusDialog(
    initialBelt: String = "Белый",
    student: StudentEntity? = null,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Требования на следующий пояс 🥋", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Текущий пояс: $initialBelt", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                Text("📌 Нормативы аттестации WT:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("1. Пхумсе (соответствующее гыпу)\n2. Базовые блоки и стойки (Ап-куби, Двит-куби)\n3. Ударная техника ног: Ап-чаги, Дольо-чаги, Йоп-чаги, Твид-чаги\n4. Степ и работа на лапах\n5. Спарринг (Кёруги) в защитной экипировке\n6. ОФП: отжимания (30 раз), пресс (40 раз), растяжка шпагат", fontSize = 13.sp, lineHeight = 19.sp)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                Text("Понятно")
            }
        }
    )
}

@Composable
fun CoachContactDialog(
    headCoachName: String,
    contactPhone: String = YmytClubInfo.TRIAL_BOOKING_PHONE,
    clubAddress: String = YmytClubInfo.CLUB_ADDRESS_TOKMOK,
    studentName: String = "",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val displayPhone = contactPhone.ifBlank { YmytClubInfo.TRIAL_BOOKING_PHONE }
    val displayAddress = clubAddress.ifBlank { YmytClubInfo.CLUB_ADDRESS_TOKMOK }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Связаться с тренером 💬", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Сабомним: $headCoachName", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Телефон / запись: $displayPhone", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Адрес зала (Токмок): $displayAddress", fontSize = 13.sp, color = Color.Gray)
                Text("Вы можете написать тренеру в WhatsApp, позвонить или открыть адрес зала на карте.", fontSize = 12.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { dialPhone(context, displayPhone) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Позвонить 📞", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            try {
                                val phone = displayPhone.replace("+", "").replace(" ", "").replace("-", "")
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$phone"))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "WhatsApp не найден", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("WhatsApp 💬", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { openAddressInMaps(context, displayAddress) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("📍 Открыть зал на карте", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть") }
        }
    )
}

@Composable
fun ParentNotificationsComponent(
    notificationsList: List<NotificationEntity>,
    onMarkAsRead: (Int) -> Unit,
    onMarkAllAsRead: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Уведомления 🔔",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )
            if (notificationsList.isNotEmpty()) {
                TextButton(onClick = onMarkAllAsRead) {
                    Text("Прочитать все", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (notificationsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Нет новых уведомлений", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            notificationsList.forEach { notif ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (!notif.isRead) Color(0xFFEFF6FF) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onMarkAsRead(notif.id) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = notif.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = notif.content,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = notif.date,
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrainingScheduleComponent(
    scheduleList: List<ScheduleSlotEntity>,
    clubAddress: String = YmytClubInfo.CLUB_ADDRESS_TOKMOK,
    contactPhone: String = YmytClubInfo.TRIAL_BOOKING_PHONE,
    tuitionFee: Int = YmytClubInfo.MONTHLY_FEE_SOM
) {
    DojoScheduleAndPricingHub(
        scheduleList = scheduleList,
        clubAddress = clubAddress,
        contactPhone = contactPhone,
        tuitionFee = tuitionFee
    )
}

@Composable
fun HomeworkTabSubView(
    student: StudentEntity,
    viewModel: AppViewModel
) {
    var homeworkText by remember { mutableStateOf("") }
    var task1Done by remember { mutableStateOf(false) }
    var task2Done by remember { mutableStateOf(false) }
    var task3Done by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val submissions: List<HomeworkSubmissionEntity> by viewModel.getSubmissionsForStudent(student.id)
        .collectAsStateWithLifecycle(initialValue = emptyList<HomeworkSubmissionEntity>())
    val todayDate = remember { AppViewModel.getTodayDateString() }
    val todaySubmission = submissions.firstOrNull { it.date == todayDate }

    LaunchedEffect(todaySubmission) {
        if (todaySubmission != null) {
            task1Done = todaySubmission.task1Completed
            task2Done = todaySubmission.task2Completed
            task3Done = todaySubmission.task3Completed
            if (homeworkText.isEmpty() && todaySubmission.notes.isNotEmpty()) {
                homeworkText = todaySubmission.notes
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Status Card for Parents
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (todaySubmission != null) Color(0xFFF0FDF4) else Color(0xFFFFFBEB)
            ),
            border = BorderStroke(
                1.5.dp,
                if (todaySubmission != null) Color(0xFF22C55E) else Color(0xFFF59E0B)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (todaySubmission != null) "✅" else "⏳",
                    fontSize = 28.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = if (todaySubmission != null) "Задание на сегодня ВЫПОЛНЕНО!" else "Задание на сегодня ОЖИДАЕТСЯ",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = if (todaySubmission != null) Color(0xFF15803D) else Color(0xFFB45309)
                    )
                    Text(
                        text = if (todaySubmission != null) 
                            "Ребенок отправил отчет (${if (todaySubmission.task1Completed && todaySubmission.task2Completed && todaySubmission.task3Completed) "100% выполнено" else "частично"}). Родитель уведомлен!" 
                            else "Отметьте упражнения или попросите ребенка войти в детский режим!",
                        fontSize = 12.sp,
                        color = if (todaySubmission != null) Color(0xFF166534) else Color(0xFF92400E)
                    )
                }
            }
        }

        // Assignment Details Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Домашнее задание WT 🥋",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = PrimaryBlue
                    )
                    Surface(
                        color = PrimaryBlue.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = todayDate,
                            color = PrimaryBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { task1Done = !task1Done }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = task1Done, onCheckedChange = { task1Done = it })
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "1. ОФП/СФП: 50 отжиманий, 50 приседаний, планка 2 мин",
                        fontSize = 13.sp,
                        fontWeight = if (task1Done) FontWeight.Bold else FontWeight.Normal,
                        color = if (task1Done) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { task2Done = !task2Done }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = task2Done, onCheckedChange = { task2Done = it })
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "2. Базовая техника: Ап-чаги, Долио-чаги + Пхумсэ (30 мин)",
                        fontSize = 13.sp,
                        fontWeight = if (task2Done) FontWeight.Bold else FontWeight.Normal,
                        color = if (task2Done) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { task3Done = !task3Done }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = task3Done, onCheckedChange = { task3Done = it })
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "3. Растяжка: шпагаты + бабочка + корейские термины",
                        fontSize = 13.sp,
                        fontWeight = if (task3Done) FontWeight.Bold else FontWeight.Normal,
                        color = if (task3Done) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        OutlinedTextField(
            value = homeworkText,
            onValueChange = { homeworkText = it },
            label = { Text("Комментарий родителя или ученика тренеру") },
            placeholder = { Text("Например: 'Все упражнения сделаны под присмотром, растяжка отличная!'") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                viewModel.submitHomework(
                    studentId = student.id,
                    variant = "Домашнее задание",
                    task1 = task1Done,
                    task2 = task2Done,
                    task3 = task3Done,
                    notes = homeworkText,
                    date = todayDate
                )
                Toast.makeText(context, "Отчет отправлен! Родитель и тренер оповещены ✅", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Подтвердить и отправить отчет ✅", fontWeight = FontWeight.Bold)
        }

        // History of past submissions
        if (submissions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("История домашних заданий 📜", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryBlue)
            for (sub in submissions.take(7)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(sub.date, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val doneCount = (if (sub.task1Completed) 1 else 0) + (if (sub.task2Completed) 1 else 0) + (if (sub.task3Completed) 1 else 0)
                            Text("Выполнено задач: $doneCount/3", fontSize = 11.5.sp, color = Color.Gray)
                            if (sub.notes.isNotBlank()) {
                                Text("\"${sub.notes}\"", fontSize = 11.sp, color = Color(0xFF334155))
                            }
                        }
                        Surface(
                            color = if (sub.task1Completed && sub.task2Completed && sub.task3Completed) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (sub.task1Completed && sub.task2Completed && sub.task3Completed) "100% ✔" else "Частично",
                                color = if (sub.task1Completed && sub.task2Completed && sub.task3Completed) Color(0xFF166534) else Color(0xFFB45309),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
