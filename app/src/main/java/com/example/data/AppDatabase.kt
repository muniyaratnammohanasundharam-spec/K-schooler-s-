package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- ENTITIES ---

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val colorHex: String,
    val iconName: String,
    val targetStudyHours: Float,
    val notes: String = ""
)

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int?,
    val title: String,
    val priority: String, // "HIGH", "MEDIUM", "LOW"
    val dueDate: Long,
    val isCompleted: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "timetable")
data class TimetableSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: Int, // 1 = Mon, 2 = Tue, ..., 7 = Sun
    val subjectId: Int?,
    val title: String,
    val startTimeMinutes: Int, // e.g. 5:00 AM is 300
    val endTimeMinutes: Int,
    val colorHex: String
)

@Entity(tableName = "study_logs")
data class StudyLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int?,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "DAILY", "WEEKLY", "MONTHLY"
    val title: String,
    val targetValue: Float,
    val progressValue: Float,
    val dueDate: Long
)

@Entity(tableName = "exams")
data class Exam(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int?,
    val title: String,
    val examDate: Long,
    val priority: String,
    val notes: String = ""
)

@Entity(tableName = "notes")
data class StudentNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "sleep_logs")
data class SleepLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sleepHours: Float,
    val quality: Int, // 1 to 5
    val timestamp: Long = System.currentTimeMillis()
)

// --- DAOS ---

@Dao
interface FocusDao {
    // Subjects
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): Flow<List<Subject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long

    @Delete
    suspend fun deleteSubject(subject: Subject)

    // Tasks
    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    // Timetable
    @Query("SELECT * FROM timetable ORDER BY dayOfWeek ASC, startTimeMinutes ASC")
    fun getFullTimetable(): Flow<List<TimetableSession>>

    @Query("SELECT * FROM timetable WHERE dayOfWeek = :day ORDER BY startTimeMinutes ASC")
    fun getTimetableForDay(day: Int): Flow<List<TimetableSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSession(session: TimetableSession)

    @Delete
    suspend fun deleteTimetableSession(session: TimetableSession)

    @Query("DELETE FROM timetable WHERE dayOfWeek = :day")
    suspend fun clearTimetableForDay(day: Int)

    // Study Logs
    @Query("SELECT * FROM study_logs ORDER BY timestamp DESC")
    fun getAllStudyLogs(): Flow<List<StudyLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyLog(studyLog: StudyLog)

    @Delete
    suspend fun deleteStudyLog(studyLog: StudyLog)

    // Goals
    @Query("SELECT * FROM goals ORDER BY dueDate ASC")
    fun getAllGoals(): Flow<List<Goal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: Goal)

    @Update
    suspend fun updateGoal(goal: Goal)

    @Delete
    suspend fun deleteGoal(goal: Goal)

    // Exams
    @Query("SELECT * FROM exams ORDER BY examDate ASC")
    fun getAllExams(): Flow<List<Exam>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: Exam)

    @Delete
    suspend fun deleteExam(exam: Exam)

    // Notes
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, timestamp DESC")
    fun getAllNotes(): Flow<List<StudentNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StudentNote)

    @Update
    suspend fun updateNote(note: StudentNote)

    @Delete
    suspend fun deleteNote(note: StudentNote)

    // Water
    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    fun getAllWaterLogs(): Flow<List<WaterLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(waterLog: WaterLog)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWaterLog(id: Int)

    // Sleep
    @Query("SELECT * FROM sleep_logs ORDER BY timestamp DESC")
    fun getAllSleepLogs(): Flow<List<SleepLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepLog(sleepLog: SleepLog)
}

// --- DATABASE ---

@Database(
    entities = [
        Subject::class,
        Task::class,
        TimetableSession::class,
        StudyLog::class,
        Goal::class,
        Exam::class,
        StudentNote::class,
        WaterLog::class,
        SleepLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun focusDao(): FocusDao
}
