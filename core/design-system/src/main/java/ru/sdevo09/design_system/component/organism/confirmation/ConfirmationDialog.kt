package ru.sdevo09.design_system.component.organism.confirmation
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun ConfirmationDialog(
    state: ConfirmationDialogState,
    onIntent: (ConfirmationDialogIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(onDismissRequest = { onIntent(ConfirmationDialogIntent.Cancel) }) {
        ConfirmationDialogContent(state, onIntent, modifier)
    }
}

@Preview(widthDp = 350)
@Composable
private fun ConfirmationDialogPreview() {
    AshinaTheme {
        ConfirmationDialogContent(ConfirmationDialogState(stringResource(StudyLocale.string.studyhub_common_remove_topic_question), stringResource(StudyLocale.string.studyhub_ui_preview_remaining_channels), stringResource(StudyLocale.string.studyhub_common_remove)), {})
    }
}
