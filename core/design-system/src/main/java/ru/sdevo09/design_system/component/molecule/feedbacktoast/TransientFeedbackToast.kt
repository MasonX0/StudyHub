package ru.sdevo09.design_system.component.molecule.feedbacktoast

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import kotlinx.coroutines.delay

/** Показывает короткое сообщение поверх текущего экрана. */
@Composable
fun TransientFeedbackToast(message: String, onDismiss: () -> Unit) {
    Popup(alignment = Alignment.BottomCenter) {
        FeedbackToast(FeedbackToastState(message), Modifier.padding(bottom = 88.dp))
    }
    LaunchedEffect(message) {
        delay(2600)
        onDismiss()
    }
}
