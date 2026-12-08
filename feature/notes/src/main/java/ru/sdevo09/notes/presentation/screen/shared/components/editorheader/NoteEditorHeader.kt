// Назначение: Компонент интерфейса NoteEditorHeader для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.components.editorheader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.saveicon.SaveIcon
import ru.sdevo09.notes.presentation.screen.shared.model.NoteEditorHeaderIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NoteEditorHeaderState
import ru.sdevo09.notes.presentation.screen.shared.utils.toDisplay
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.R as StudyStrings

@Composable
internal fun NoteEditorHeader(
    state: NoteEditorHeaderState,
    onIntent: (NoteEditorHeaderIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val themeTypography = AshinaTheme.typography
    val display = state.toDisplay(LocalContext.current.resources)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(themeSpacing.s200),
        verticalAlignment = Alignment.CenterVertically) {
        ActionIcon(ActionIconState(R.drawable.ic_studyhub_back, stringResource(StudyStrings.string.studyhub_common_back)), { onIntent(NoteEditorHeaderIntent.Back) })
        Text(state.title, Modifier.weight(1f), color = colors.text.primary,
            style = themeTypography.body.emphasized)
        if (state.deleteBeforeSave) {
            display.delete?.let { ActionIcon(it, { onIntent(NoteEditorHeaderIntent.Delete) }) }
        }
        SaveIcon(display.save, onIntent = { onIntent(NoteEditorHeaderIntent.Save) })
        if (!state.deleteBeforeSave) {
            display.delete?.let { ActionIcon(it, { onIntent(NoteEditorHeaderIntent.Delete) }) }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun NoteEditorHeaderPreview() {
    AshinaTheme {
        Column {
            NoteEditorHeader(NoteEditorHeaderState(stringResource(StudyLocale.string.studyhub_common_creating_block), false, false), {})
            NoteEditorHeader(NoteEditorHeaderState(stringResource(StudyLocale.string.studyhub_common_editing), true, true), {})
        }
    }
}
