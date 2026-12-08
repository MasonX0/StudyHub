// Назначение: Форма темы и действия сохранения и удаления.
package ru.sdevo09.notes.presentation.screen.topiceditor.components.notescontent

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.notes.presentation.screen.shared.components.notescontent.TopicEditorScreen
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState
import ru.sdevo09.notes.presentation.screen.shared.utils.toNotesDisplayState

@Composable
internal fun TopicEditorBody(state: NotesState.Content, onIntent: (NotesIntent) -> Unit, modifier: Modifier = Modifier) {
    val display = requireNotNull(state.toNotesDisplayState(LocalContext.current.resources))
    val controls = requireNotNull(display.controls)
    TopicEditorScreen(display.title, display.inputValue, controls.canSave,
        onChange = { onIntent(display.onEdit(it)) }, onBack = { onIntent(NotesIntent.Navigation.Back) },
        onSave = { onIntent(controls.save) },
        onDelete = controls.delete?.let { action -> { onIntent(NotesIntent.Navigation.ConfirmDeletion(action)) } },
        modifier = modifier, saveStatus = state.saveStatus)

}
