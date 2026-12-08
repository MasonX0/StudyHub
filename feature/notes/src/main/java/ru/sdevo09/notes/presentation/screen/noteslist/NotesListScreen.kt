// Назначение: Маршрут списка заметок получает собственную ViewModel из Koin.
package ru.sdevo09.notes.presentation.screen.noteslist

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.notes.presentation.screen.noteslist.components.notescontent.NotesListBody
import ru.sdevo09.notes.presentation.screen.shared.*
import ru.sdevo09.notes.presentation.screen.shared.NotesDestination
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(refresh: Boolean, onRefreshed: () -> Unit, onNavigate: (NotesEffect.Navigation) -> Unit) {
    val model: NotesListViewModel = koinViewModel()
    val state by model.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(refresh, state is NotesState.Content) {
        if (refresh && state is NotesState.Content) {
            onRefreshed()
            model.dispatch(NotesIntent.Notebook.Refresh)
        }
    }
    NotesDestination(model, onNavigate) { state, send ->
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(isRefreshing = state.searchLoading,
            onRefresh = { send(NotesIntent.Notebook.Refresh) }) { NotesListBody(state, send) }
    }
}
