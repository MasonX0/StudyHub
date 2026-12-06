package ru.sdevo09.design_system.gesture

import androidx.compose.foundation.gestures.awaitEachGesture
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
            var dragging = false
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.singleOrNull() ?: break
                if (change.id != down.id || change.isConsumed) break
                val delta = change.position - down.position
                if (!dragging && abs(delta.y) > viewConfiguration.touchSlop && abs(delta.y) >= abs(delta.x)) break
                if (!dragging && abs(delta.x) > viewConfiguration.touchSlop && abs(delta.x) > abs(delta.y) &&
                    (!edgeOnly || delta.x > 0)) dragging = true
                if (dragging) change.consume()
                if (!change.pressed) {
                    if (dragging && abs(delta.x) >= 56.dp.toPx()) action.value(delta.x > 0)
                    break
                }
            }
        }
    }
}
