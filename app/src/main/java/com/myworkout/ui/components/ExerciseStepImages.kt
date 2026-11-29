package com.myworkout.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.myworkout.data.ExerciseStepSet
import com.myworkout.data.exerciseForms
import com.myworkout.domain.StepPlayback
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun ExerciseStepImages(exercise: ExerciseStepSet, modifier: Modifier = Modifier) {
    var tick by rememberSaveable(exercise.id) { mutableLongStateOf(0L) }
    var expanded by rememberSaveable(exercise.id) { mutableStateOf(false) }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val playing = lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    LaunchedEffect(exercise.id, playing) {
        if (playing)
            while (isActive) {
                delay(StepPlayback.INTERVAL_MILLIS)
                tick = (tick + 1) % 4
            }
    }
    val frame = StepPlayback.frameAt(tick)
    Card(modifier) {
        StepFrame(exercise, frame, Modifier.fillMaxSize().clickable { expanded = true })
    }
    if (expanded)
        AlertDialog(
            onDismissRequest = { expanded = false },
            title = { Text(exercise.name) },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StepFrame(exercise, frame, Modifier.fillMaxWidth().aspectRatio(1f))
                    exerciseForms[exercise.id]?.let { form ->
                        val sections =
                            listOf(
                                "鍛える部位" to form.muscles,
                                "開始姿勢" to form.startingPosition,
                                "身体の動かし方" to form.movement,
                                "呼吸のタイミング" to form.breathing,
                                "注意するポイント" to form.precautions,
                            )
                        for ((heading, detail) in sections) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(heading, style = MaterialTheme.typography.titleSmall)
                                Text(detail, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { expanded = false }) { Text("閉じる") } },
        )
}

@Composable
private fun StepFrame(exercise: ExerciseStepSet, frame: Int, modifier: Modifier) {
    // Fit the entire shared 900x900 canvas. Never trim to the person or move/scale per frame.
    Image(
        painterResource(exercise.images[frame]),
        "${exercise.name} ステップ${frame+1}",
        modifier,
        alignment = androidx.compose.ui.Alignment.Center,
        contentScale = ContentScale.Fit,
    )
}
