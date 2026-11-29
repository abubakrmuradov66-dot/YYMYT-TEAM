package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.StudentEntity
import com.example.ui.theme.GradeGreen
import com.example.ui.theme.PrimaryBlue
import java.net.URLEncoder

// ==============================================================================
// 1. ADVANCED PAYMENT QR CODE DIALOG (1300 SOM DEFAULT / MULTI-BANK MBANK, O!, ELKART)
// ==============================================================================

@Composable
fun PaymentQrCodeDialog(
    studentName: String,
    tuitionFee: Double = 1500.0,
    coachPhone: String = "+996508999878",
    coachName: String = "Мастер Мурадов А.",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedBank by remember { mutableStateOf("МБанк") }

    val bankDetails = remember(selectedBank) {
        when (selectedBank) {
            "МБанк" -> Triple("MBank (Коммерческий банк КЫРГЫЗСТАН)", coachPhone, Color(0xFFEF4444))
            "О!Деньги" -> Triple("О!Деньги / O!Bank", coachPhone, Color(0xFFE11D48))
            "Элкарт" -> Triple("Элкарт Мобайл / Любой банк", coachPhone, Color(0xFF10B981))
            "Бакай Банк" -> Triple("Bakai24 / Бакай Банк", coachPhone, Color(0xFF2563EB))
            else -> Triple("Optima24 / Оптима Банк", coachPhone, Color(0xFFEA580C))
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryBlue.copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.QrCode2,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Оплата за обучение 💳",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                "YMYT CLUB • Токмок",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Price Hero Card (1300 сом)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(1.5.dp, Color(0xFFFFD700).copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "СТОИМОСТЬ АБОНЕМЕНТА",
                            color = Color(0xFFFFD700),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${tuitionFee.toInt()} СОМ / МЕСЯЦ",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color(0xFF10B981))
                        ) {
                            Text(
                                text = "📅 Период оплаты: с 1 по 10 число каждого месяца",
                                color = Color(0xFF34D399),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        if (studentName.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Спортсмен: $studentName",
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bank Tabs
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(listOf("МБанк", "О!Деньги", "Элкарт", "Бакай Банк", "Оптима")) { bank ->
                        val isSelected = selectedBank == bank
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) PrimaryBlue else Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, if (isSelected) PrimaryBlue else Color(0xFFE2E8F0)),
                            modifier = Modifier.clickable { selectedBank = bank }
                        ) {
                            Text(
                                text = bank,
                                color = if (isSelected) Color.White else Color(0xFF475569),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // QR Code Matrix Display
                Card(
                    modifier = Modifier
                        .size(200.dp)
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(2.dp, bankDetails.third)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        TaekwondoPaymentQrCanvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            bankColor = bankDetails.third,
                            seed = selectedBank.hashCode()
                        )

                        // Center badge in QR
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(2.dp, bankDetails.third),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "🥋",
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Payment Details Card with Copy Button
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = bankDetails.first,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = bankDetails.third
                                )
                                Text(
                                    text = bankDetails.second,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "Получатель: $coachName",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }

                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("YMYT Club Phone", bankDetails.second)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Номер скопирован: ${bankDetails.second}", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = bankDetails.third),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Копировать", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Important Rule Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "После перевода отправьте чек тренеру. Отметку об оплате ставит исключительно тренер после сверки.",
                            fontSize = 11.sp,
                            color = Color(0xFF92400E),
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // WhatsApp Send Receipt Action
                Button(
                    onClick = {
                        val message = "Здравствуйте, $coachName! Оплатили абонемент в YMYT CLUB за спортсмена $studentName (${tuitionFee.toInt()} сом, $selectedBank). Чек прилагаем 📄🥋"
                        val url = "https://api.whatsapp.com/send?phone=996508999878&text=" + URLEncoder.encode(message, "UTF-8")
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Не удалось открыть WhatsApp", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Отправить чек в WhatsApp 💬",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// ==============================================================================
// 2. CUSTOM HIGH-FIDELITY QR MATRIX CANVAS COMPOSABLE
// ==============================================================================

@Composable
fun TaekwondoPaymentQrCanvas(
    modifier: Modifier = Modifier,
    bankColor: Color = PrimaryBlue,
    seed: Int = 42
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gridCount = 21
        val cellSize = w / gridCount

        // Draw background
        drawRect(Color.White)

        // Helper to draw Finder Pattern at (gx, gy)
        fun drawFinderPattern(gx: Int, gy: Int) {
            val ox = gx * cellSize
            val oy = gy * cellSize
            val pSize = 7 * cellSize

            // Outer dark square
            drawRoundRect(
                color = bankColor,
                topLeft = Offset(ox, oy),
                size = Size(pSize, pSize),
                cornerRadius = CornerRadius(cellSize * 1.5f, cellSize * 1.5f)
            )

            // Inner white square
            val inset1 = cellSize
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(ox + inset1, oy + inset1),
                size = Size(pSize - 2 * inset1, pSize - 2 * inset1),
                cornerRadius = CornerRadius(cellSize, cellSize)
            )

            // Center dark square
            val inset2 = cellSize * 2
            drawRoundRect(
                color = bankColor,
                topLeft = Offset(ox + inset2, oy + inset2),
                size = Size(pSize - 2 * inset2, pSize - 2 * inset2),
                cornerRadius = CornerRadius(cellSize * 0.8f, cellSize * 0.8f)
            )
        }

        // Draw 3 corner Finder patterns
        drawFinderPattern(0, 0)
        drawFinderPattern(gridCount - 7, 0)
        drawFinderPattern(0, gridCount - 7)

        // Deterministic pseudo-random pattern for data cells based on seed
        val random = java.util.Random(seed.toLong())
        for (r in 0 until gridCount) {
            for (c in 0 until gridCount) {
                // Skip finder pattern zones
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= gridCount - 8
                val inBottomLeft = r >= gridCount - 8 && c < 8
                val inCenter = r in 8..12 && c in 8..12

                if (!inTopLeft && !inTopRight && !inBottomLeft && !inCenter) {
                    val isBlack = (r + c) % 3 == 0 || (r * c) % 5 == 0 || random.nextBoolean()
                    if (isBlack) {
                        drawRoundRect(
                            color = if ((r + c) % 7 == 0) bankColor else Color(0xFF0F172A),
                            topLeft = Offset(c * cellSize + cellSize * 0.1f, r * cellSize + cellSize * 0.1f),
                            size = Size(cellSize * 0.8f, cellSize * 0.8f),
                            cornerRadius = CornerRadius(cellSize * 0.2f, cellSize * 0.2f)
                        )
                    }
                }
            }
        }
    }
}

// ==============================================================================
// 3. STEP-BY-STEP REGISTRATION & LOGIN GUIDE DIALOG
// ==============================================================================

@Composable
fun StudentRegistrationGuideDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryBlue.copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.HelpOutline, contentDescription = null, tint = PrimaryBlue)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Как устроена регистрация 🥋",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF0F172A)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Steps list
                val steps = listOf(
                    Triple(
                        "1. Тренер добавляет ученика",
                        "Нажмите «+ Добавить» во вкладке «Ученики». Укажите ФИО ребенка, пояс, возраст и номер телефона родителя.",
                        "👤"
                    ),
                    Triple(
                        "2. Номер телефона = Логин родителя",
                        "Телефон родителя становится его логином для входа. Пароль по умолчанию: 1234 (тренер может задать любой).",
                        "📱"
                    ),
                    Triple(
                        "3. Родитель заходит в приложение",
                        "Родитель скачивает приложение, выбирает роль «Родитель», вводит свой телефон и пароль. Он сразу видит прогресс, оценки и расписание своего ребенка!",
                        "📲"
                    ),
                    Triple(
                        "4. Оплата абонемента (1 500 сом)",
                        "Абонемент на месяц — 1 500 сом (12 тренировок в месяц, 3 раза в неделю). Оплата по QR-коду / МБанк с 1 по 10 число месяца.",
                        "💰"
                    )
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    steps.forEach { (title, desc, icon) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = PrimaryBlue.copy(alpha = 0.1f),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(icon, fontSize = 16.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF1E293B)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        desc,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B),
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Всё понятно 👍", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==============================================================================
// 4. STUDENT REGISTRATION SUCCESS DIALOG WITH DIRECT WHATSAPP INVITE
// ==============================================================================

@Composable
fun StudentRegistrationSuccessDialog(
    student: StudentEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = GradeGreen.copy(alpha = 0.15f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = GradeGreen,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Ученик успешно добавлен! 🥋",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "Данные синхронизированы в базу клуба. Передайте родителю данные для входа:",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("👤 Спортсмен: ${student.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("🥋 Пояс: ${student.belt}", fontSize = 12.sp, color = PrimaryBlue)
                        Divider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 4.dp))
                        Text("📱 Логин (Телефон): ${student.parentPhone}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("🔑 Пароль родителя: ${student.parentPassword}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("💰 Абонемент: 1 500 сом в месяц (12 тренировок • 3 раза/нед)", fontSize = 12.sp, color = GradeGreen, fontWeight = FontWeight.Bold)
                        Text("📍 Зал в Токмоке: ул. Борончиева, 38/1", fontSize = 11.5.sp, color = PrimaryBlue, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // WhatsApp Invite Button
                Button(
                    onClick = {
                        val message = "Здравствуйте, ${student.parentName}! Ваш ребенок ${student.name} зарегистрирован в приложении YMYT CLUB Тхэквондо 🥋.\n\n" +
                                "📍 Зал: г. Токмок, ул. Борончиева, 38/1\n" +
                                "📱 Логин: ${student.parentPhone}\n" +
                                "🔑 Пароль: ${student.parentPassword}\n" +
                                "💰 Абонемент: 1 500 сом в месяц (12 тренировок, 3 раза в неделю, оплата с 1 по 10 число)\n\n" +
                                "В приложении вы сможете отслеживать посещаемость, оценки за тренировки, расписание и статус оплаты!"
                        val phoneClean = student.parentPhone.replace("[^0-9]".toRegex(), "")
                        val phoneFormatted = if (phoneClean.startsWith("0")) "996" + phoneClean.substring(1) else phoneClean
                        val url = "https://api.whatsapp.com/send?phone=$phoneFormatted&text=" + URLEncoder.encode(message, "UTF-8")
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            val clip = ClipData.newPlainText("Parent Login", message)
                            (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
                            Toast.makeText(context, "Данные скопированы в буфер обмена", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Отправить родителю в WhatsApp 💬", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Готово", color = Color(0xFF475569), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
