package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database entity for 'Students'.
 * Stores Taekwondo students with their name, belt color, and attendance status.
 */
@Entity(tableName = "students_table")
data class Students(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val beltColor: String, // e.g. "White", "Yellow", "Green", "Blue", "Red", "Black" or "Белый", "Жёлтый", etc.
    val attendanceStatus: String = "Present", // "Present", "Absent", "Late", "Excused"
    val age: Int = 0,
    val phone: String = "",
    val rank: String = "", // e.g. "10 Кып", "8 Кып", "1 Дан"
    val notes: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)

/**
 * Common attendance status constants and helper functions
 */
enum class AttendanceStatus(val displayName: String, val emoji: String) {
    PRESENT("Present", "🟢"),
    ABSENT("Absent", "🔴"),
    LATE("Late", "🟡"),
    EXCUSED("Excused", "🔵");

    companion object {
        fun fromString(value: String): AttendanceStatus {
            val trimmed = value.trim()
            return entries.find {
                it.name.equals(trimmed, ignoreCase = true) ||
                it.displayName.equals(trimmed, ignoreCase = true) ||
                (trimmed.contains("Присут", ignoreCase = true) && it == PRESENT) ||
                (trimmed.contains("Отсут", ignoreCase = true) && it == ABSENT) ||
                (trimmed.contains("Опозд", ignoreCase = true) && it == LATE) ||
                (trimmed.contains("Уваж", ignoreCase = true) && it == EXCUSED)
            } ?: PRESENT
        }
    }
}

/**
 * Type alias for convenience when referring to a singular student
 */
typealias TaekwondoStudent = Students
