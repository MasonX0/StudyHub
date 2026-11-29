package ru.sdevo09.notes.presentation.component.emojipicker
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader

@Composable
internal fun NoteEmojiPicker(
    state: NoteEmojiPickerState,
    onIntent: (NoteEmojiPickerIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AshinaTheme.spacing
    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        SheetCloseHeader(stringResource(StudyLocale.string.studyhub_common_emoji), onIntent = { onIntent(NoteEmojiPickerIntent.Close) })
        Row(Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
            state.toChoices(LocalContext.current.resources).forEach { (pill, emoji) ->
                Pill(pill, onIntent = { onIntent(NoteEmojiPickerIntent.Select(emoji)) })
            }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun NoteEmojiPickerPreview() {
    AshinaTheme { NoteEmojiPicker(NoteEmojiPickerState("🦊"), onIntent = {}) }
}
