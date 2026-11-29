package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.AttendanceStatus
import com.example.data.Students
import com.example.data.StudentsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel to manage the list of taekwondo students, including their name,
 * belt color, and attendance status.
 */
class StudentsViewModel(
    application: Application,
    private val repository: StudentsRepository
) : AndroidViewModel(application) {

    // Default constructor for standard ViewModelProvider or Jetpack Compose viewModel()
    constructor(application: Application) : this(
        application,
        StudentsRepository(
            Room.databaseBuilder(
                application,
                AppDatabase::class.java,
                "ymyt_club_db"
            ).fallbackToDestructiveMigration().build().studentsDao()
        )
    )

    // All students reactive flow from Room database
    val allStudents: StateFlow<List<Students>> = repository.allStudents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filter and search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedBeltFilter = MutableStateFlow("All")
    val selectedBeltFilter: StateFlow<String> = _selectedBeltFilter.asStateFlow()

    private val _selectedAttendanceFilter = MutableStateFlow("All")
    val selectedAttendanceFilter: StateFlow<String> = _selectedAttendanceFilter.asStateFlow()

    // Filtered students list reacting to search, belt filter, and attendance status filter
    val filteredStudents: StateFlow<List<Students>> = combine(
        allStudents,
        _searchQuery,
        _selectedBeltFilter,
        _selectedAttendanceFilter
    ) { students, query, beltFilter, attendanceFilter ->
        students.filter { student ->
            val matchesQuery = query.isBlank() ||
                    student.name.contains(query, ignoreCase = true) ||
                    student.notes.contains(query, ignoreCase = true)

            val matchesBelt = if (beltFilter == "All" || beltFilter == "Все") {
                true
            } else {
                student.beltColor.equals(beltFilter, ignoreCase = true) ||
                        (beltFilter == "White" && (student.beltColor.equals("Белый", ignoreCase = true) || student.beltColor.contains("White", ignoreCase = true))) ||
                        (beltFilter == "Yellow" && (student.beltColor.equals("Жёлтый", ignoreCase = true) || student.beltColor.equals("Желтый", ignoreCase = true) || student.beltColor.contains("Yellow", ignoreCase = true))) ||
                        (beltFilter == "Green" && (student.beltColor.equals("Зелёный", ignoreCase = true) || student.beltColor.equals("Зеленый", ignoreCase = true) || student.beltColor.contains("Green", ignoreCase = true))) ||
                        (beltFilter == "Blue" && (student.beltColor.equals("Синий", ignoreCase = true) || student.beltColor.contains("Blue", ignoreCase = true))) ||
                        (beltFilter == "Red" && (student.beltColor.equals("Красный", ignoreCase = true) || student.beltColor.contains("Red", ignoreCase = true))) ||
                        (beltFilter == "Black" && (student.beltColor.equals("Чёрный", ignoreCase = true) || student.beltColor.equals("Черный", ignoreCase = true) || student.beltColor.contains("Black", ignoreCase = true) || student.beltColor.contains("Дан", ignoreCase = true)))
            }

            val matchesAttendance = if (attendanceFilter == "All" || attendanceFilter == "Все") {
                true
            } else {
                val studentStatus = AttendanceStatus.fromString(student.attendanceStatus)
                val targetStatus = AttendanceStatus.fromString(attendanceFilter)
                studentStatus == targetStatus
            }

            matchesQuery && matchesBelt && matchesAttendance
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Attendance and Roster Metrics
    val totalCount: StateFlow<Int> = allStudents
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val presentCount: StateFlow<Int> = allStudents
        .map { list ->
            list.count { AttendanceStatus.fromString(it.attendanceStatus) == AttendanceStatus.PRESENT }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val absentCount: StateFlow<Int> = allStudents
        .map { list ->
            list.count { AttendanceStatus.fromString(it.attendanceStatus) == AttendanceStatus.ABSENT }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val lateCount: StateFlow<Int> = allStudents
        .map { list ->
            list.count { AttendanceStatus.fromString(it.attendanceStatus) == AttendanceStatus.LATE }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val excusedCount: StateFlow<Int> = allStudents
        .map { list ->
            list.count { AttendanceStatus.fromString(it.attendanceStatus) == AttendanceStatus.EXCUSED }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val attendancePercentage: StateFlow<Int> = allStudents
        .map { list ->
            val total = list.size
            if (total == 0) 100 else {
                val present = list.count {
                    val status = AttendanceStatus.fromString(it.attendanceStatus)
                    status == AttendanceStatus.PRESENT || status == AttendanceStatus.LATE
                }
                (present * 100) / total
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    init {
        // Automatically seed sample taekwondo students if database is empty
        viewModelScope.launch {
            try {
                val existing = repository.allStudents.first()
                if (existing.isEmpty()) {
                    seedSampleTaekwondoStudents()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- Search & Filters ---
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setBeltFilter(belt: String) {
        _selectedBeltFilter.value = belt
    }

    fun setAttendanceFilter(status: String) {
        _selectedAttendanceFilter.value = status
    }

    // --- Student CRUD Operations ---
    fun addStudent(
        name: String,
        beltColor: String,
        attendanceStatus: String = AttendanceStatus.PRESENT.displayName,
        age: Int = 0,
        phone: String = "",
        rank: String = "",
        notes: String = ""
    ) {
        viewModelScope.launch {
            val newStudent = Students(
                name = name.trim(),
                beltColor = beltColor.trim(),
                attendanceStatus = attendanceStatus.trim(),
                age = age,
                phone = phone.trim(),
                rank = rank.trim(),
                notes = notes.trim(),
                lastUpdated = System.currentTimeMillis()
            )
            repository.insertStudent(newStudent)
        }
    }

    fun updateStudent(student: Students) {
        viewModelScope.launch {
            repository.updateStudent(student.copy(lastUpdated = System.currentTimeMillis()))
        }
    }

    fun deleteStudent(student: Students) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    fun deleteStudentById(id: Int) {
        viewModelScope.launch {
            repository.deleteStudentById(id)
        }
    }

    // --- Attendance Operations ---
    fun updateAttendanceStatus(studentId: Int, status: String) {
        viewModelScope.launch {
            repository.updateAttendanceStatus(studentId, status)
        }
    }

    fun toggleAttendance(student: Students) {
        viewModelScope.launch {
            val current = AttendanceStatus.fromString(student.attendanceStatus)
            val nextStatus = when (current) {
                AttendanceStatus.PRESENT -> AttendanceStatus.ABSENT
                AttendanceStatus.ABSENT -> AttendanceStatus.LATE
                AttendanceStatus.LATE -> AttendanceStatus.EXCUSED
                AttendanceStatus.EXCUSED -> AttendanceStatus.PRESENT
            }
            repository.updateAttendanceStatus(student.id, nextStatus.displayName)
        }
    }

    fun markAllPresent() {
        viewModelScope.launch {
            repository.updateAllAttendanceStatus(AttendanceStatus.PRESENT.displayName)
        }
    }

    fun markAllAbsent() {
        viewModelScope.launch {
            repository.updateAllAttendanceStatus(AttendanceStatus.ABSENT.displayName)
        }
    }

    // --- Sample Data Seeding ---
    fun seedSampleTaekwondoStudents() {
        viewModelScope.launch {
            val sampleStudents = listOf(
                Students(
                    name = "Алихан Асанбеков",
                    beltColor = "Зелёный (Green)",
                    attendanceStatus = AttendanceStatus.PRESENT.displayName,
                    age = 12,
                    phone = "0555112233",
                    rank = "6 Кып",
                    notes = "Отличная гибкость, спарринг-капитан"
                ),
                Students(
                    name = "Нурсултан Кадыров",
                    beltColor = "Жёлтый (Yellow)",
                    attendanceStatus = AttendanceStatus.PRESENT.displayName,
                    age = 9,
                    phone = "0700445566",
                    rank = "8 Кып",
                    notes = "Хороший челночный степ, готовит пхумсэ"
                ),
                Students(
                    name = "Айбийке Маратова",
                    beltColor = "Синий (Blue)",
                    attendanceStatus = AttendanceStatus.LATE.displayName,
                    age = 14,
                    phone = "0777889900",
                    rank = "4 Кып",
                    notes = "Победительница первенства города, удар Апаль"
                ),
                Students(
                    name = "Даниэль Ли",
                    beltColor = "Красный (Red)",
                    attendanceStatus = AttendanceStatus.PRESENT.displayName,
                    age = 15,
                    phone = "0500123456",
                    rank = "2 Кып",
                    notes = "Кандидат на черный пояс (1 Дан), техника Твит-чаги"
                ),
                Students(
                    name = "Самат Осмонов",
                    beltColor = "Белый (White)",
                    attendanceStatus = AttendanceStatus.ABSENT.displayName,
                    age = 7,
                    phone = "0550998877",
                    rank = "10 Кып",
                    notes = "Новичок, изучение базовой стойки и поклона"
                ),
                Students(
                    name = "Эмир Бакиров",
                    beltColor = "Чёрный (Black 1 Dan)",
                    attendanceStatus = AttendanceStatus.PRESENT.displayName,
                    age = 16,
                    phone = "0708332211",
                    rank = "1 Дан",
                    notes = "Ассистент тренера, корейская терминология WT"
                )
            )
            repository.insertAllStudents(sampleStudents)
        }
    }
}
