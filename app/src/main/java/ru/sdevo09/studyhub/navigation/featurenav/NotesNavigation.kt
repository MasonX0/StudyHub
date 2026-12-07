// Назначение: Четыре маршрута блокнота принимают идентификаторы и обновляют предыдущий экран после возврата.
package ru.sdevo09.studyhub.navigation.featurenav

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.*
import androidx.navigation.navigation
import kotlinx.serialization.Serializable
import ru.sdevo09.notes.presentation.screen.noteeditor.NoteEditorScreen
import ru.sdevo09.notes.presentation.screen.noteslist.NotesListScreen
import ru.sdevo09.notes.presentation.screen.noteviewer.NoteViewerScreen
import ru.sdevo09.notes.presentation.screen.topiceditor.TopicEditorScreen
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect
import ru.sdevo09.studyhub.navigation.routes.NotesRoute

@Serializable private data object NotesGraph
@Serializable private data object NotesListRoute
@Serializable private data class NoteViewerRoute(val noteId: String, val openPersonalEditor: Boolean = false)
@Serializable private data class NoteEditorRoute(val noteId: String? = null, val topicId: String? = null,
    val lessonId: String? = null, val lessonTitle: String? = null, val pickLesson: Boolean = false)
@Serializable private data class TopicEditorRoute(val topicId: String? = null)

@Composable
internal fun NotesNavigation(route: NotesRoute, userId: String, onExit: () -> Unit) {
    val controller = rememberNavController()
    val start: Any = remember(route) {
        when {
            route.noteId != null -> NoteViewerRoute(route.noteId, openPersonalEditor = true)
            route.createNote || route.lessonId != null -> NoteEditorRoute(lessonId = route.lessonId, lessonTitle = route.lessonTitle)
            else -> NotesListRoute
        }
    }
    val navigate: (NotesEffect.Navigation) -> Unit = { event ->
        when (event) {
            NotesEffect.NavigateBack, NotesEffect.Deleted -> {
                if (event == NotesEffect.Deleted && controller.previousBackStackEntry?.destination?.hasRoute<NoteViewerRoute>() == true) {
                    controller.popBackStack()
                }
                val previous = controller.previousBackStackEntry
                if (previous == null) onExit() else {
                    previous.savedStateHandle["refresh"] = true
                    controller.popBackStack()
                }
            }
            is NotesEffect.OpenEditor -> controller.navigate(NoteEditorRoute(event.noteId, event.topicId, pickLesson = event.pickLesson)) {
                if (event.replaceViewer) popUpTo<NoteViewerRoute> { inclusive = true }
                launchSingleTop = true
            }
            is NotesEffect.OpenViewer -> controller.navigate(NoteViewerRoute(event.noteId)) { launchSingleTop = true }
            is NotesEffect.OpenTopic -> controller.navigate(TopicEditorRoute(event.topicId)) { launchSingleTop = true }
        }
    }
    NavHost(controller, startDestination = NotesGraph) {
        navigation<NotesGraph>(startDestination = start) {
            composable<NotesListRoute> { entry ->
                val refresh by entry.savedStateHandle.getStateFlow("refresh", false).collectAsStateWithLifecycle()
                NotesListScreen(refresh, { entry.savedStateHandle["refresh"] = false }, navigate)
            }
            composable<NoteViewerRoute> { entry ->
                val refresh by entry.savedStateHandle.getStateFlow("refresh", false).collectAsStateWithLifecycle()
                NoteViewerScreen(refresh, { entry.savedStateHandle["refresh"] = false }, navigate)
            }
            composable<NoteEditorRoute> { NoteEditorScreen(userId, navigate) }
            composable<TopicEditorRoute> { TopicEditorScreen(navigate) }
        }
    }
}
