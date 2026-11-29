package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ScheduleSlotEntity

object YmytClubInfo {
    const val CLUB_ADDRESS_TOKMOK = "г. Токмок, ул. Борончиева, 38/1"
    const val CLUB_BRANCH_ISKRA = "с. Искра"
    const val TRIAL_BOOKING_PHONE = "+996 990 999 878"
    const val MONTHLY_FEE_SOM = 1500
    const val MONTHLY_SESSIONS_TEXT = "12 тренировок в месяц"
    const val WEEKLY_FREQUENCY_TEXT = "3 раза в неделю"
}

enum class CoachCellType {
    NONE,
    BAKR,
    BYEONGKWAN,
    BOTH,
    ABUBAKR
}

data class TokmokDaySchedule(
    val dayShort: String,
    val dayFull: String,
    val morning: CoachCellType,
    val evening1: CoachCellType,
    val evening2: CoachCellType
)

data class IskraDaySchedule(
    val dayShort: String,
    val dayFull: String,
    val time: String,
    val coach: CoachCellType
)

val TOKMOK_SCHEDULE = listOf(
    TokmokDaySchedule("Пн", "Понедельник", CoachCellType.BYEONGKWAN, CoachCellType.BYEONGKWAN, CoachCellType.BOTH),
    TokmokDaySchedule("Вт", "Вторник", CoachCellType.NONE, CoachCellType.BAKR, CoachCellType.BAKR),
    TokmokDaySchedule("Ср", "Среда", CoachCellType.BYEONGKWAN, CoachCellType.BYEONGKWAN, CoachCellType.BOTH),
    TokmokDaySchedule("Чт", "Четверг", CoachCellType.NONE, CoachCellType.BAKR, CoachCellType.BAKR),
    TokmokDaySchedule("Пт", "Пятница", CoachCellType.NONE, CoachCellType.BYEONGKWAN, CoachCellType.BOTH),
    TokmokDaySchedule("Сб", "Суббота", CoachCellType.BYEONGKWAN, CoachCellType.BAKR, CoachCellType.BAKR)
)

val ISKRA_SCHEDULE = listOf(
    IskraDaySchedule("Пн", "Понедельник", "16:30–18:00", CoachCellType.ABUBAKR),
    IskraDaySchedule("Ср", "Среда", "16:30–18:00", CoachCellType.ABUBAKR),
    IskraDaySchedule("Пт", "Пятница", "16:30–18:00", CoachCellType.ABUBAKR)
)

private val YmytNavy = Color(0xFF0F2147)
private val YmytBakrOrange = Color(0xFFB8520A)
private val YmytByeongkwanBlue = Color(0xFF1E4ED8)
private val YmytEmptyCell = Color(0xFFECE9E2)

@Composable
fun DojoScheduleAndPricingHub(
    scheduleList: List<ScheduleSlotEntity> = emptyList(),
    clubAddress: String = YmytClubInfo.CLUB_ADDRESS_TOKMOK,
    contactPhone: String = YmytClubInfo.TRIAL_BOOKING_PHONE,
    tuitionFee: Int = YmytClubInfo.MONTHLY_FEE_SOM,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedBranch by remember { mutableIntStateOf(0) } // 0: Токмок, 1: Искра, 2: Прайс-лист

    val displayAddress = clubAddress.ifBlank { YmytClubInfo.CLUB_ADDRESS_TOKMOK }
    val displayPhone = contactPhone.ifBlank { YmytClubInfo.TRIAL_BOOKING_PHONE }
    val displayFee = if (tuitionFee > 0) tuitionFee else YmytClubInfo.MONTHLY_FEE_SOM

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Address & Trial Booking Hero Banner
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = YmytNavy),
            border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dojo_address_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "YMYT TEAM • ТАЭКВОНДО WT",
                        color = Color(0xFFFBBF24),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "2 филиала",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Tokmok Hall Address
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = YmytBakrOrange,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Адрес зала",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Адрес зала (г. Токмок)",
                            color = Color(0xFF93C5FD),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = displayAddress,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Quick Map & Copy Address actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { openAddressInMaps(context, displayAddress) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("open_dojo_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = "Открыть на карте",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("На карте", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("YMYT Address", displayAddress))
                            Toast.makeText(context, "Адрес скопирован: $displayAddress", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("copy_dojo_address_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Скопировать адрес",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Скопировать", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Branch & Pricing Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                0 to "Токмок 🥋",
                1 to "Искра 📍",
                2 to "Прайс 💰"
            ).forEach { (idx, label) ->
                val selected = selectedBranch == idx
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) YmytNavy else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedBranch = idx }
                        .testTag("schedule_branch_tab_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 3. Branch Schedule or Pricing Content
        AnimatedContent(
            targetState = selectedBranch,
            label = "schedule_branch_content"
        ) { branch ->
            when (branch) {
                0 -> TokmokScheduleCard(address = displayAddress)
                1 -> IskraScheduleCard()
                else -> ClubPricingCard(monthlyFee = displayFee)
            }
        }

        // 4. Compact Price Strip (visible under schedules too)
        if (selectedBranch != 2) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, YmytBakrOrange.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedBranch = 2 }
                    .testTag("compact_pricing_strip")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Абонемент на месяц",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${YmytClubInfo.MONTHLY_SESSIONS_TEXT} • ${YmytClubInfo.WEEKLY_FREQUENCY_TEXT}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = YmytNavy
                    ) {
                        Text(
                            text = "${formatSom(displayFee)} сом",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 5. Dynamic Coach Schedule Overrides / Alerts (if any slot is cancelled or custom added)
        val cancelledOrExtra = remember(scheduleList) {
            scheduleList.filter { it.isCancelled }
        }
        if (cancelledOrExtra.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "⚠️ Изменения от тренера",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFFB91C1C)
                    )
                    cancelledOrExtra.forEach { slot ->
                        Text(
                            text = "• ${slot.dayOfWeek} (${slot.time}, ${slot.groupName}) — отменено${if (slot.cancelReason.isNotBlank()) ": ${slot.cancelReason}" else ""}",
                            fontSize = 12.sp,
                            color = Color(0xFF7F1D1D)
                        )
                    }
                }
            }
        }

        // 6. Trial Booking Footer Bar (+996 990 999 878)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = YmytBakrOrange),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trial_booking_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = "Запись на пробное занятие",
                        color = Color(0xFFFFEDD5),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = displayPhone,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { dialPhone(context, displayPhone) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = YmytNavy,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("call_trial_button")
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Позвонить", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Позвонить", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            openWhatsAppForTrial(context, displayPhone, displayAddress)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF16A34A),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("whatsapp_trial_button")
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TokmokScheduleCard(address: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tokmok_schedule_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = "Расписание тренировок в Токмоке",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "📍 $address",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = YmytBakrOrange
                )
            }

            // Column Headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.width(42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "День",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ScheduleTimeHeader(
                    title = "Утро",
                    time = "09:00–11:00",
                    modifier = Modifier.weight(1f)
                )
                ScheduleTimeHeader(
                    title = "Вечер 1",
                    time = "17:00–19:00",
                    modifier = Modifier.weight(1f)
                )
                ScheduleTimeHeader(
                    title = "Вечер 2",
                    time = "19:00–21:00",
                    modifier = Modifier.weight(1f)
                )
            }

            // Rows for Пн - Сб
            TOKMOK_SCHEDULE.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = YmytNavy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .width(42.dp)
                            .height(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = row.dayShort,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                    }

                    CoachScheduleCell(type = row.morning, modifier = Modifier.weight(1f))
                    CoachScheduleCell(type = row.evening1, modifier = Modifier.weight(1f))
                    CoachScheduleCell(type = row.evening2, modifier = Modifier.weight(1f))
                }
            }

            // Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = YmytBakrOrange, label = "Бакр")
                    LegendDot(color = YmytByeongkwanBlue, label = "Бёнкван")
                }
                Text(
                    text = "«—» тренировки нет",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun IskraScheduleCard() {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("iskra_schedule_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = "Расписание тренировок в Искре",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Филиал с. Искра • Тренер: Абубакр • 3 раза в неделю",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = YmytBakrOrange
                )
            }

            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.width(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "День",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = YmytNavy,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Тренировка • 16:30–18:00",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            ISKRA_SCHEDULE.forEach { item ->
                val cellColor = when (item.coach) {
                    CoachCellType.BYEONGKWAN -> YmytByeongkwanBlue
                    else -> YmytBakrOrange
                }
                val coachName = when (item.coach) {
                    CoachCellType.ABUBAKR -> "Абубакр"
                    CoachCellType.BAKR -> "Бакр"
                    CoachCellType.BYEONGKWAN -> "Бёнкван"
                    else -> "Абубакр"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = YmytNavy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .width(52.dp)
                            .height(58.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = item.dayShort,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Surface(
                        color = cellColor,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = coachName,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = item.time,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = YmytBakrOrange, label = "Абубакр")
            }
        }
    }
}

@Composable
private fun ClubPricingCard(monthlyFee: Int) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = YmytNavy),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("club_pricing_card")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "ПРАЙС-ЛИСТ • АБОНЕМЕНТ НА МЕСЯЦ",
                color = Color(0xFFFBBF24),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formatSom(monthlyFee),
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 44.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(
                        text = "сом",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "в месяц",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = YmytBakrOrange,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Text(
                    text = YmytClubInfo.MONTHLY_SESSIONS_TEXT,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = YmytByeongkwanBlue,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Repeat, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Text(
                    text = YmytClubInfo.WEEKLY_FREQUENCY_TEXT,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ScheduleTimeHeader(
    title: String,
    time: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = YmytNavy,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = time,
                color = Color(0xFFCBD5E1),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CoachScheduleCell(
    type: CoachCellType,
    modifier: Modifier = Modifier
) {
    when (type) {
        CoachCellType.NONE -> {
            Surface(
                color = YmytEmptyCell,
                shape = RoundedCornerShape(10.dp),
                modifier = modifier.height(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "—",
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
        CoachCellType.BAKR, CoachCellType.ABUBAKR -> {
            Surface(
                color = YmytBakrOrange,
                shape = RoundedCornerShape(10.dp),
                modifier = modifier.height(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (type == CoachCellType.ABUBAKR) "Абубакр" else "Бакр",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
        CoachCellType.BYEONGKWAN -> {
            Surface(
                color = YmytByeongkwanBlue,
                shape = RoundedCornerShape(10.dp),
                modifier = modifier.height(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Бёнкван",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        maxLines = 1
                    )
                }
            }
        }
        CoachCellType.BOTH -> {
            Row(
                modifier = modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(YmytBakrOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Бакр",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                        .background(YmytByeongkwanBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Бёнкван",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ClubScheduleAndAddressDialog(
    scheduleList: List<ScheduleSlotEntity> = emptyList(),
    clubAddress: String = YmytClubInfo.CLUB_ADDRESS_TOKMOK,
    contactPhone: String = YmytClubInfo.TRIAL_BOOKING_PHONE,
    tuitionFee: Int = YmytClubInfo.MONTHLY_FEE_SOM,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp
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
                        text = "Расписание и адрес зала 🥋",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_schedule_dialog_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    DojoScheduleAndPricingHub(
                        scheduleList = scheduleList,
                        clubAddress = clubAddress,
                        contactPhone = contactPhone,
                        tuitionFee = tuitionFee
                    )
                }
            }
        }
    }
}

private fun formatSom(amount: Int): String {
    val s = amount.toString()
    return if (s.length == 4) "${s.substring(0, 1)} ${s.substring(1)}" else s
}

fun openAddressInMaps(context: Context, address: String) {
    val query = Uri.encode(address)
    val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query"))
    try {
        context.startActivity(geoIntent)
    } catch (_: Exception) {
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=$query"))
        try {
            context.startActivity(webIntent)
        } catch (_: Exception) {
            Toast.makeText(context, "Карты не найдены: $address", Toast.LENGTH_SHORT).show()
        }
    }
}

fun dialPhone(context: Context, phone: String) {
    val clean = phone.replace(" ", "").replace("-", "")
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Телефон: $phone", Toast.LENGTH_SHORT).show()
    }
}

fun openWhatsAppForTrial(context: Context, phone: String, address: String) {
    val digits = phone.replace("[^0-9]".toRegex(), "")
    val message = "Здравствуйте! Хочу записаться на пробное занятие по таэквондо WT (YMYT TEAM, $address)."
    val url = "https://api.whatsapp.com/send?phone=$digits&text=" + java.net.URLEncoder.encode(message, "UTF-8")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: Exception) {
        Toast.makeText(context, "WhatsApp не установлен. Номер: $phone", Toast.LENGTH_SHORT).show()
    }
}
