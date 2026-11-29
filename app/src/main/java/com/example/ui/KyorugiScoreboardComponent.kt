package com.example.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

@Composable
fun KyorugiScoreboardDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars),
            color = Color(0xFF090D16)
        ) {
            KyorugiScoreboardContent(onClose = onDismiss)
        }
    }
}

@Composable
fun KyorugiScoreboardContent(onClose: (() -> Unit)? = null) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }

    fun vibrateShort() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(35)
            }
        } catch (_: Exception) {}
    }

    fun vibrateLong() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(120)
            }
        } catch (_: Exception) {}
    }

    // Match States
    var bluePoints by remember { mutableIntStateOf(0) }
    var redPoints by remember { mutableIntStateOf(0) }
    var blueGamjeom by remember { mutableIntStateOf(0) }
    var redGamjeom by remember { mutableIntStateOf(0) }
    var blueRoundsWon by remember { mutableIntStateOf(0) }
    var redRoundsWon by remember { mutableIntStateOf(0) }

    var currentRound by remember { mutableIntStateOf(1) }
    var roundDurationSeconds by remember { mutableIntStateOf(90) }
    var timeRemainingSeconds by remember { mutableIntStateOf(90) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var isRestBreak by remember { mutableStateOf(false) }

    var blueFighterName by remember { mutableStateOf("Чон (Синий)") }
    var redFighterName by remember { mutableStateOf("Хон (Красный)") }

    var winnerMessage by remember { mutableStateOf<String?>(null) }
    var showConfigDialog by remember { mutableStateOf(false) }
    var isVoiceEnabled by remember { mutableStateOf(true) }

    // Timer loop with audio triggers
    LaunchedEffect(isTimerRunning, timeRemainingSeconds, isRestBreak) {
        if (isTimerRunning && timeRemainingSeconds > 0) {
            if (timeRemainingSeconds in 1..3) {
                TaekwondoAudioService.playCountdownTick()
            }
            delay(1000L)
            timeRemainingSeconds -= 1
            if (timeRemainingSeconds == 0) {
                vibrateLong()
                TaekwondoAudioService.playRoundEnd()
                isTimerRunning = false
                if (isRestBreak) {
                    isRestBreak = false
                    if (currentRound < 3) {
                        currentRound += 1
                        timeRemainingSeconds = roundDurationSeconds
                        TaekwondoAudioService.speakRussian("Раунд $currentRound. Приготовиться!")
                    }
                } else {
                    // Check round winner (WT Best of 3 System)
                    if (bluePoints > redPoints) {
                        blueRoundsWon += 1
                    } else if (redPoints > bluePoints) {
                        redRoundsWon += 1
                    }

                    if (blueRoundsWon >= 2) {
                        winnerMessage = "🏆 ПОБЕДА СИНЕГО (ЧОН / 靑)!"
                        TaekwondoAudioService.speakKorean("청 승!") // Chung Seung!
                    } else if (redRoundsWon >= 2) {
                        winnerMessage = "🏆 ПОБЕДА КРАСНОГО (ХОН / 紅)!"
                        TaekwondoAudioService.speakKorean("홍 승!") // Hong Seung!
                    } else if (currentRound >= 3) {
                        if (bluePoints > redPoints) {
                            winnerMessage = "🏆 ПОБЕДА СИНЕГО ПО ОЧКАМ!"
                            TaekwondoAudioService.speakKorean("청 승!")
                        } else if (redPoints > bluePoints) {
                            winnerMessage = "🏆 ПОБЕДА КРАСНОГО ПО ОЧКАМ!"
                            TaekwondoAudioService.speakKorean("홍 승!")
                        } else {
                            winnerMessage = "🤝 НИЧЬЯ (УДАР ЗОЛОТОГО БАЛЛА)!"
                            TaekwondoAudioService.speakRussian("Ничья в раунде!")
                        }
                    } else {
                        // Enter rest break (30 sec)
                        isRestBreak = true
                        timeRemainingSeconds = 30
                        TaekwondoAudioService.speakKorean("휴식") // Hyusik (Rest)
                    }
                }
            }
        }
    }

    // Gam-jeom auto-win rule in WT (5 Gam-jeom in a round = match loss)
    LaunchedEffect(blueGamjeom, redGamjeom) {
        if (blueGamjeom >= 5) {
            vibrateLong()
            TaekwondoAudioService.playPenaltyGamjeom()
            winnerMessage = "🏆 ПОБЕДА КРАСНОГО (Дисквалификация синего за 5 Gam-jeom)!"
            isTimerRunning = false
        } else if (redGamjeom >= 5) {
            vibrateLong()
            TaekwondoAudioService.playPenaltyGamjeom()
            winnerMessage = "🏆 ПОБЕДА СИНЕГО (Дисквалификация красного за 5 Gam-jeom)!"
            isTimerRunning = false
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B1120), Color(0xFF070A12))
                )
            )
    ) {
        val maxHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ================= 1. HEADER BAR =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "WT KYORUGI 🥋",
                            color = Color(0xFFFFD700),
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Табло Спарринга",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            isVoiceEnabled = !isVoiceEnabled
                            TaekwondoAudioService.isVoiceAnnouncementsEnabled = isVoiceEnabled
                            vibrateShort()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isVoiceEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Озвучка",
                            tint = if (isVoiceEnabled) Color(0xFF60A5FA) else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { showConfigDialog = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки матча", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    if (onClose != null) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // ================= 2. MATCH STATUS & DIGITAL TIMER =================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF1F2937))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Rounds indicators row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Blue Rounds Won
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            (1..2).forEach { r ->
                                Box(
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (blueRoundsWon >= r) Color(0xFF2563EB) else Color(0xFF1E293B))
                                        .border(1.dp, if (blueRoundsWon >= r) Color(0xFF93C5FD) else Color(0xFF475569), CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "ЧОН R:$blueRoundsWon",
                                color = Color(0xFF93C5FD),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        // Round Title Badge
                        Surface(
                            color = if (isRestBreak) Color(0xFFD97706) else Color(0xFF2563EB),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (isRestBreak) "ПЕРЕРЫВ (휴식)" else "РАУНД $currentRound / 3",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        // Red Rounds Won
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ХОН R:$redRoundsWon ",
                                color = Color(0xFFFCA5A5),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            (1..2).forEach { r ->
                                Box(
                                    modifier = Modifier
                                        .padding(start = 4.dp)
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (redRoundsWon >= r) Color(0xFFDC2626) else Color(0xFF1E293B))
                                        .border(1.dp, if (redRoundsWon >= r) Color(0xFFFCA5A5) else Color(0xFF475569), CircleShape)
                                )
                            }
                        }
                    }

                    // Main Big Digital Timer Display
                    val minutes = timeRemainingSeconds / 60
                    val seconds = timeRemainingSeconds % 60
                    val timerColor = when {
                        isRestBreak -> Color(0xFFFBBF24)
                        timeRemainingSeconds <= 10 -> Color(0xFFEF4444)
                        else -> Color.White
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format("%02d:%02d", minutes, seconds),
                            color = timerColor,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        )
                    }

                    // Timer Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                vibrateShort()
                                if (!isTimerRunning) {
                                    TaekwondoAudioService.playRoundStart()
                                } else {
                                    TaekwondoAudioService.playClickSound()
                                }
                                isTimerRunning = !isTimerRunning
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTimerRunning) Color(0xFFDC2626) else Color(0xFF16A34A)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.3f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isTimerRunning) "ПАУЗА" else "СТАРТ (시작)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                vibrateShort()
                                isTimerRunning = false
                                timeRemainingSeconds = roundDurationSeconds
                                isRestBreak = false
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFCBD5E1)),
                            border = BorderStroke(1.dp, Color(0xFF475569)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Раунд 🔄", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                vibrateLong()
                                isTimerRunning = false
                                bluePoints = 0
                                redPoints = 0
                                blueGamjeom = 0
                                redGamjeom = 0
                                blueRoundsWon = 0
                                redRoundsWon = 0
                                currentRound = 1
                                timeRemainingSeconds = roundDurationSeconds
                                isRestBreak = false
                                winnerMessage = null
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("Матч 0:0", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ================= 3. SPLIT SCREEN: BLUE (CHUNG) VS RED (HONG) SIDES =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // ================= BLUE CORNER (CHUNG) =================
                FighterCornerCard(
                    modifier = Modifier.weight(1f),
                    isBlue = true,
                    fighterName = blueFighterName,
                    points = bluePoints,
                    gamjeom = blueGamjeom,
                    onAddPoints = { pts ->
                        vibrateShort()
                        TaekwondoAudioService.playPointChung()
                        bluePoints = (bluePoints + pts).coerceAtLeast(0)
                    },
                    onAddGamjeom = {
                        vibrateShort()
                        TaekwondoAudioService.playPenaltyGamjeom()
                        blueGamjeom += 1
                        redPoints += 1 // In WT, opponent gets +1 point when gamjeom occurs
                    },
                    onRemoveGamjeom = {
                        if (blueGamjeom > 0) {
                            vibrateShort()
                            blueGamjeom -= 1
                            redPoints = (redPoints - 1).coerceAtLeast(0)
                        }
                    }
                )

                // ================= RED CORNER (HONG) =================
                FighterCornerCard(
                    modifier = Modifier.weight(1f),
                    isBlue = false,
                    fighterName = redFighterName,
                    points = redPoints,
                    gamjeom = redGamjeom,
                    onAddPoints = { pts ->
                        vibrateShort()
                        TaekwondoAudioService.playPointHong()
                        redPoints = (redPoints + pts).coerceAtLeast(0)
                    },
                    onAddGamjeom = {
                        vibrateShort()
                        TaekwondoAudioService.playPenaltyGamjeom()
                        redGamjeom += 1
                        bluePoints += 1 // In WT, opponent gets +1 point when gamjeom occurs
                    },
                    onRemoveGamjeom = {
                        if (redGamjeom > 0) {
                            vibrateShort()
                            redGamjeom -= 1
                            bluePoints = (bluePoints - 1).coerceAtLeast(0)
                        }
                    }
                )
            }

            // ================= 4. FOOTER WT RULES QUICK TIP =================
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                color = Color(0xFF111827),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(0.5.dp, Color(0xFF1F2937))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Очки WT: +1 Кулак • +2 Жилет • +3 Голова • +4/+5 Вертушка",
                        color = Color(0xFF94A3B8),
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "5 Гам-джом = 🔴 Поражение",
                        color = Color(0xFFF87171),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // WINNER ANNOUNCEMENT DIALOG
    if (winnerMessage != null) {
        AlertDialog(
            onDismissRequest = { winnerMessage = null },
            title = {
                Text(
                    text = "ИТОГИ ПОЕДИНКА 🥋",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF1565C0)
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = winnerMessage ?: "",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Счёт: Чон (Синий) $bluePoints : $redPoints Хон (Красный)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Выигранные раунды: $blueRoundsWon : $redRoundsWon",
                                fontSize = 13.sp,
                                color = Color(0xFF475569),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { winnerMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Продолжить", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // CONFIGURATION DIALOG
    if (showConfigDialog) {
        AlertDialog(
            onDismissRequest = { showConfigDialog = false },
            title = { Text("Параметры матча & Озвучки WT", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Длительность раунда:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(60 to "1:00", 90 to "1:30", 120 to "2:00").forEach { (secs, label) ->
                            FilterChip(
                                selected = roundDurationSeconds == secs,
                                onClick = {
                                    roundDurationSeconds = secs
                                    timeRemainingSeconds = secs
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = blueFighterName,
                        onValueChange = { blueFighterName = it },
                        label = { Text("Имя бойца Чон (Синий)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = redFighterName,
                        onValueChange = { redFighterName = it },
                        label = { Text("Имя бойца Хон (Красный)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Голос тренера и эффекты 🎙️:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                TaekwondoAudioService.playRoundStart()
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Text("🔔 Гонг + Старт", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                TaekwondoAudioService.speakRussian("Раунд один. Приготовиться к бою!")
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Text("🎙️ Диктор (RU)", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showConfigDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                ) {
                    Text("Применить", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun FighterCornerCard(
    modifier: Modifier,
    isBlue: Boolean,
    fighterName: String,
    points: Int,
    gamjeom: Int,
    onAddPoints: (Int) -> Unit,
    onAddGamjeom: () -> Unit,
    onRemoveGamjeom: () -> Unit
) {
    val cornerColor = if (isBlue) Color(0xFF1D4ED8) else Color(0xFFDC2626)
    val lightCornerColor = if (isBlue) Color(0xFF2563EB) else Color(0xFFEF4444)
    val bgCard = if (isBlue) Color(0xFF0C1D3B) else Color(0xFF2B0C0C)
    val cornerKorean = if (isBlue) "청 (CHUNG)" else "홍 (HONG)"

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = bgCard),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.dp, cornerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Name & Korean tag
            Surface(
                color = cornerColor,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = cornerKorean,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = fighterName,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ================= BIG SCORE DISPLAY (ALWAYS VISIBLE & TAP TO ADD) =================
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 90.dp, max = 120.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onAddPoints(1) },
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.5.dp, cornerColor.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = points.toString(),
                        color = Color.White,
                        fontSize = 50.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ================= GAM-JEOM (ШТРАФЫ) DISPLAY =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Гам-джом: $gamjeom/5",
                    color = if (gamjeom >= 4) Color(0xFFEF4444) else Color(0xFFFBBF24),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Surface(
                        color = Color(0xFFEF4444),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.clickable { onAddGamjeom() }
                    ) {
                        Text(
                            text = "+1 Штраф",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    if (gamjeom > 0) {
                        Surface(
                            color = Color(0xFF475569),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.clickable { onRemoveGamjeom() }
                        ) {
                            Text(
                                text = "-1",
                                color = Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ================= POINT BUTTONS GRID (WT SCORING) =================
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScoreButton(
                        modifier = Modifier.weight(1f),
                        text = "+1",
                        subtitle = "Кулак",
                        bg = lightCornerColor,
                        onClick = { onAddPoints(1) }
                    )
                    ScoreButton(
                        modifier = Modifier.weight(1f),
                        text = "+2",
                        subtitle = "Жилет",
                        bg = lightCornerColor,
                        onClick = { onAddPoints(2) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScoreButton(
                        modifier = Modifier.weight(1f),
                        text = "+3",
                        subtitle = "Голова",
                        bg = lightCornerColor,
                        onClick = { onAddPoints(3) }
                    )
                    ScoreButton(
                        modifier = Modifier.weight(1f),
                        text = "+4",
                        subtitle = "Верт.жилет",
                        bg = lightCornerColor,
                        onClick = { onAddPoints(4) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ScoreButton(
                        modifier = Modifier.weight(1.2f),
                        text = "+5",
                        subtitle = "Верт.голова",
                        bg = Color(0xFFD97706),
                        onClick = { onAddPoints(5) }
                    )
                    ScoreButton(
                        modifier = Modifier.weight(0.8f),
                        text = "-1",
                        subtitle = "Корр.",
                        bg = Color(0xFF475569),
                        onClick = { onAddPoints(-1) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreButton(
    modifier: Modifier,
    text: String,
    subtitle: String,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() },
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
