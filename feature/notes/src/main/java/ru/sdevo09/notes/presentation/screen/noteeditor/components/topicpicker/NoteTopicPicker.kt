// Назначение: Компонент интерфейса NoteTopicPicker для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.components.topicpicker

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader
import ru.sdevo09.notes.presentation.screen.noteeditor.model.NoteTopicPickerIntent
import ru.sdevo09.notes.presentation.screen.noteeditor.model.NoteTopicPickerState
import ru.sdevo09.notes.presentation.screen.noteeditor.utils.toChoices

@Composable
internal fun NoteTopicPicker(
    state: NoteTopicPickerState,
    onIntent: (NoteTopicPickerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AshinaTheme.spacing
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s400)) {
        SheetCloseHeader(stringResource(StudyLocale.string.studyhub_common_note_topic), onIntent = { onIntent(NoteTopicPickerIntent.Close) })
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.s100),
        ) {
            state.toChoices().forEach { (pill, intent) ->
                Pill(pill, onIntent = { onIntent(intent) })
            }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun NoteTopicPickerPreview() {
    AshinaTheme {
        NoteTopicPicker(
            NoteTopicPickerState(listOf(stringResource(StudyLocale.string.studyhub_common_general) to null, stringResource(StudyLocale.string.studyhub_ui_preview_physics) to "physics", stringResource(StudyLocale.string.studyhub_ui_preview_math) to "math"), "physics"),
            onIntent = {},
        )
    }
}
