// Назначение: Маршрут редактирования заметки получает собственную ViewModel из Koin.
package ru.sdevo09.notes.presentation.screen.noteeditor

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.notes.presentation.screen.noteeditor.components.notescontent.NoteEditorBody
import ru.sdevo09.notes.presentation.screen.shared.*
import ru.sdevo09.notes.presentation.screen.shared.NotesDestination
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect

@Composable
fun NoteEditorScreen(userId: String, onNavigate: (NotesEffect.Navigation) -> Unit) {
    val model: NoteEditorViewModel = koinViewModel { parametersOf(userId) }
    NotesDestination(model, onNavigate, model::lessonOptions) { state, send ->
        NoteEditorBody(state, send, Modifier.padding(AshinaTheme.spacing.s500))
    }
}
