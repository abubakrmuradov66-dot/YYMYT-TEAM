package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository providing an abstraction layer over the StudentsDao.
 */
class StudentsRepository(private val studentsDao: StudentsDao) {

    val allStudents: Flow<List<Students>> = studentsDao.getAllStudents()

    suspend fun getStudentById(id: Int): Students? {
        return studentsDao.getStudentById(id)
    }

    fun getStudentsByBeltColor(beltColor: String): Flow<List<Students>> {
        return studentsDao.getStudentsByBeltColor(beltColor)
    }

    fun getStudentsByAttendanceStatus(status: String): Flow<List<Students>> {
        return studentsDao.getStudentsByAttendanceStatus(status)
    }

    suspend fun insertStudent(student: Students): Long {
        return studentsDao.insertStudent(student)
    }

    suspend fun insertAllStudents(students: List<Students>) {
        studentsDao.insertAllStudents(students)
    }

    suspend fun updateStudent(student: Students) {
        studentsDao.updateStudent(student)
    }

    suspend fun updateAttendanceStatus(id: Int, status: String) {
        studentsDao.updateAttendanceStatus(id, status)
    }

    suspend fun updateAllAttendanceStatus(status: String) {
        studentsDao.updateAllAttendanceStatus(status)
    }

    suspend fun deleteStudent(student: Students) {
        studentsDao.deleteStudent(student)
    }

    suspend fun deleteStudentById(id: Int) {
        studentsDao.deleteStudentById(id)
    }

    suspend fun clearAllStudents() {
        studentsDao.clearAllStudents()
    }
}
