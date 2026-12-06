package ru.sdevo09.design_system.gesture

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** Передаёт завершённый горизонтальный свайп, если его не забрал дочерний компонент. */
@Composable
fun Modifier.horizontalSwipe(enabled: Boolean, edgeOnly: Boolean = false, onSwipe: (right: Boolean) -> Unit): Modifier {
    val action = rememberUpdatedState(onSwipe)
    if (!enabled) return this
    return pointerInput(edgeOnly) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (edgeOnly && down.position.x > 32.dp.toPx()) return@awaitEachGesture
            var distance = 0f
            val start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, overSlop ->
                if (!edgeOnly || overSlop > 0f) {
                    distance = change.position.x - down.position.x
                    change.consume()
                }
            } ?: return@awaitEachGesture
            val released = horizontalDrag(start.id) { change ->
                distance += change.positionChange().x
                change.consume()
            }
            if (released && abs(distance) >= 56.dp.toPx() && (!edgeOnly || distance > 0f)) {
                action.value(distance > 0f)
            }
        }
    }
}
