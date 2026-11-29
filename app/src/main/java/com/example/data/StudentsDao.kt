package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for the Students Room database entity.
 */
@Dao
interface StudentsDao {

    @Query("SELECT * FROM students_table ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Students>>

    @Query("SELECT * FROM students_table WHERE id = :id LIMIT 1")
    suspend fun getStudentById(id: Int): Students?

    @Query("SELECT * FROM students_table WHERE beltColor = :beltColor ORDER BY name ASC")
    fun getStudentsByBeltColor(beltColor: String): Flow<List<Students>>

    @Query("SELECT * FROM students_table WHERE attendanceStatus = :status ORDER BY name ASC")
    fun getStudentsByAttendanceStatus(status: String): Flow<List<Students>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Students): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllStudents(students: List<Students>)

    @Update
    suspend fun updateStudent(student: Students)

    @Query("UPDATE students_table SET attendanceStatus = :status, lastUpdated = :timestamp WHERE id = :id")
    suspend fun updateAttendanceStatus(id: Int, status: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE students_table SET attendanceStatus = :status, lastUpdated = :timestamp")
    suspend fun updateAllAttendanceStatus(status: String, timestamp: Long = System.currentTimeMillis())

    @Delete
    suspend fun deleteStudent(student: Students)

    @Query("DELETE FROM students_table WHERE id = :id")
    suspend fun deleteStudentById(id: Int)

    @Query("DELETE FROM students_table")
    suspend fun clearAllStudents()
}
