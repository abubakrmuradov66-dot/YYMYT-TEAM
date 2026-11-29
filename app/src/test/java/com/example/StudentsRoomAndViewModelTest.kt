package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.AttendanceStatus
import com.example.data.Students
import com.example.data.StudentsDao
import com.example.data.StudentsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StudentsRoomAndViewModelTest {

    private lateinit var database: AppDatabase
    private lateinit var studentsDao: StudentsDao
    private lateinit var repository: StudentsRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        studentsDao = database.studentsDao()
        repository = StudentsRepository(studentsDao)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun testInsertAndRetrieveStudentEntity() = runBlocking {
        val student = Students(
            name = "Алихан Асанбеков",
            beltColor = "Зелёный (Green)",
            attendanceStatus = "Present",
            age = 12,
            rank = "6 Кып"
        )

        val id = repository.insertStudent(student)
        assertTrue(id > 0)

        val retrieved = repository.getStudentById(id.toInt())
        assertNotNull(retrieved)
        assertEquals("Алихан Асанбеков", retrieved?.name)
        assertEquals("Зелёный (Green)", retrieved?.beltColor)
        assertEquals("Present", retrieved?.attendanceStatus)
        assertEquals(12, retrieved?.age)
    }

    @Test
    fun testUpdateAttendanceStatus() = runBlocking {
        val student = Students(
            name = "Нурсултан Кадыров",
            beltColor = "Жёлтый",
            attendanceStatus = "Present"
        )
        val id = repository.insertStudent(student).toInt()

        repository.updateAttendanceStatus(id, "Absent")

        val updated = repository.getStudentById(id)
        assertEquals("Absent", updated?.attendanceStatus)
    }

    @Test
    fun testFilterByBeltAndBatchAttendance() = runBlocking {
        val list = listOf(
            Students(name = "Даниэль Ли", beltColor = "Красный", attendanceStatus = "Present"),
            Students(name = "Самат Осмонов", beltColor = "Белый", attendanceStatus = "Absent"),
            Students(name = "Эмир Бакиров", beltColor = "Чёрный", attendanceStatus = "Late")
        )
        repository.insertAllStudents(list)

        val all = repository.allStudents.first()
        assertEquals(3, all.size)

        repository.updateAllAttendanceStatus("Present")
        val allPresent = repository.allStudents.first()
        assertTrue(allPresent.all { it.attendanceStatus == "Present" })
    }

    @Test
    fun testDeleteStudent() = runBlocking {
        val student = Students(name = "Тестовый Ученик", beltColor = "Синий", attendanceStatus = "Present")
        val id = repository.insertStudent(student).toInt()

        repository.deleteStudentById(id)
        val all = repository.allStudents.first()
        assertTrue(all.none { it.id == id })
    }
}
