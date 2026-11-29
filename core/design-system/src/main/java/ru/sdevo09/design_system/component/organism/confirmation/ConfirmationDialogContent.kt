package ru.sdevo09.design_system.component.organism.confirmation
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.molecule.dialogactions.DialogActions
import ru.sdevo09.design_system.component.molecule.dialogactions.DialogActionsIntent

@Composable
internal fun ConfirmationDialogContent(
    state: ConfirmationDialogState,
    onIntent: (ConfirmationDialogIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shapes = AshinaTheme.shape
    val themeTypography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    Column(
        modifier.fillMaxWidth().background(colors.background.secondary, RoundedCornerShape(shapes.high))
            .padding(horizontal = spacing.s500, vertical = spacing.s400),
        verticalArrangement = Arrangement.spacedBy(spacing.s300),
    ) {
        Text(state.title, style = themeTypography.body.emphasized, color = colors.text.primary)
        state.message?.let { Text(it, style = themeTypography.label.regular, color = colors.text.secondary) }
        DialogActions(state.toActions(LocalContext.current.resources), onIntent = {
            onIntent(when (it) {
                DialogActionsIntent.Cancel -> ConfirmationDialogIntent.Cancel
                DialogActionsIntent.Confirm -> ConfirmationDialogIntent.Confirm
            })
        })
    }
}
