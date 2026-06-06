package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar

class FocusRepository(private val dao: FocusDao) {

    // Subjects
    val allSubjects: Flow<List<Subject>> = dao.getAllSubjects()
    suspend fun insertSubject(subject: Subject): Long = dao.insertSubject(subject)
    suspend fun deleteSubject(subject: Subject) = dao.deleteSubject(subject)

    // Tasks
    val allTasks: Flow<List<Task>> = dao.getAllTasks()
    suspend fun insertTask(task: Task) = dao.insertTask(task)
    suspend fun updateTask(task: Task) = dao.updateTask(task)
    suspend fun deleteTask(task: Task) = dao.deleteTask(task)

    // Timetable
    val fullTimetable: Flow<List<TimetableSession>> = dao.getFullTimetable()
    fun getTimetableForDay(day: Int): Flow<List<TimetableSession>> = dao.getTimetableForDay(day)
    suspend fun insertTimetableSession(session: TimetableSession) = dao.insertTimetableSession(session)
    suspend fun deleteTimetableSession(session: TimetableSession) = dao.deleteTimetableSession(session)
    suspend fun clearTimetableForDay(day: Int) = dao.clearTimetableForDay(day)

    suspend fun copyTimetable(fromDay: Int, toDay: Int) {
        val sessionsInDay = dao.getTimetableForDay(fromDay).first()
        dao.clearTimetableForDay(toDay)
        sessionsInDay.forEach {
            dao.insertTimetableSession(it.copy(id = 0, dayOfWeek = toDay))
        }
    }

    // Study Logs
    val allStudyLogs: Flow<List<StudyLog>> = dao.getAllStudyLogs()
    suspend fun insertStudyLog(studyLog: StudyLog) = dao.insertStudyLog(studyLog)
    suspend fun deleteStudyLog(studyLog: StudyLog) = dao.deleteStudyLog(studyLog)

    // Statistics / Streak / Total Study Hours
    fun getTotalStudyHours(): Flow<Float> = dao.getAllStudyLogs().map { logs ->
        logs.sumOf { it.durationMinutes }.toFloat() / 60f
    }

    // Calculate streaks from logs
    fun getStudyStreak(): Flow<Int> = dao.getAllStudyLogs().map { logs ->
        if (logs.isEmpty()) return@map 0
        
        val uniqueDays = logs.map { log ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = log.timestamp
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.distinct().sortedDescending()

        if (uniqueDays.isEmpty()) return@map 0

        val calToday = Calendar.getInstance()
        calToday.set(Calendar.HOUR_OF_DAY, 0)
        calToday.set(Calendar.MINUTE, 0)
        calToday.set(Calendar.SECOND, 0)
        calToday.set(Calendar.MILLISECOND, 0)
        val today = calToday.timeInMillis

        val calYesterday = Calendar.getInstance()
        calYesterday.add(Calendar.DAY_OF_YEAR, -1)
        calYesterday.set(Calendar.HOUR_OF_DAY, 0)
        calYesterday.set(Calendar.MINUTE, 0)
        calYesterday.set(Calendar.SECOND, 0)
        calYesterday.set(Calendar.MILLISECOND, 0)
        val yesterday = calYesterday.timeInMillis

        val firstDay = uniqueDays.first()
        if (firstDay != today && firstDay != yesterday) {
            return@map 0
        }

        var streak = 1
        var currentDay = firstDay

        for (i in 1 until uniqueDays.size) {
            val prevDay = uniqueDays[i]
            val diff = currentDay - prevDay
            val oneDayMillis = 24 * 60 * 60 * 1000L
            if (diff <= oneDayMillis + 1 * 60 * 60 * 1000L) { // allow small DST padding
                streak++
                currentDay = prevDay
            } else {
                break
            }
        }
        streak
    }

    // Goals
    val allGoals: Flow<List<Goal>> = dao.getAllGoals()
    suspend fun insertGoal(goal: Goal) = dao.insertGoal(goal)
    suspend fun updateGoal(goal: Goal) = dao.updateGoal(goal)
    suspend fun deleteGoal(goal: Goal) = dao.deleteGoal(goal)

    // Exams
    val allExams: Flow<List<Exam>> = dao.getAllExams()
    suspend fun insertExam(exam: Exam) = dao.insertExam(exam)
    suspend fun deleteExam(exam: Exam) = dao.deleteExam(exam)

    // Notes
    val allNotes: Flow<List<StudentNote>> = dao.getAllNotes()
    suspend fun insertNote(note: StudentNote) = dao.insertNote(note)
    suspend fun updateNote(note: StudentNote) = dao.updateNote(note)
    suspend fun deleteNote(note: StudentNote) = dao.deleteNote(note)

    // Water
    val allWaterLogs: Flow<List<WaterLog>> = dao.getAllWaterLogs()
    suspend fun insertWaterLog(waterLog: WaterLog) = dao.insertWaterLog(waterLog)
    suspend fun deleteWaterLog(id: Int) = dao.deleteWaterLog(id)

    // Sleep
    val allSleepLogs: Flow<List<SleepLog>> = dao.getAllSleepLogs()
    suspend fun insertSleepLog(sleepLog: SleepLog) = dao.insertSleepLog(sleepLog)
}
