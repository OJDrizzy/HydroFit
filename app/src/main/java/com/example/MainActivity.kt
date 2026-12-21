package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOut
import com.example.data.HydroRepository
import com.example.data.LocalAppPrefs
import com.example.data.LocalPrefsStore
import com.example.data.ReminderNotificationHelper
import com.example.data.ReminderScheduler
import com.example.model.ThemePalette
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.GlassNavItem
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassFloatingDock
import com.example.ui.components.LiquidGlassNavigationRail
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WorkoutPlayerScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.HydroFitTheme
import com.example.viewmodel.HydroFitViewModel
import com.example.viewmodel.SnackbarEvent
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

enum class HydroTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TODAY("Today", Icons.Rounded.WaterDrop, Icons.Outlined.WaterDrop, "nav_today"),
    STATS("Stats", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_stats"),
    WORKOUTS("Workouts", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_workouts"),
    SETTINGS("Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        lifecycleScope.launch(Dispatchers.IO) {
            ReminderNotificationHelper.ensureChannel(applicationContext)
        }
        setContent {
            HydroFitRoot()
        }
    }
}

@Composable
private fun HydroFitRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsStore = remember(context) { LocalPrefsStore(context.applicationContext) }
    val localPrefs by prefsStore.prefsFlow.collectAsStateWithLifecycle(initialValue = LocalAppPrefs())

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    HydroFitTheme(
        palette = localPrefs.themePalette,
        themeMode = localPrefs.themeMode
    ) {
        val user = currentUser
        if (user == null) {
            LiquidGlassBackdrop {
                LoginScreen(
                    selectedPalette = localPrefs.themePalette,
                    onSelectPalette = { palette: ThemePalette ->
                        scope.launch {
                            prefsStore.saveTheme(palette, localPrefs.themeMode)
                        }
                    },
                    onAuthSuccess = {
                        currentUser = Firebase.auth.currentUser
                    }
                )
            }
        } else {
            val uid = user.uid
            key(uid) {
                HydroFitAuthenticatedShell(
                    uid = uid,
                    displayName = user.displayName ?: "HydroFit Athlete",
                    userEmail = user.email,
                    prefsStore = prefsStore
                )
            }
        }
    }
}

@Composable
private fun HydroFitAuthenticatedShell(
    uid: String,
    displayName: String,
    userEmail: String?,
    prefsStore: LocalPrefsStore
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: HydroFitViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                HydroFitViewModel(
                    repository = HydroRepository(context.applicationContext),
                    prefsStore = prefsStore,
                    reminderScheduler = ReminderScheduler(context.applicationContext),
                    currentUserId = uid,
                    userDisplayName = displayName
                )
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val todayLogs by vm.todayLogs.collectAsStateWithLifecycle()
    val selectedBeverage by vm.selectedBeverage.collectAsStateWithLifecycle()
    val weeklyPoints by vm.weeklyPoints.collectAsStateWithLifecycle()
    val monthlySummary by vm.monthlySummary.collectAsStateWithLifecycle()
    val monthOffset by vm.monthOffset.collectAsStateWithLifecycle()
    val workoutSessionsState by vm.workoutSessionsState.collectAsStateWithLifecycle()
    val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember { mutableStateOf(HydroTab.TODAY) }

    val glassNavItems = remember {
        HydroTab.entries.map { tab ->
            GlassNavItem(
                label = tab.label,
                selectedIcon = tab.selectedIcon,
                unselectedIcon = tab.unselectedIcon,
                testTag = tab.testTag
            )
        }
    }

    LaunchedEffect(vm) {
        vm.snackbarEvents.collect { event ->
            when (event) {
                is SnackbarEvent.WaterLogged -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        vm.deleteWaterLog(event.logId)
                    }
                }
                is SnackbarEvent.Message -> {
                    snackbarHostState.showSnackbar(
                        message = event.text,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    val activeWorkoutSnapshot = activeWorkout
    val resolvedProfile = (profileState as? UiState.Success)?.data
        ?: UserProfile(userId = uid, displayName = displayName)
    val workoutSessions = (workoutSessionsState as? UiState.Success)?.data ?: emptyList()

    if (activeWorkoutSnapshot != null) {
        WorkoutPlayerScreen(
            state = activeWorkoutSnapshot,
            unit = resolvedProfile.unitEnum,
            onTogglePause = vm::toggleWorkoutPause,
            onSkip = vm::skipWorkoutPhase,
            onRestart = vm::restartWorkout,
            onLogSip = vm::logWorkoutSip,
            onClose = vm::closeWorkoutPlayer
        )
        return
    }

    LiquidGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            val mainContent: @Composable (Modifier) -> Unit = { contentMod ->
                when {
                    profileState is UiState.Loading -> {
                        Box(
                            modifier = contentMod.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Syncing your hydration profile…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                            }
                        }
                    }
                    else -> {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                                    scaleIn(
                                        initialScale = 0.96f,
                                        animationSpec = spring(
                                            dampingRatio = 0.65f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )) togetherWith fadeOut(spring(stiffness = Spring.StiffnessMedium))
                            },
                            label = "tab_liquid_transition",
                            modifier = contentMod
                        ) { tab ->
                            when (tab) {
                                HydroTab.TODAY -> TodayScreen(
                                    profile = resolvedProfile,
                                    todayLogs = todayLogs,
                                    selectedBeverage = selectedBeverage,
                                    currentStreak = monthlySummary.currentStreak,
                                    onSelectBeverage = vm::selectBeverage,
                                    onLogWater = vm::logWater,
                                    onDeleteLog = vm::deleteWaterLog,
                                    onToggleUnit = vm::togglePrimaryUnit,
                                    onOpenSettings = { activeTab = HydroTab.SETTINGS },
                                    modifier = Modifier.fillMaxSize()
                                )
                                HydroTab.STATS -> StatsScreen(
                                    profile = resolvedProfile,
                                    weeklyPoints = weeklyPoints,
                                    monthlySummary = monthlySummary,
                                    monthOffset = monthOffset,
                                    workoutSessions = workoutSessions,
                                    onShiftMonth = vm::shiftMonth,
                                    modifier = Modifier.fillMaxSize()
                                )
                                HydroTab.WORKOUTS -> WorkoutsScreen(
                                    unit = resolvedProfile.unitEnum,
                                    completedSessions = workoutSessions,
                                    onStartWorkout = vm::startWorkout,
                                    modifier = Modifier.fillMaxSize()
                                )
                                HydroTab.SETTINGS -> SettingsScreen(
                                    profile = resolvedProfile,
                                    userEmail = userEmail,
                                    onUpdateTheme = vm::updateTheme,
                                    onSetUnit = vm::setPrimaryUnit,
                                    onUpdateGoal = vm::updateDailyGoal,
                                    onUpdateReminders = vm::updateReminders,
                                    onSendTestReminder = vm::sendTestReminder,
                                    onSignOut = {
                                        signOut(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            if (useRail) {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        LiquidGlassNavigationRail(
                            items = glassNavItems,
                            selectedIndex = activeTab.ordinal,
                            onSelect = { activeTab = HydroTab.entries[it] }
                        )
                        mainContent(Modifier.weight(1f))
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        LiquidGlassFloatingDock(
                            items = glassNavItems,
                            selectedIndex = activeTab.ordinal,
                            onSelect = { activeTab = HydroTab.entries[it] }
                        )
                    }
                ) { innerPadding ->
                    mainContent(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}
