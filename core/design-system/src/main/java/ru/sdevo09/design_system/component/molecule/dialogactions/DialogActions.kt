package ru.sdevo09.design_system.component.molecule.dialogactions
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.component.atom.dialogaction.DialogActionTone

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import ru.sdevo09.design_system.component.atom.dialogaction.DialogActionState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.dialogaction.DialogAction

@Composable
fun DialogActions(state: DialogActionsState, onIntent: (DialogActionsIntent) -> Unit, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    Row(
        modifier.fillMaxWidth().height(46.dp).padding(horizontal = spacing.s200),
        horizontalArrangement = Arrangement.spacedBy(spacing.s600),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DialogAction(state.cancel, { onIntent(DialogActionsIntent.Cancel) }, Modifier.weight(1f))
        DialogAction(state.confirm, { onIntent(DialogActionsIntent.Confirm) }, Modifier.weight(1f))
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DialogActionsPreview() {
    AshinaTheme(isDarkTheme = false) {
        DialogActions(
            DialogActionsState(DialogActionState(stringResource(StudyLocale.string.studyhub_common_cancel), DialogActionTone.Neutral),
                DialogActionState(stringResource(StudyLocale.string.studyhub_common_remove), DialogActionTone.Destructive)),
            onIntent = {},
        )
    }
}
