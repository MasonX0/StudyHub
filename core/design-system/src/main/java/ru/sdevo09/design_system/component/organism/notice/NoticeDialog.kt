package ru.sdevo09.design_system.component.organism.notice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState

@Composable
fun NoticeDialog(state: NoticeDialogState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    Dialog(onDismissRequest = onIntent) { NoticeDialogContent(state, onIntent, modifier) }
}

@Composable
private fun NoticeDialogContent(state: NoticeDialogState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shapes = AshinaTheme.shape
    val typography = AshinaTheme.typography
    Column(modifier.fillMaxWidth().background(colors.background.secondary, RoundedCornerShape(shapes.high))
        .padding(spacing.s500), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        Text(state.title, style = typography.title.emphasized, color = colors.text.primary)
        Text(state.message, style = typography.body.regular, color = colors.text.secondary)
        PrimaryButton(PrimaryButtonState(state.actionLabel), onIntent = onIntent, modifier = Modifier.fillMaxWidth())
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun NoticeDialogPreview() {
    AshinaTheme {
        NoticeDialogContent(NoticeDialogState(stringResource(R.string.app_name),
            stringResource(R.string.studyhub_common_archive_description),
            stringResource(R.string.studyhub_common_close)), onIntent = {})
    }
}
