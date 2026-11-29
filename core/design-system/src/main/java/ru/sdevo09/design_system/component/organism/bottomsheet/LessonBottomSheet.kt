package ru.sdevo09.design_system.component.organism.bottomsheet

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonBottomSheet(
    state: BottomSheetState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onClickRight: () -> Unit = {},
    showBottomSheet: Boolean = false,
    onDismiss: () -> Unit = {}
) {
    val colors = AshinaTheme.colorScheme
    val sheetState = rememberModalBottomSheetState()

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = colors.background.secondary,
            modifier = modifier
        ) {

            LessonBottomSheetContent(state = state, onClick = onClick, onClose = onDismiss)
        }
    }
}
