// Назначение: Маршрут редактирования темы получает собственную ViewModel из Koin.
package ru.sdevo09.notes.presentation.screen.topiceditor

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.notes.presentation.screen.topiceditor.components.notescontent.TopicEditorBody
import ru.sdevo09.notes.presentation.screen.shared.*
import ru.sdevo09.notes.presentation.screen.shared.NotesDestination
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect

@Composable
fun TopicEditorScreen(onNavigate: (NotesEffect.Navigation) -> Unit) {
    val model: TopicEditorViewModel = koinViewModel()
    NotesDestination(model, onNavigate) { state, send ->
        TopicEditorBody(state, send, Modifier.padding(AshinaTheme.spacing.s500))
    }
}
