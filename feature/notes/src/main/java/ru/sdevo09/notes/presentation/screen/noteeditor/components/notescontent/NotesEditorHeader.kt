// Назначение: Компонент интерфейса NotesEditorHeader для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.components.notescontent

import androidx.compose.runtime.Composable
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus
import ru.sdevo09.notes.presentation.screen.noteeditor.components.heading.Heading
import ru.sdevo09.notes.presentation.screen.shared.components.editorheader.NoteEditorHeader
import ru.sdevo09.notes.presentation.screen.shared.model.NoteEditorHeaderIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NoteEditorHeaderState
import ru.sdevo09.notes.presentation.screen.shared.model.NotesDisplayState
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

@Composable
internal fun NotesEditorHeader(display: NotesDisplayState, state: NotesState.Content, onIntent: (NotesIntent) -> Unit) {
    val controls = display.controls
    if (controls == null) {
        Heading(display.title)
    } else {
        NoteEditorHeader(NoteEditorHeaderState(display.title, controls.canSave, controls.delete != null,
        saveStatus = if (state.block == null) state.saveStatus else ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus.Ready,
        deleteBeforeSave = display.deleteBeforeSave, showDelete = state.block == null || controls.delete != null),
            onIntent = { intent ->
                when (intent) {
                    NoteEditorHeaderIntent.Back -> onIntent(NotesIntent.Navigation.Back)
                    NoteEditorHeaderIntent.Save -> onIntent(controls.save)
                    NoteEditorHeaderIntent.Delete -> controls.delete?.let { onIntent(NotesIntent.Navigation.ConfirmDeletion(it)) }
                }
            })
    }
}
