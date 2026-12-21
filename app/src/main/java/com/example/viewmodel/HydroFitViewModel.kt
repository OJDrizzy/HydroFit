package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HydroRepository
import com.example.data.LocalPrefsStore
import com.example.data.ReminderScheduler
import com.example.data.WorkoutPlan
import com.example.model.BeverageType
import com.example.model.DailyHydrationPoint
import com.example.model.HydrationUnits
import com.example.model.MonthlyHydrationSummary
import com.example.model.ThemeMode
import com.example.model.ThemePalette
import com.example.model.UiState
import com.example.model.UnitPreference
import com.example.model.UserProfile
import com.example.model.WaterLog
import com.example.model.WorkoutSession
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed interface SnackbarEvent {
    data class WaterLogged(val logId: String, val message: String) : SnackbarEvent
    data class Message(val text: String, val isError: Boolean = false) : SnackbarEvent
}

data class ActiveWorkoutState(
    val plan: WorkoutPlan,
    val exerciseIndex: Int = 0,
    val isRestPhase: Boolean = false,
    val remainingSeconds: Int = plan.exercises.firstOrNull()?.durationSeconds ?: 0,
    val totalElapsedSeconds: Int = 0,
    val isRunning: Boolean = true,
    val isCompleted: Boolean = false,
    val sipsLoggedMl: Int = 0
)

class HydroFitViewModel(
    private val repository: HydroRepository,
    private val prefsStore: LocalPrefsStore,
    private val reminderScheduler: ReminderScheduler,
    val currentUserId: String,
    private val userDisplayName: String
) : ViewModel() {

    private val _selectedBeverage = MutableStateFlow(BeverageType.WATER)
    val selectedBeverage: StateFlow<BeverageType> = _selectedBeverage.asStateFlow()

    private val _monthOffset = MutableStateFlow(0)
    val monthOffset: StateFlow<Int> = _monthOffset.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<SnackbarEvent> = _snackbarEvents.asSharedFlow()

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private var timerJob: Job? = null

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            val resolved = profile ?: UserProfile(
                userId = currentUserId,
                displayName = userDisplayName.ifBlank { "HydroFit Athlete" }
            )
            UiState.Success(resolved)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val waterLogsState: StateFlow<UiState<List<WaterLog>>> = repository.observeWaterLogs(currentUserId)
        .map<List<WaterLog>, UiState<List<WaterLog>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Failed to load hydration logs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val workoutSessionsState: StateFlow<UiState<List<WorkoutSession>>> =
        repository.observeWorkoutSessions(currentUserId)
            .map<List<WorkoutSession>, UiState<List<WorkoutSession>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.message ?: "Failed to load workout history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val todayLogs: StateFlow<List<WaterLog>> = waterLogsState
        .map { state ->
            val today = HydrationUnits.todayDateKey()
            if (state is UiState.Success) state.data.filter { it.dateKey == today } else emptyList()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val weeklyPoints: StateFlow<List<DailyHydrationPoint>> = combine(
        waterLogsState,
        profileState
    ) { logsState, profState ->
        val logs = (logsState as? UiState.Success)?.data ?: emptyList()
        val goal = (profState as? UiState.Success)?.data?.dailyGoalMl ?: 2500
        val byDate = logs.groupBy { it.dateKey }
        HydrationUnits.dateKeysForCurrentWeek().map { (dateKey, label) ->
            val dayLogs = byDate[dateKey].orEmpty()
            DailyHydrationPoint(
                dateKey = dateKey,
                dayLabel = label,
                totalEffectiveMl = dayLogs.sumOf { it.effectiveMl },
                rawMl = dayLogs.sumOf { it.amountMl },
                goalMl = goal
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val monthlySummary: StateFlow<MonthlyHydrationSummary> = combine(
        waterLogsState,
        workoutSessionsState,
        profileState,
        _monthOffset
    ) { logsState, sessionsState, profState, offset ->
        val logs = (logsState as? UiState.Success)?.data ?: emptyList()
        val sessions = (sessionsState as? UiState.Success)?.data ?: emptyList()
        val goal = (profState as? UiState.Success)?.data?.dailyGoalMl ?: 2500
        computeMonthlySummary(logs, sessions, goal, offset)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        computeMonthlySummary(emptyList(), emptyList(), 2500, 0)
    )

    init {
        viewModelScope.launch {
            val initialPrefs = prefsStore.getSnapshot()
            val result = repository.ensureUserProfile(userDisplayName, initialPrefs)
            if (result.isFailure) {
                _snackbarEvents.tryEmit(
                    SnackbarEvent.Message(
                        "Cloud profile sync will retry when connected.",
                        isError = true
                    )
                )
            }
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is UiState.Success) {
                    val p = state.data
                    prefsStore.saveTheme(p.paletteEnum, p.modeEnum)
                    prefsStore.saveUnit(p.unitEnum)
                    prefsStore.saveReminderConfig(
                        enabled = p.remindersEnabled,
                        intervalMinutes = p.reminderIntervalMinutes,
                        startHour = p.reminderStartHour,
                        endHour = p.reminderEndHour,
                        message = p.reminderMessage
                    )
                    reminderScheduler.syncSchedule(p.remindersEnabled, p.reminderIntervalMinutes)
                }
            }
        }
    }

    fun selectBeverage(type: BeverageType) {
        _selectedBeverage.value = type
    }

    fun shiftMonth(delta: Int) {
        _monthOffset.update { (it + delta).coerceIn(-24, 0) }
    }

    fun logWater(amountMl: Int, beverageType: BeverageType = _selectedBeverage.value, note: String? = null) {
        val safeAmount = amountMl.coerceIn(10, 5000)
        viewModelScope.launch {
            val res = repository.addWaterLog(safeAmount, beverageType, note)
            res.onSuccess { id ->
                val unit = (profileState.value as? UiState.Success)?.data?.unitEnum ?: UnitPreference.ML
                _snackbarEvents.tryEmit(
                    SnackbarEvent.WaterLogged(
                        logId = id,
                        message = "Added ${HydrationUnits.formatDual(safeAmount, unit)} ${beverageType.label}"
                    )
                )
            }.onFailure { err ->
                _snackbarEvents.tryEmit(
                    SnackbarEvent.Message(
                        err.localizedMessage ?: "Could not save water entry.",
                        isError = true
                    )
                )
            }
        }
    }

    fun deleteWaterLog(logId: String) {
        viewModelScope.launch {
            repository.deleteWaterLog(logId).onFailure { err ->
                _snackbarEvents.tryEmit(
                    SnackbarEvent.Message(
                        err.localizedMessage ?: "Could not remove entry.",
                        isError = true
                    )
                )
            }
        }
    }

    fun togglePrimaryUnit() {
        val current = (profileState.value as? UiState.Success)?.data?.unitEnum ?: UnitPreference.ML
        val next = if (current == UnitPreference.ML) UnitPreference.OZ else UnitPreference.ML
        setPrimaryUnit(next)
    }

    fun setPrimaryUnit(unit: UnitPreference) {
        viewModelScope.launch {
            prefsStore.saveUnit(unit)
            repository.updateProfileFields(primaryUnit = unit)
        }
    }

    fun updateTheme(palette: ThemePalette? = null, mode: ThemeMode? = null) {
        val current = (profileState.value as? UiState.Success)?.data
        val nextPalette = palette ?: current?.paletteEnum ?: ThemePalette.OCEAN
        val nextMode = mode ?: current?.modeEnum ?: ThemeMode.SYSTEM
        viewModelScope.launch {
            prefsStore.saveTheme(nextPalette, nextMode)
            repository.updateProfileFields(themePalette = nextPalette, themeMode = nextMode)
        }
    }

    fun updateDailyGoal(goalMl: Int) {
        val safe = goalMl.coerceIn(500, 8000)
        viewModelScope.launch {
            repository.updateProfileFields(dailyGoalMl = safe).onSuccess {
                _snackbarEvents.tryEmit(SnackbarEvent.Message("Daily goal updated"))
            }
        }
    }

    fun updateReminders(
        enabled: Boolean? = null,
        intervalMinutes: Int? = null,
        startHour: Int? = null,
        endHour: Int? = null,
        message: String? = null
    ) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        val nextEnabled = enabled ?: current.remindersEnabled
        val nextInterval = (intervalMinutes ?: current.reminderIntervalMinutes).coerceIn(30, 240)
        val nextStart = (startHour ?: current.reminderStartHour).coerceIn(0, 23)
        val nextEnd = (endHour ?: current.reminderEndHour).coerceIn(0, 23)
        val nextMsg = (message ?: current.reminderMessage).trim()
            .ifEmpty { "Time for a refreshing glass of water!" }
            .take(120)

        viewModelScope.launch {
            prefsStore.saveReminderConfig(nextEnabled, nextInterval, nextStart, nextEnd, nextMsg)
            reminderScheduler.syncSchedule(nextEnabled, nextInterval)
            repository.updateProfileFields(
                remindersEnabled = nextEnabled,
                reminderIntervalMinutes = nextInterval,
                reminderStartHour = nextStart,
                reminderEndHour = nextEnd,
                reminderMessage = nextMsg
            )
        }
    }

    fun sendTestReminder(message: String) {
        val sent = reminderScheduler.sendTestNotification(message)
        if (sent) {
            _snackbarEvents.tryEmit(SnackbarEvent.Message("Test reminder notification sent"))
        } else {
            _snackbarEvents.tryEmit(
                SnackbarEvent.Message(
                    "Enable notification permission to receive hydration reminders.",
                    isError = true
                )
            )
        }
    }

    // --- Guided Workout Player ---

    fun startWorkout(plan: WorkoutPlan) {
        timerJob?.cancel()
        _activeWorkout.value = ActiveWorkoutState(
            plan = plan,
            exerciseIndex = 0,
            isRestPhase = false,
            remainingSeconds = plan.exercises.first().durationSeconds,
            totalElapsedSeconds = 0,
            isRunning = true,
            isCompleted = false,
            sipsLoggedMl = 0
        )
        startTicker()
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _activeWorkout.value ?: break
                if (!state.isRunning || state.isCompleted) continue

                if (state.remainingSeconds > 1) {
                    _activeWorkout.value = state.copy(
                        remainingSeconds = state.remainingSeconds - 1,
                        totalElapsedSeconds = state.totalElapsedSeconds + 1
                    )
                } else {
                    advanceWorkoutPhase(state.copy(totalElapsedSeconds = state.totalElapsedSeconds + 1))
                }
            }
        }
    }

    fun toggleWorkoutPause() {
        _activeWorkout.update { state ->
            state?.copy(isRunning = !state.isRunning)
        }
    }

    fun skipWorkoutPhase() {
        val state = _activeWorkout.value ?: return
        if (!state.isCompleted) advanceWorkoutPhase(state)
    }

    fun restartWorkout() {
        val state = _activeWorkout.value ?: return
        startWorkout(state.plan)
    }

    fun logWorkoutSip(amountMl: Int = 200) {
        val state = _activeWorkout.value ?: return
        logWater(
            amountMl = amountMl,
            beverageType = BeverageType.WATER,
            note = "During ${state.plan.title}".take(100)
        )
        _activeWorkout.update { current ->
            current?.copy(sipsLoggedMl = current.sipsLoggedMl + amountMl)
        }
    }

    fun closeWorkoutPlayer() {
        timerJob?.cancel()
        _activeWorkout.value = null
    }

    private fun advanceWorkoutPhase(current: ActiveWorkoutState) {
        val exercise = current.plan.exercises[current.exerciseIndex]
        if (!current.isRestPhase && exercise.restSeconds > 0 && current.exerciseIndex < current.plan.exercises.lastIndex) {
            _activeWorkout.value = current.copy(
                isRestPhase = true,
                remainingSeconds = exercise.restSeconds
            )
            return
        }

        val nextIdx = current.exerciseIndex + 1
        if (nextIdx >= current.plan.exercises.size) {
            timerJob?.cancel()
            val finished = current.copy(
                isCompleted = true,
                isRunning = false,
                remainingSeconds = 0
            )
            _activeWorkout.value = finished
            saveCompletedWorkout(finished)
        } else {
            val nextExercise = current.plan.exercises[nextIdx]
            _activeWorkout.value = current.copy(
                exerciseIndex = nextIdx,
                isRestPhase = false,
                remainingSeconds = nextExercise.durationSeconds
            )
        }
    }

    private fun saveCompletedWorkout(state: ActiveWorkoutState) {
        viewModelScope.launch {
            repository.addWorkoutSession(
                planId = state.plan.id,
                planTitle = state.plan.title,
                category = state.plan.category,
                durationSeconds = state.totalElapsedSeconds.coerceAtLeast(1),
                exercisesCompleted = state.plan.exercises.size,
                recommendedFluidMl = state.plan.recommendedFluidMl
            ).onFailure {
                _snackbarEvents.tryEmit(
                    SnackbarEvent.Message("Could not sync workout session right now.", isError = true)
                )
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    private fun computeMonthlySummary(
        logs: List<WaterLog>,
        sessions: List<WorkoutSession>,
        goalMl: Int,
        monthOffset: Int
    ): MonthlyHydrationSummary {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, monthOffset)

        val year = cal.get(Calendar.YEAR)
        val monthZero = cal.get(Calendar.MONTH)
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val firstDayOffset = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY

        val prefix = String.format(Locale.US, "%04d-%02d-", year, monthZero + 1)
        val dailyTotals = mutableMapOf<Int, Int>()
        logs.filter { it.dateKey.startsWith(prefix) }.forEach { log ->
            val dayNum = log.dateKey.substringAfterLast("-").toIntOrNull() ?: return@forEach
            dailyTotals[dayNum] = (dailyTotals[dayNum] ?: 0) + log.effectiveMl
        }

        val totalVolume = dailyTotals.values.sum()
        val nowCal = Calendar.getInstance()
        val elapsedDays = if (monthOffset == 0) {
            nowCal.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
        } else {
            daysInMonth
        }
        val activeDays = dailyTotals.count { it.value > 0 }.coerceAtLeast(1)
        val dailyAverage = if (totalVolume == 0) 0 else totalVolume / if (monthOffset == 0) minOf(elapsedDays, maxOf(activeDays, 1)) else activeDays
        val bestEntry = dailyTotals.maxByOrNull { it.value }
        val daysMet = dailyTotals.count { it.value >= goalMl }
        val workoutsCount = sessions.count { it.dateKey.startsWith(prefix) }

        val (currentStreak, longestStreak) = computeStreaks(logs, goalMl)

        return MonthlyHydrationSummary(
            year = year,
            monthZeroIndexed = monthZero,
            monthLabel = monthLabel,
            daysInMonth = daysInMonth,
            firstDayOfWeekOffset = firstDayOffset,
            dailyTotalsMl = dailyTotals,
            totalVolumeMl = totalVolume,
            dailyAverageMl = dailyAverage,
            bestDayNumber = bestEntry?.key,
            bestDayMl = bestEntry?.value ?: 0,
            daysGoalMet = daysMet,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            workoutsCompleted = workoutsCount
        )
    }

    private fun computeStreaks(logs: List<WaterLog>, goalMl: Int): Pair<Int, Int> {
        if (logs.isEmpty() || goalMl <= 0) return 0 to 0
        val totalsByDate = logs.groupBy { it.dateKey }
            .mapValues { entry -> entry.value.sumOf { it.effectiveMl } }
        val metDates = totalsByDate.filter { it.value >= goalMl }.keys

        if (metDates.isEmpty()) return 0 to 0

        // Current streak walking backward from today (allow yesterday if today isn't finished yet)
        var current = 0
        val cursor = Calendar.getInstance()
        if (!metDates.contains(HydrationUnits.formatDateKey(cursor.time))) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (metDates.contains(HydrationUnits.formatDateKey(cursor.time))) {
            current++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Longest streak across all recorded dates
        val sortedDates = metDates.sorted()
        var longest = 0
        var run = 0
        var prevDateKey: String? = null
        for (dateKey in sortedDates) {
            if (prevDateKey == null) {
                run = 1
            } else {
                val prevDate = HydrationUnits.parseDateKey(prevDateKey)
                val currDate = HydrationUnits.parseDateKey(dateKey)
                val diffDays = if (prevDate != null && currDate != null) {
                    ((currDate.time - prevDate.time) / (1000L * 60 * 60 * 24)).toInt()
                } else {
                    0
                }
                run = if (diffDays == 1) run + 1 else 1
            }
            if (run > longest) longest = run
            prevDateKey = dateKey
        }
        return current to longest
    }
}
