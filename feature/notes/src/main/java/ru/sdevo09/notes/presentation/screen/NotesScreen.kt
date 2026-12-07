package ru.sdevo09.notes.presentation.screen
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.notes.R as FeatureStrings
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.sdevo09.design_system.component.organism.navigation.ScreenSlide
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.molecule.navigation.BackTitleBar
import ru.sdevo09.design_system.component.molecule.navigation.BackTitleBarState
import ru.sdevo09.notes.presentation.component.notescontent.NotesContent
import ru.sdevo09.notes.presentation.component.NotesEffectHandler
import ru.sdevo09.notes.presentation.model.NotesIntent
import ru.sdevo09.notes.presentation.model.NotesState
import ru.sdevo09.notes.presentation.viewmodel.NotesViewModel

/** Displays the notebook or a lesson-linked note editor. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(lessonId: String?, noteId: String? = null, userId: String, lessonTitle: String? = null, createNote: Boolean = false, onBack: () -> Unit) {
    val themeSpacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val viewModel: NotesViewModel = koinViewModel { parametersOf(lessonId.orEmpty(), noteId.orEmpty(), userId, lessonTitle.orEmpty(), createNote) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val send = viewModel::dispatch
    val back = { send(NotesIntent.Navigation.Back) }
    BackHandler(onBack = back)
    var previous by remember { mutableStateOf<NotesState.Content?>(null) }
    val current = state
    val content = current as? NotesState.Content
    SideEffect { if (content != null) previous = content }
    ScreenSlide(NotesScreenFrame(current, content ?: previous), depth = { it.depth }, screenKey = { it.key }) { frame ->
        val isList = frame.content?.let { it.note == null && it.topic == null } == true
        Column(Modifier.fillMaxSize().background(colors.background.secondary)
            .padding(horizontal = if (isList && frame.state is NotesState.Content) themeSpacing.s0 else themeSpacing.s500, vertical = if (isList) themeSpacing.s0 else themeSpacing.s500)) {
            if (frame.state !is NotesState.Content) {
                BackTitleBar(BackTitleBarState(""), onIntent = { back() })
            }
            when (val current = frame.state) {
                NotesState.Loading -> LoadingSkeleton(LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading)))
                is NotesState.Error -> {
                    Text(stringResource(FeatureStrings.string.notes_load_failed))
                    PrimaryButton(PrimaryButtonState(stringResource(StudyStrings.string.studyhub_common_retry)), { send(NotesIntent.Navigation.Retry) })
                }
                is NotesState.Content -> if (current.note == null && current.topic == null) {
                    androidx.compose.material3.pulltorefresh.PullToRefreshBox(isRefreshing = current.searchLoading,
                        onRefresh = { send(NotesIntent.Notebook.Refresh) }) { NotesContent(current, send) }
                } else NotesContent(current, send)
            }
        }
    }
    NotesEffectHandler(viewModel.effects, content?.overlay, viewModel::lessonOptions, send, onBack)
}

private data class NotesScreenFrame(val state: NotesState, val content: NotesState.Content?) {
    val depth: Int get() = when {
        content?.block != null -> if (content.viewing) 2 else 3
        content?.note != null -> if (content.viewing) 1 else 2
        content?.topic != null -> 1
        else -> 0
    }
    val key: Any get() = listOf(content?.note != null, content?.topic?.id, content?.block?.id, content?.viewing == true)
}