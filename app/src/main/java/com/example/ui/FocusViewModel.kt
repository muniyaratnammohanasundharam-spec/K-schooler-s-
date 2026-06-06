package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class FocusViewModel(private val repository: FocusRepository) : ViewModel() {

    // Theme & Active Tab State
    var isDarkMode by mutableStateOf(false)
    var selectedTab by mutableStateOf("home") // "home", "timetable", "tasks", "focus", "more"
    var isAlMode by mutableStateOf(true) // Start pre-populated by default

    // Sound Ambient Selections
    var selectedSound by mutableStateOf("Lofi Beat") // "Lofi Beat", "Rain", "Forest", "White Noise", "Nature", "None"
    var isSoundPlaying by mutableStateOf(false)

    // Timer States
    var timerPreset by mutableStateOf("POMODORO") // "POMODORO", "DEEP", "CUSTOM"
    var timerMinutesInput by mutableStateOf(25)
    var activeTimerSeconds by mutableStateOf(25 * 60)
    var timerIsRunning by mutableStateOf(false)
    var timerIsBreak by mutableStateOf(false)
    private var timerJob: Job? = null

    // Room Flows
    val subjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timetable: StateFlow<List<TimetableSession>> = repository.fullTimetable
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studyLogs: StateFlow<List<StudyLog>> = repository.allStudyLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<Goal>> = repository.allGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exams: StateFlow<List<Exam>> = repository.allExams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<StudentNote>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterLogs: StateFlow<List<WaterLog>> = repository.allWaterLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sleepLogs: StateFlow<List<SleepLog>> = repository.allSleepLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalStudyHours: StateFlow<Float> = repository.getTotalStudyHours()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val studyStreak: StateFlow<Int> = repository.getStudyStreak()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Prepopulate A/L default subjects on start if list is empty
    init {
        viewModelScope.launch {
            repository.allSubjects.first().let { currentSubjects ->
                if (currentSubjects.isEmpty()) {
                    loadDefaultALSubjects()
                }
            }
            // Add initial mock goals if empty for rich UX
            repository.allGoals.first().let { currentGoals ->
                if (currentGoals.isEmpty()) {
                    repository.insertGoal(Goal(
                        type = "DAILY",
                        title = "Daily Study Target",
                        targetValue = 4f,
                        progressValue = 0f,
                        dueDate = System.currentTimeMillis()
                    ))
                    repository.insertGoal(Goal(
                        type = "WEEKLY",
                        title = "Weekly Study Target",
                        targetValue = 20f,
                        progressValue = 0f,
                        dueDate = System.currentTimeMillis() + 6 * 24 * 60 * 60 * 1000L
                    ))
                }
            }
        }
    }

    suspend fun loadDefaultALSubjects() {
        val alSubjects = listOf(
            Subject(name = "Engineering Technology", colorHex = "#2563EB", iconName = "Engineering", targetStudyHours = 15f),
            Subject(name = "Science for Technology", colorHex = "#22C55E", iconName = "Science", targetStudyHours = 15f),
            Subject(name = "ICT", colorHex = "#F59E0B", iconName = "Computer", targetStudyHours = 10f),
            Subject(name = "General English", colorHex = "#8B5CF6", iconName = "Translate", targetStudyHours = 5f)
        )
        alSubjects.forEach { repository.insertSubject(it) }
    }

    // --- TIMETABLE ACTIONS ---
    fun addTimetableSession(day: Int, subjectId: Int?, title: String, startHour: Int, startMin: Int, durationMin: Int, colorHex: String) {
        viewModelScope.launch {
            val startTotal = startHour * 60 + startMin
            val session = TimetableSession(
                dayOfWeek = day,
                subjectId = subjectId,
                title = title,
                startTimeMinutes = startTotal,
                endTimeMinutes = startTotal + durationMin,
                colorHex = colorHex
            )
            repository.insertTimetableSession(session)
        }
    }

    fun removeTimetableSession(session: TimetableSession) {
        viewModelScope.launch {
            repository.deleteTimetableSession(session)
        }
    }

    fun copyTimetableToDay(fromDay: Int, toDay: Int) {
        viewModelScope.launch {
            repository.copyTimetable(fromDay, toDay)
        }
    }

    fun clearTimetable(day: Int) {
        viewModelScope.launch {
            repository.clearTimetableForDay(day)
        }
    }

    // --- SUBJECT ACTIONS ---
    fun addSubject(name: String, colorHex: String, iconName: String, targetHours: Float, notes: String = "") {
        viewModelScope.launch {
            repository.insertSubject(Subject(name = name, colorHex = colorHex, iconName = iconName, targetStudyHours = targetHours, notes = notes))
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }

    // --- TASK ACTIONS ---
    fun addTask(title: String, subjectId: Int?, priority: String, dueDate: Long, notes: String = "") {
        viewModelScope.launch {
            repository.insertTask(Task(subjectId = subjectId, title = title, priority = priority, dueDate = dueDate, notes = notes))
        }
    }

    fun toggleTaskComplete(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // --- GOAL ACTIONS ---
    fun addGoal(type: String, title: String, target: Float, dueDate: Long) {
        viewModelScope.launch {
            repository.insertGoal(Goal(type = type, title = title, targetValue = target, progressValue = 0f, dueDate = dueDate))
        }
    }

    fun updateGoalProgress(goal: Goal, progress: Float) {
        viewModelScope.launch {
            repository.updateGoal(goal.copy(progressValue = progress))
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    // --- EXAM ACTIONS ---
    fun addExam(title: String, subjectId: Int?, examDate: Long, priority: String, notes: String = "") {
        viewModelScope.launch {
            repository.insertExam(Exam(subjectId = subjectId, title = title, examDate = examDate, priority = priority, notes = notes))
        }
    }

    fun deleteExam(exam: Exam) {
        viewModelScope.launch {
            repository.deleteExam(exam)
        }
    }

    // --- NOTES ---
    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            repository.insertNote(StudentNote(title = title, content = content, timestamp = System.currentTimeMillis()))
        }
    }

    fun togglePinNote(note: StudentNote) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun toggleFavoriteNote(note: StudentNote) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isFavorite = !note.isFavorite))
        }
    }

    fun updateNote(note: StudentNote) {
        viewModelScope.launch {
            repository.updateNote(note)
        }
    }

    fun deleteNote(note: StudentNote) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    // --- WATER ACTIONS ---
    fun DrinkWater(amountMl: Int) {
        viewModelScope.launch {
            repository.insertWaterLog(WaterLog(amountMl = amountMl, timestamp = System.currentTimeMillis()))
        }
    }

    fun deleteWaterLog(id: Int) {
        viewModelScope.launch {
            repository.deleteWaterLog(id)
        }
    }

    // --- SLEEP ACTIONS ---
    fun LogSleep(hours: Float, quality: Int) {
        viewModelScope.launch {
            repository.insertSleepLog(SleepLog(sleepHours = hours, quality = quality, timestamp = System.currentTimeMillis()))
        }
    }

    // --- FOCUS TIMER ---
    fun setTimerConfiguration(preset: String) {
        timerPreset = preset
        timerIsRunning = false
        timerIsBreak = false
        timerJob?.cancel()
        
        val min = when (preset) {
            "POMODORO" -> 25
            "DEEP" -> 50
            "CUSTOM" -> timerMinutesInput
            else -> 25
        }
        activeTimerSeconds = min * 60
    }

    fun setCustomTimerMinutes(minutes: Int) {
        timerMinutesInput = minutes
        if (timerPreset == "CUSTOM") {
            setTimerConfiguration("CUSTOM")
        }
    }

    fun startTimer() {
        if (timerIsRunning) return
        timerIsRunning = true
        timerJob = viewModelScope.launch {
            while (activeTimerSeconds > 0) {
                delay(1000L)
                activeTimerSeconds--
            }
            onTimerFinished()
        }
    }

    fun pauseTimer() {
        timerIsRunning = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        setTimerConfiguration(timerPreset)
    }

    private fun onTimerFinished() {
        timerIsRunning = false
        timerJob?.cancel()
        
        if (!timerIsBreak) {
            // Save Study Session automatically if it wasn't a break!
            val durationMin = when (timerPreset) {
                "POMODORO" -> 25
                "DEEP" -> 50
                "CUSTOM" -> timerMinutesInput
                else -> 25
            }
            viewModelScope.launch {
                // Log under a random available subject or general
                val currentSubjects = repository.allSubjects.first()
                val subId = currentSubjects.firstOrNull()?.id
                repository.insertStudyLog(StudyLog(
                    subjectId = subId,
                    durationMinutes = durationMin,
                    notes = "Completed Focus Session ($timerPreset preset)"
                ))
                
                // Update goal progress for today
                repository.allGoals.first().firstOrNull { it.type == "DAILY" }?.let { dailyGoal ->
                    repository.updateGoal(dailyGoal.copy(progressValue = dailyGoal.progressValue + (durationMin.toFloat() / 60f)))
                }
            }

            // Start break automatically!
            timerIsBreak = true
            val breakMin = if (timerPreset == "DEEP") 10 else 5
            activeTimerSeconds = breakMin * 60
            startTimer()
        } else {
            // Return from break to focus!
            timerIsBreak = false
            setTimerConfiguration(timerPreset)
        }
    }

    // Export Statistics as CSV String Helper
    fun getExportStatsString(): String {
        val logs = studyLogs.value
        val sb = StringBuilder()
        sb.append("ID,Timestamp,DurationMinutes,Notes\n")
        logs.forEach { log ->
            sb.append("${log.id},${log.timestamp},${log.durationMinutes},\"${log.notes.replace("\"", "\"\"")}\"\n")
        }
        return sb.toString()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

class FocusViewModelFactory(private val repository: FocusRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FocusViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FocusViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
