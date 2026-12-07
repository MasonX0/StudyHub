// Назначение: Компонент интерфейса NoteListHeader для блокнота.
package ru.sdevo09.notes.presentation.screen.noteslist.components.notelist

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.molecule.search.SearchField
import ru.sdevo09.design_system.component.molecule.search.SearchFieldIntent
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.notes.R as FeatureStrings
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.presentation.screen.noteslist.components.notecontextmenu.*
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteListDisplay
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteListState
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.utils.pinTargetFor

@Composable
internal fun NoteListHeader(
    state: NoteListState,
    display: NoteListDisplay,
    searching: Boolean,
    onSearch: () -> Unit,
    closeSearch: () -> Unit,
    onSort: () -> Unit,
    onIntent: (NotesIntent) -> Unit,
) {
    val selecting = state.selectedNoteIds.isNotEmpty()
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    Column(Modifier.fillMaxWidth().padding(horizontal = spacing.s500),
        verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
            Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
                ActionIcon(ActionIconState(R.drawable.ic_studyhub_back, stringResource(StudyStrings.string.studyhub_common_back)),
                    onIntent = { if (searching && !selecting) closeSearch() else onIntent(NotesIntent.Navigation.Back) })
                if (selecting) {
                    Text(if (state.assigningTopic) stringResource(FeatureStrings.string.notes_assign_topic)
                        else stringResource(FeatureStrings.string.notes_selection_count, state.selectedNoteIds.size),
                        Modifier.weight(1f), color = colors.text.primary, style = typography.title.emphasized)
                    if (!state.assigningTopic) {
                        state.data.pinTargetFor(state.selectedNoteIds)?.let { pin ->
                            ActionIcon(
                                ActionIconState(
                                    if (pin) R.drawable.ic_studyhub_pin else R.drawable.ic_studyhub_unpin,
                                    stringResource(if (pin) StudyStrings.string.studyhub_common_pin else StudyStrings.string.studyhub_common_unpin),
                                ),
                                onIntent = { onIntent(NotesIntent.Selection.SetPinned(pin)) },
                            )
                        }
                        ActionIcon(ActionIconState(R.drawable.ic_studyhub_chat_assign_topic, stringResource(FeatureStrings.string.notes_assign_topic)),
                            { onIntent(NotesIntent.Selection.AssignSelectedNotes) })
                        if (state.selectedTopicId != null) {
                            ActionIcon(ActionIconState(R.drawable.ic_studyhub_chat_deassign_topic, stringResource(FeatureStrings.string.remove_from_topic)),
                                { onIntent(NotesIntent.Notebook.SetNoteTopic(null)) })
                        }
                    }
                } else if (searching) {
                    SearchField(SearchFieldState(state.query, stringResource(FeatureStrings.string.notes_search_hint),
                        showClose = state.query.isNotEmpty()), autoFocus = true, modifier = Modifier.weight(1f), onIntent = { event ->
                        when (event) {
                            is SearchFieldIntent.Change -> onIntent(NotesIntent.Notebook.Search(event.query))
                            SearchFieldIntent.Close -> onIntent(NotesIntent.Notebook.Search(""))
                            SearchFieldIntent.Submit -> onIntent(NotesIntent.Notebook.Search(state.query))
                        }
                    })
                } else {
                    Text(stringResource(FeatureStrings.string.notes_my_notes), Modifier.weight(1f).padding(start = 13.dp),
                        color = colors.text.primary, style = typography.title.emphasized)
                    ActionIcon(ActionIconState(R.drawable.ic_studyhub_notes_search,
                        stringResource(StudyStrings.string.studyhub_common_search), ActionIconStyle.Accent, squared = true),
                        onIntent = { onSearch() })
                }
            }
        if (!searching || selecting) {
            Row(Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                Row(Modifier.weight(1f)
                    .border(AshinaTheme.stroke.small, if (state.assigningTopic) colors.other.accentPrimary else colors.other.noteLowBackground, CircleShape)
                    .horizontalScroll(rememberScrollState()).padding(horizontal = spacing.s100),
                    horizontalArrangement = Arrangement.spacedBy(spacing.s100)) {
                    display.topics.forEach { choice ->
                        Pill(choice.pill.copy(interaction = if (selecting && !state.assigningTopic) InteractionState.Disabled else choice.pill.interaction),
                            onIntent = {
                                onIntent(if (state.assigningTopic) NotesIntent.Notebook.SetNoteTopic(choice.topic?.id)
                                    else NotesIntent.Notebook.FilterTopic(choice.topic?.id))
                            },
                            onLongClick = choice.topic?.takeUnless { selecting }?.let { topic ->
                                { onIntent(NotesIntent.Topics.OpenTopic(topic)) }
                            })
                    }
                }
                if (!selecting || state.assigningTopic) {
                    ActionIcon(ActionIconState(R.drawable.ic_studyhub_topic_create, stringResource(FeatureStrings.string.notes_create_topic), ActionIconStyle.Subtle),
                        { onIntent(NotesIntent.Topics.OpenTopic(null)) })
                }
                if (!selecting) {
                    ActionIcon(ActionIconState(R.drawable.ic_studyhub_chat_filter_sort, stringResource(StudyStrings.string.studyhub_common_sort), ActionIconStyle.Subtle),
                        { onSort() })
                }
            }
        }
    }
}
