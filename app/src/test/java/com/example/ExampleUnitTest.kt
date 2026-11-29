package com.example

import com.example.ui.CoachCellType
import com.example.ui.ISKRA_SCHEDULE
import com.example.ui.TOKMOK_SCHEDULE
import com.example.ui.YmytClubInfo
import com.example.util.CoachPasswordSecurity
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests verifying club schedule, pricing, dojo address, and coach password hashing.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun clubInfoAndPricing_areCorrect() {
    assertEquals("г. Токмок, ул. Борончиева, 38/1", YmytClubInfo.CLUB_ADDRESS_TOKMOK)
    assertEquals("+996 990 999 878", YmytClubInfo.TRIAL_BOOKING_PHONE)
    assertEquals(1500, YmytClubInfo.MONTHLY_FEE_SOM)
    assertEquals("12 тренировок в месяц", YmytClubInfo.MONTHLY_SESSIONS_TEXT)
    assertEquals("3 раза в неделю", YmytClubInfo.WEEKLY_FREQUENCY_TEXT)
  }

  @Test
  fun tokmokSchedule_matchesPoster() {
    assertEquals(6, TOKMOK_SCHEDULE.size)
    val mon = TOKMOK_SCHEDULE.first { it.dayShort == "Пн" }
    assertEquals(CoachCellType.BYEONGKWAN, mon.morning)
    assertEquals(CoachCellType.BYEONGKWAN, mon.evening1)
    assertEquals(CoachCellType.BOTH, mon.evening2)

    val tue = TOKMOK_SCHEDULE.first { it.dayShort == "Вт" }
    assertEquals(CoachCellType.NONE, tue.morning)
    assertEquals(CoachCellType.BAKR, tue.evening1)
    assertEquals(CoachCellType.BAKR, tue.evening2)

    val sat = TOKMOK_SCHEDULE.first { it.dayShort == "Сб" }
    assertEquals(CoachCellType.BYEONGKWAN, sat.morning)
    assertEquals(CoachCellType.BAKR, sat.evening1)
    assertEquals(CoachCellType.BAKR, sat.evening2)
  }

  @Test
  fun iskraSchedule_matchesAbubakrOnly() {
    assertEquals(3, ISKRA_SCHEDULE.size)
    assertEquals("Пн", ISKRA_SCHEDULE[0].dayShort)
    assertEquals(CoachCellType.ABUBAKR, ISKRA_SCHEDULE[0].coach)
    assertEquals("16:30–18:00", ISKRA_SCHEDULE[0].time)

    assertEquals("Ср", ISKRA_SCHEDULE[1].dayShort)
    assertEquals(CoachCellType.ABUBAKR, ISKRA_SCHEDULE[1].coach)
    assertEquals("16:30–18:00", ISKRA_SCHEDULE[1].time)

    assertEquals("Пт", ISKRA_SCHEDULE[2].dayShort)
    assertEquals(CoachCellType.ABUBAKR, ISKRA_SCHEDULE[2].coach)
    assertEquals("16:30–18:00", ISKRA_SCHEDULE[2].time)
  }

  @Test
  fun coachPasswordSecurity_hashesAndVerifiesCorrectly() {
    val salt = CoachPasswordSecurity.generateSaltHex()
    assertEquals(32, salt.length)
    val hash = CoachPasswordSecurity.hashPassword("MySecureCoach99", salt)
    assertNotEquals("MySecureCoach99", hash)
    assertTrue(CoachPasswordSecurity.verifyPassword("MySecureCoach99", salt, hash))
    assertFalse(CoachPasswordSecurity.verifyPassword("WrongPassword", salt, hash))
    assertFalse(CoachPasswordSecurity.verifyPassword("", salt, hash))
  }
}
