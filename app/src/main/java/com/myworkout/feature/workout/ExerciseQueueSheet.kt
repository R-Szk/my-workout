package com.myworkout.feature.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.myworkout.data.ExerciseStatus
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseQueueSheet(state: WorkoutUiState, model: WorkoutViewModel, onDismiss: () -> Unit) {
    val active = state.active ?: return
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val edge = with(LocalDensity.current) { 32.dp.toPx() }
    val ids = active.exercises.map { it.exercise.id }
    val centers = remember { mutableStateMapOf<Long, Float>() }
    var viewport by remember { mutableStateOf(0f..0f) }
    var dragging by remember { mutableStateOf<Long?>(null) }
    var pointerY by remember { mutableFloatStateOf(0f) }
    var sizeBeforeAdd by remember { mutableStateOf<Int?>(null) }
    val target by
        remember(ids) {
            derivedStateOf {
                ids.filter(centers::containsKey).minByOrNull {
                    kotlin.math.abs(centers.getValue(it) - pointerY)
                }
            }
        }
    LaunchedEffect(ids, scroll.maxValue) {
        if ((sizeBeforeAdd ?: ids.size) < ids.size && scroll.maxValue != Int.MAX_VALUE) {
            scroll.scrollTo(scroll.maxValue)
            sizeBeforeAdd = null
        }
    }
    LaunchedEffect(dragging) {
        if (dragging != null)
            while (true) {
                val speed =
                    when {
                        pointerY < viewport.start + edge -> -edge / 4
                        pointerY > viewport.endInclusive - edge -> edge / 4
                        else -> 0f
                    }
                if (speed != 0f) scroll.scrollBy(speed)
                delay(16)
            }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier.fillMaxWidth()
                .heightIn(max = 650.dp)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("当日の種目", style = MaterialTheme.typography.titleLarge)
            Text("右のハンドルを長押しして上下に移動できます。種目名を押すとその種目を開きます。")
            if (state.error != null) Text(state.error, color = MaterialTheme.colorScheme.error)
            Column(
                Modifier.weight(1f, fill = false)
                    .onGloballyPositioned {
                        val top = it.localToWindow(Offset.Zero).y
                        viewport = top..(top + it.size.height)
                    }
                    .verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (item in active.exercises) key(item.exercise.id) {
                    val exercise = item.exercise
                    val skipped = exercise.status == ExerciseStatus.SKIPPED
                    val description = "${exercise.position + 1}番目の${exercise.machineName}"
                    val id = exercise.id
                    var handle by remember { mutableStateOf<LayoutCoordinates?>(null) }
                    Card(
                        Modifier.fillMaxWidth().onGloballyPositioned {
                            centers[id] = it.localToWindow(Offset(0f, it.size.height / 2f)).y
                        },
                        colors =
                            when {
                                dragging == id ->
                                    CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                dragging != null && target == id ->
                                    CardDefaults.cardColors(
                                        containerColor =
                                            MaterialTheme.colorScheme.secondaryContainer
                                    )
                                else -> CardDefaults.cardColors()
                            },
                        elevation =
                            CardDefaults.cardElevation(
                                defaultElevation = if (dragging == id) 8.dp else 0.dp
                            ),
                    ) {
                        Column(
                            Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${exercise.position + 1}. ${exercise.machineName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier =
                                        Modifier.weight(1f)
                                            .clickable(enabled = !state.busy, role = Role.Button) {
                                                model.selectExercise(exercise.id)
                                                onDismiss()
                                            }
                                            .padding(vertical = 8.dp),
                                )
                                Box(
                                    Modifier.size(48.dp)
                                        .onGloballyPositioned { handle = it }
                                        .semantics {
                                            contentDescription = "${description}のドラッグハンドル"
                                            customActions = buildList {
                                                if (!state.busy && exercise.position > 0)
                                                    add(
                                                        CustomAccessibilityAction("上へ移動") {
                                                            model.moveExercise(
                                                                id,
                                                                ids[exercise.position - 1],
                                                            )
                                                            true
                                                        }
                                                    )
                                                if (
                                                    !state.busy && exercise.position < ids.lastIndex
                                                )
                                                    add(
                                                        CustomAccessibilityAction("下へ移動") {
                                                            model.moveExercise(
                                                                id,
                                                                ids[exercise.position + 1],
                                                            )
                                                            true
                                                        }
                                                    )
                                            }
                                        }
                                        .pointerInput(ids, state.busy) {
                                            if (state.busy) return@pointerInput
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = { position ->
                                                    handle
                                                        ?.takeIf { it.isAttached }
                                                        ?.let {
                                                            pointerY = it.localToWindow(position).y
                                                            dragging = id
                                                        }
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    handle
                                                        ?.takeIf { it.isAttached }
                                                        ?.let {
                                                            pointerY =
                                                                it.localToWindow(change.position).y
                                                        }
                                                },
                                                onDragCancel = { dragging = null },
                                                onDragEnd = {
                                                    val destination = target
                                                    if (
                                                        dragging == id &&
                                                            destination != null &&
                                                            destination != id
                                                    ) {
                                                        model.moveExercise(id, destination)
                                                    }
                                                    dragging = null
                                                },
                                            )
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "☰",
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    when {
                                        skipped -> "スキップ（未実施）"
                                        exercise.status == ExerciseStatus.ENDED ->
                                            "終了：${item.sets.size}セット記録"
                                        item.sets.isEmpty() -> "未記録"
                                        else -> "記録済み：${item.sets.size}セット"
                                    }
                                )
                                if (exercise.position == active.session.currentPosition) Text("表示中")
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(
                                    onClick = {
                                        if (skipped) model.restore(exercise.id)
                                        else model.skip(exercise.id)
                                    },
                                    enabled = !state.busy && (skipped || item.sets.isEmpty()),
                                    modifier =
                                        Modifier.semantics {
                                            contentDescription =
                                                if (skipped) "${description}のスキップを解除"
                                                else "${description}をスキップ"
                                        },
                                ) {
                                    Text(if (skipped) "スキップを解除" else "スキップ")
                                }
                            }
                            if (item.sets.isNotEmpty())
                                Text(
                                    "スキップするには記録済みセットを削除してください。",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = { showPicker = true }, enabled = !state.busy) {
                    Text("種目を追加")
                }
                TextButton(onClick = onDismiss, enabled = !state.busy) { Text("閉じる") }
            }
        }
    }
    if (showPicker)
        ExercisePicker(
            machines =
                state.machines.filter {
                    (it.catalogKey?.startsWith("home.") == true) ==
                        (active.session.routineKey?.startsWith("home.") == true)
                },
            onSelect = { machineId ->
                showPicker = false
                sizeBeforeAdd = ids.size
                model.addMachine(machineId)
            },
            onDismiss = { showPicker = false },
        )
}
