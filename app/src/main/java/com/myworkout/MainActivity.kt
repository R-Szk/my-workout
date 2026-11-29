package com.myworkout

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myworkout.feature.catalog.*
import com.myworkout.feature.guide.ExerciseGuideScreen
import com.myworkout.feature.home.HomeScreen
import com.myworkout.feature.summary.*
import com.myworkout.feature.workout.*
import com.myworkout.ui.theme.ThemeMode
import com.myworkout.ui.theme.ThemeSettingsDialog
import com.myworkout.ui.theme.WorkoutTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = getSharedPreferences("workout_settings", MODE_PRIVATE)
        val initialMode = ThemeMode.fromPreference(settings.getString("theme_mode", null))
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableStateOf(initialMode) }
            var showThemeSettings by rememberSaveable { mutableStateOf(false) }
            val dark =
                when (themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
            SideEffect {
                val bars =
                    if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                    else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            WorkoutTheme(dark = dark) {
                var showGuide by rememberSaveable { mutableStateOf(false) }
                val screenState = rememberSaveableStateHolder()
                val catalog: CatalogViewModel = viewModel()
                val catalogState by catalog.state.collectAsStateWithLifecycle()
                val workout: WorkoutViewModel = viewModel()
                val state by workout.state.collectAsStateWithLifecycle()
                val summary: WorkoutSummaryViewModel = viewModel()
                val summaryState by summary.state.collectAsStateWithLifecycle()
                LaunchedEffect(state.summaryId) { summary.select(state.summaryId) }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.safeDrawingPadding()) {
                        when {
                            showGuide ->
                                ExerciseGuideScreen(
                                    onRecord = { exercise ->
                                        workout.startHomeExercise(exercise)
                                        showGuide = false
                                    },
                                    hasActive = state.active != null,
                                ) {
                                    showGuide = false
                                }
                            state.showWorkout && state.active != null ->
                                WorkoutScreen(state, workout)
                            state.summaryId != null -> {
                                val report = summaryState.summary
                                if (report != null && report.history.session.id == state.summaryId)
                                    WorkoutSummaryScreen(report, workout::closeSummary)
                                else
                                    Column(
                                        Modifier.fillMaxSize().padding(24.dp),
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        if (summaryState.error) Text("記録を読み込めませんでした。")
                                        else CircularProgressIndicator()
                                        TextButton(onClick = summary::retry) { Text("再読み込み") }
                                        TextButton(onClick = workout::closeSummary) { Text("ホームへ") }
                                    }
                            }
                            else ->
                                screenState.SaveableStateProvider("home") {
                                    HomeScreen(
                                        catalogState,
                                        state,
                                        workout,
                                        catalog::load,
                                        summaryState.history,
                                        summaryState.error,
                                        summary::retry,
                                        onOpenGuide = { showGuide = true },
                                        onOpenSettings = { showThemeSettings = true },
                                    )
                                }
                        }
                        if (showThemeSettings) {
                            ThemeSettingsDialog(
                                selected = themeMode,
                                onSelect = { mode ->
                                    settings.edit().putString("theme_mode", mode.name).apply()
                                    themeMode = mode
                                },
                                onDismiss = { showThemeSettings = false },
                            )
                        }
                    }
                }
            }
        }
    }
}
