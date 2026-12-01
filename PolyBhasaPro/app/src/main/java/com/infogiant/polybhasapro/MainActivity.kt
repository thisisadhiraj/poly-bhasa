package com.infogiant.polybhasapro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.infogiant.polybhasapro.data.model.AppThemeMode
import com.infogiant.polybhasapro.ui.PolyBhasaViewModel
import com.infogiant.polybhasapro.ui.components.FastSplashScreen
import com.infogiant.polybhasapro.ui.components.PolyBhasaTopBar
import com.infogiant.polybhasapro.ui.components.ReminderDialog
import com.infogiant.polybhasapro.ui.components.ScoreGoalPlannerDialog
import com.infogiant.polybhasapro.ui.screens.LearnScreen
import com.infogiant.polybhasapro.ui.screens.PathScreen
import com.infogiant.polybhasapro.ui.screens.SpeakAndQuizScreen
import com.infogiant.polybhasapro.ui.screens.WordsScreen
import com.infogiant.polybhasapro.ui.theme.LocalBrandColors
import com.infogiant.polybhasapro.ui.theme.PolyBhasaTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PolyBhasaRoot()
        }
    }
}

@Composable
fun PolyBhasaRoot(vm: PolyBhasaViewModel = viewModel()) {
    val prefs by vm.preferences.collectAsState()
    val db by vm.database.collectAsState()
    val speechState by vm.speechState.collectAsState()
    val timerState by vm.timerState.collectAsState()

    var showSplash by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var openDiagnosticDirectly by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            vm.speechManager.startListening()
        }
    }

    LaunchedEffect(Unit) {
        delay(600L)
        showSplash = false
    }

    LaunchedEffect(prefs.onboardingCompleted, showSplash) {
        if (!showSplash && !prefs.onboardingCompleted) {
            showGoalDialog = true
        }
    }

    PolyBhasaTheme(themeMode = prefs.themeMode) {
        val brand = LocalBrandColors.current
        if (showSplash) {
            FastSplashScreen()
        } else {
            val loadedDb = db
            if (loadedDb == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = brand.primary)
                }
            } else {
                Scaffold(
                    containerColor = brand.background,
                    topBar = {
                        PolyBhasaTopBar(
                            prefs = prefs,
                            onToggleTheme = {
                                val next = if (prefs.themeMode == AppThemeMode.TURQUOISE) {
                                    AppThemeMode.BLUE
                                } else {
                                    AppThemeMode.TURQUOISE
                                }
                                vm.setThemeMode(next)
                            },
                            onOpenGoalPlanner = { showGoalDialog = true },
                            onOpenReminder = { showReminderDialog = true }
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = brand.surface
                        ) {
                            val tabs = listOf(
                                "Path" to Icons.Rounded.Route,
                                "Learn" to Icons.Rounded.MenuBook,
                                "Words" to Icons.Rounded.AutoStories,
                                "Speak & Quiz" to Icons.Rounded.RecordVoiceOver
                            )
                            tabs.forEachIndexed { index, (label, icon) ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    icon = { Icon(imageVector = icon, contentDescription = label) },
                                    label = {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = brand.primaryDark,
                                        selectedTextColor = brand.primaryDark,
                                        indicatorColor = brand.softTint,
                                        unselectedIconColor = brand.inkSecondary,
                                        unselectedTextColor = brand.inkSecondary
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> PathScreen(
                                db = loadedDb,
                                prefs = prefs,
                                currentTier = vm.resolveTierForUser(prefs, loadedDb),
                                recommendedPath = vm.resolveRecommendedPath(prefs, loadedDb),
                                feasibility = vm.assessFeasibility(
                                    prefs.examType,
                                    prefs.currentScore,
                                    prefs.targetScore,
                                    prefs.timeframeMonths
                                ),
                                studyBlocks = vm.studyBlocks,
                                timerState = timerState,
                                onSelectBlock = vm::selectStudyBlock,
                                onToggleTimer = vm::toggleTimerRunning,
                                onResetTimer = vm::resetActiveBlockTimer,
                                onCompleteBlock = vm::markActiveBlockDone,
                                onOpenGoalPlanner = { showGoalDialog = true },
                                onStartDiagnostic = {
                                    openDiagnosticDirectly = true
                                    selectedTab = 3
                                }
                            )
                            1 -> LearnScreen(
                                db = loadedDb,
                                completedLessonIds = prefs.completedLessonIds,
                                onToggleLessonDone = vm::toggleLessonCompleted,
                                onSpeak = { text, slow -> vm.speechManager.speak(text, slow) }
                            )
                            2 -> WordsScreen(
                                words = loadedDb.vocabulary,
                                masteredWordIds = prefs.masteredWordIds,
                                onToggleMastered = vm::toggleWordMastered,
                                onSpeak = { text, slow -> vm.speechManager.speak(text, slow) }
                            )
                            3 -> SpeakAndQuizScreen(
                                db = loadedDb,
                                prefs = prefs,
                                speechState = speechState,
                                initialDiagnosticMode = openDiagnosticDirectly,
                                onDiagnosticModeConsumed = { openDiagnosticDirectly = false },
                                onPlayModelAnswer = { text, slow -> vm.speechManager.speak(text, slow) },
                                onStartListening = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        vm.speechManager.startListening()
                                    } else {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                onStopListening = { vm.speechManager.stopListening() },
                                onClearTranscript = { vm.speechManager.clearTranscript() },
                                onMarkSpeakingDone = vm::markSpeakingDone,
                                onSaveQuizScore = vm::saveQuizScore,
                                onSaveDiagnosticBand = vm::applyDiagnosticResult
                            )
                        }
                    }
                }

                if (showGoalDialog) {
                    ScoreGoalPlannerDialog(
                        initialPrefs = prefs,
                        assessFeasibility = vm::assessFeasibility,
                        onSaveGoal = { exam, curr, target, months ->
                            vm.saveGoal(exam, curr, target, months)
                            showGoalDialog = false
                        },
                        onRunDiagnostic = {
                            vm.skipOnboarding()
                            showGoalDialog = false
                            openDiagnosticDirectly = true
                            selectedTab = 3
                        },
                        onDismiss = {
                            vm.skipOnboarding()
                            showGoalDialog = false
                        }
                    )
                }

                if (showReminderDialog) {
                    ReminderDialog(
                        enabled = prefs.reminderEnabled,
                        hour = prefs.reminderHour,
                        minute = prefs.reminderMinute,
                        onSave = { enabled, hour, minute ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                            vm.updateReminder(enabled, hour, minute)
                            showReminderDialog = false
                        },
                        onDismiss = { showReminderDialog = false }
                    )
                }
            }
        }
    }
}
