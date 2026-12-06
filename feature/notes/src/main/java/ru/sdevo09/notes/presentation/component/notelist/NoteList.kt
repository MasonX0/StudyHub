package ru.sdevo09.notes.presentation.component.notelist
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.notes.R as FeatureStrings
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import ru.sdevo09.design_system.component.molecule.search.NoResults
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.molecule.search.SearchField
import ru.sdevo09.design_system.component.molecule.search.SearchFieldIntent
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.presentation.component.notecard.NoteCard
import ru.sdevo09.notes.presentation.component.notecard.NoteCardIntent
import ru.sdevo09.notes.presentation.model.NotesIntent

@Composable
internal fun NoteList(state: NoteListState, onIntent: (NotesIntent) -> Unit, modifier: Modifier = Modifier) {
    var searching by rememberSaveable { mutableStateOf(state.query.isNotBlank()) }
    val closeSearch = {
        searching = false
        onIntent(NotesIntent.Notebook.Search(""))
    }
    BackHandler(enabled = searching && state.selectedNoteIds.isEmpty(), onBack = closeSearch)
    val display = state.toDisplay(LocalContext.current.resources)
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val shapes = AshinaTheme.shape
    Box(modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(spacing.s300),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = spacing.s1200)) {
            item {
                Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
                    ActionIcon(ActionIconState(R.drawable.ic_studyhub_back, stringResource(StudyStrings.string.studyhub_common_back)),
                        onIntent = { if (searching) closeSearch() else onIntent(NotesIntent.Navigation.Back) })
                    if (searching) {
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
                            onIntent = { searching = true })
                    }
                }
            }
            if (!searching) item {
                Row(Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                    Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(spacing.s100)) {
                        display.topics.forEach { choice ->
                            Pill(choice.pill, onIntent = { onIntent(NotesIntent.Notebook.FilterTopic(choice.topic?.id)) })
                        }
                    }
                    display.topics.firstOrNull { it.topic?.id == state.selectedTopicId }?.topic?.let { topic ->
                        ActionIcon(ActionIconState(R.drawable.ic_studyhub_edit, stringResource(FeatureStrings.string.notes_edit_topic), ActionIconStyle.Subtle),
                            { onIntent(NotesIntent.Topics.OpenTopic(topic)) })
                    }
                    ActionIcon(ActionIconState(R.drawable.ic_studyhub_topic_create, stringResource(FeatureStrings.string.notes_create_topic), ActionIconStyle.Subtle),
                        { onIntent(NotesIntent.Topics.OpenTopic(null)) })
                }
            }
            if (state.selectedNoteIds.isNotEmpty()) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                        Pill(PillState(stringResource(FeatureStrings.string.notes_assign_topic)),
                            onIntent = { onIntent(NotesIntent.Selection.AssignSelectedNotes) })
                        if (state.selectedTopicId != null) {
                            ActionIcon(ActionIconState(R.drawable.ic_studyhub_unpin, stringResource(FeatureStrings.string.remove_from_topic)),
                                { onIntent(NotesIntent.Notebook.SetNoteTopic(null)) })
                        }
                        Pill(PillState(stringResource(FeatureStrings.string.notes_cancel_selection)),
                            onIntent = { onIntent(NotesIntent.Selection.ClearNoteSelection) })
                    }
                }
            }
            display.empty?.let { message ->
                item {
                    if (searching && state.query.isNotBlank() && !state.failed) {
                        NoResults(message, stringResource(FeatureStrings.string.notes_search_help))
                    } else {
                        Text(message, color = colors.text.secondary, style = typography.body.regular)
                    }
                }
            }
            items(display.notes, key = { it.note.id }) { row ->
                if (row.startsUnpinnedGroup) {
                    Box(Modifier.fillMaxWidth().padding(bottom = spacing.s300), contentAlignment = Alignment.Center) {
                        EditorActionSurface()
                    }
                }
                if (state.selectedNoteIds.isEmpty()) {
                    NoteCard(row.card, onIntent = { event ->
                        when (event) {
                            NoteCardIntent.Open -> onIntent(NotesIntent.Notebook.OpenNote(row.note))
                            NoteCardIntent.ShowMenu -> onIntent(NotesIntent.Notebook.ShowNoteMenu(row.note.id))
                        }
                    })
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                        val selected = row.note.id in state.selectedNoteIds
                        Pill(PillState(
                            stringResource(if (selected) FeatureStrings.string.notes_selected else FeatureStrings.string.notes_select),
                            interaction = if (selected) InteractionState.Selected else InteractionState.Default,
                        ), onIntent = { onIntent(NotesIntent.Selection.ToggleNoteSelection(row.note.id)) })
                        NoteCard(row.card, modifier = Modifier.weight(1f),
                            onIntent = { onIntent(NotesIntent.Selection.ToggleNoteSelection(row.note.id)) })
                    }
                }
            }
        }
        if (!searching) {
            ActionIcon(ActionIconState(R.drawable.ic_studyhub_notes_new,
                stringResource(FeatureStrings.string.notes_create_note), ActionIconStyle.Accent, squared = true),
                { onIntent(NotesIntent.Notebook.OpenNote(null)) },
                Modifier.align(Alignment.BottomEnd).padding(bottom = 39.dp).size(spacing.s1200)
                    .shadow(6.dp, RoundedCornerShape(shapes.medium)))
        }
    }
}

@Preview(widthDp = 350, heightDp = 420, showBackground = true)
@Composable
private fun NoteListPreview() {
    AshinaTheme { NoteList(NoteListState(Notebook(emptyList(), emptyList()), "", null), onIntent = {}) }
}
