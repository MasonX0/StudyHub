// Назначение: Общая форма редактора темы, используемая заметками и чатами.
package ru.sdevo09.notes.presentation.screen.shared.components.notescontent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus
import ru.sdevo09.design_system.component.molecule.textinput.TextInput
import ru.sdevo09.design_system.component.molecule.textinput.TextInputState
import ru.sdevo09.notes.presentation.screen.shared.NotebookScaffold
import ru.sdevo09.notes.presentation.screen.shared.components.editorheader.NoteEditorHeader
import ru.sdevo09.notes.presentation.screen.shared.model.NoteEditorHeaderIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NoteEditorHeaderState
import ru.sdevo09.design_system.R as StudyStrings

@Composable
fun TopicEditorScreen(title: String, name: String, canSave: Boolean,
    onChange: (String) -> Unit, onBack: () -> Unit, onSave: () -> Unit,
    onDelete: (() -> Unit)?, modifier: Modifier = Modifier, saveStatus: SaveIconStatus = SaveIconStatus.Ready) {
    NotebookScaffold(modifier, header = {
        NoteEditorHeader(
            NoteEditorHeaderState(
                title,
                canSave,
                onDelete != null && saveStatus != SaveIconStatus.Loading,
                showDelete = true,
                saveStatus = saveStatus
            ), onIntent = {
            when (it) {
                NoteEditorHeaderIntent.Back -> onBack()
                NoteEditorHeaderIntent.Save -> onSave()
                NoteEditorHeaderIntent.Delete -> onDelete?.invoke()
            }
        })
    }) { body ->
        TopicEditorContent(name, onChange, body)
    }
}

@Composable
private fun TopicEditorContent(name: String, onChange: (String) -> Unit, modifier: Modifier) {
    Column(modifier.padding(top = AshinaTheme.spacing.s300),
        verticalArrangement = Arrangement.spacedBy(AshinaTheme.spacing.s300)) {
        TextInput(TextInputState(stringResource(StudyStrings.string.studyhub_common_name), name,
            singleLine = true, placeholder = "-"), onIntent = onChange)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EditorActionSurface(Modifier.width(150.dp))
        }
    }
}
