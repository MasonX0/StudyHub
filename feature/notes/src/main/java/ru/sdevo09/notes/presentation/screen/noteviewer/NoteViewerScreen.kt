// Назначение: Маршрут просмотра заметки получает собственную ViewModel из Koin.
package ru.sdevo09.notes.presentation.screen.noteviewer

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.notes.presentation.screen.noteviewer.components.notescontent.NoteViewerBody
import ru.sdevo09.notes.presentation.screen.shared.*
import ru.sdevo09.notes.presentation.screen.shared.NotesDestination
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

@Composable
fun NoteViewerScreen(refresh: Boolean, onRefreshed: () -> Unit, onNavigate: (NotesEffect.Navigation) -> Unit) {
    val model: NoteViewerViewModel = koinViewModel()
    val state by model.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(refresh, state is NotesState.Content) {
        if (refresh && state is NotesState.Content) {
            onRefreshed()
            model.dispatch(NotesIntent.Notebook.Refresh)
        }
    }
    NotesDestination(model, onNavigate) { state, send ->
        NoteViewerBody(state, send, Modifier.padding(AshinaTheme.spacing.s500))
    }
}
