// Назначение: Обработка загрузки, ошибок, возврата и эффектов маршрутов блокнота.
package ru.sdevo09.notes.presentation.screen.shared

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState
import ru.sdevo09.design_system.component.molecule.navigation.BackTitleBar
import ru.sdevo09.design_system.component.molecule.navigation.BackTitleBarState
import ru.sdevo09.notes.domain.model.NoteLessonOption
import ru.sdevo09.notes.presentation.screen.shared.components.NotesEffectHandler
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.notes.R as FeatureStrings

@Composable
internal fun NotesDestination(
    model: NotebookViewModel,
    onNavigate: (NotesEffect.Navigation) -> Unit,
    loadLessons: suspend (java.time.LocalDate) -> List<NoteLessonOption> = { emptyList() },
    content: @Composable (NotesState.Content, (NotesIntent) -> Unit) -> Unit,
) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val current = state
    val send = model::dispatch
    val back = { send(NotesIntent.Navigation.Back) }
    BackHandler(onBack = back)
    when (current) {
        is NotesState.Content -> content(current, send)
        else -> NotebookScaffold(header = { BackTitleBar(BackTitleBarState(""), onIntent = { back() }) }) { body ->
            Column(body.padding(AshinaTheme.spacing.s500)) {
                if (current is NotesState.Error) {
                    Text(stringResource(FeatureStrings.string.notes_load_failed))
                    PrimaryButton(PrimaryButtonState(stringResource(StudyStrings.string.studyhub_common_retry)),
                        { send(NotesIntent.Navigation.Retry) })
                } else LoadingSkeleton(LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading)))
            }
        }
    }
    NotesEffectHandler(model.effects, (current as? NotesState.Content)?.overlay, loadLessons, send, onNavigate)
}
