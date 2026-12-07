package ru.sdevo09.notes.presentation.component.notelist

import ru.sdevo09.notes.presentation.model.NoteSort
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.notes.R as FeatureStrings
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.presentation.component.notecontextmenu.*
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader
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
import ru.sdevo09.notes.presentation.model.pinTargetFor

@Composable
internal fun NoteList(state: NoteListState, onIntent: (NotesIntent) -> Unit, modifier: Modifier = Modifier) {
    var searching by rememberSaveable { mutableStateOf(state.query.isNotBlank()) }
    var menuId by rememberSaveable { mutableStateOf<String?>(null) }
    var sorting by rememberSaveable { mutableStateOf(false) }
    val selecting = state.selectedNoteIds.isNotEmpty()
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
    if (sorting) {
        AshinaSheet(AshinaSheetState(true), onIntent = { sorting = false }) {
            SheetCloseHeader(stringResource(StudyStrings.string.studyhub_common_sort), onIntent = { sorting = false })
            NoteSort.entries.forEach { sort ->
                val label = when (sort) {
                    NoteSort.Newest -> StudyStrings.string.studyhub_common_newest
                    NoteSort.Oldest -> StudyStrings.string.studyhub_common_oldest
                    NoteSort.Title -> FeatureStrings.string.notes_sort_title
                }
                Pill(PillState(stringResource(label), interaction = if (state.sort == sort) InteractionState.Selected else InteractionState.Default),
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.s100),
                    onIntent = {
                        sorting = false
                        onIntent(NotesIntent.Notebook.SetSort(sort))
                    })
            }
        }
    }
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = spacing.s500), verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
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
                            onIntent = { searching = true })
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
                            { sorting = true })
                    }
                }
            }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.s300),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = spacing.s1200)) {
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
                val note = row.note
                val personal = note.authorRole == NoteAuthorRole.Personal
                Box {
                    NoteCard(row.card, selection = (note.id in state.selectedNoteIds).takeIf { selecting && personal },
                        onIntent = { event ->
                            when {
                                state.assigningTopic -> Unit
                                selecting && personal -> onIntent(NotesIntent.Selection.ToggleNoteSelection(note.id))
                                selecting -> Unit
                                event == NoteCardIntent.ShowMenu -> menuId = note.id
                                else -> onIntent(NotesIntent.Notebook.OpenNote(note))
                            }
                        })
                    if (menuId == note.id) {
                        NoteContextMenu(NoteContextMenuState(note.pinned, canDetach = state.selectedTopicId != null, personal = personal)) { action ->
                            menuId = null
                            when (action) {
                                NoteContextMenuIntent.Select -> onIntent(NotesIntent.Selection.ToggleNoteSelection(note.id))
                                NoteContextMenuIntent.Assign -> onIntent(NotesIntent.Selection.AssignNote(note.id))
                                NoteContextMenuIntent.Pin -> onIntent(NotesIntent.Notebook.SetPinned(note.id, !note.pinned))
                                NoteContextMenuIntent.Edit -> onIntent(NotesIntent.Notebook.OpenNote(note, edit = true))
                                NoteContextMenuIntent.Delete -> onIntent(NotesIntent.Navigation.ConfirmDeletion(NotesIntent.Delete.DeleteNote(note.id)))
                                NoteContextMenuIntent.RemoveFromTopic -> onIntent(NotesIntent.Notebook.RemoveFromTopic(note.id))
                                NoteContextMenuIntent.Dismiss -> Unit
                            }
                        }
                    }
                }
            }
            }
        }
        if (!searching && !selecting) {
            ActionIcon(ActionIconState(R.drawable.ic_studyhub_notes_new,
                stringResource(FeatureStrings.string.notes_create_note), ActionIconStyle.Accent, squared = true),
                { onIntent(NotesIntent.Notebook.OpenNote(null)) },
                Modifier.align(Alignment.BottomEnd).padding(end = spacing.s500, bottom = 39.dp).size(spacing.s1200)
                    .shadow(6.dp, RoundedCornerShape(shapes.medium)))
        }
        if (menuId != null) {
            Box(Modifier.matchParentSize().background(colors.other.brandNavy.copy(alpha = .22f)))
        }
    }
}

@Preview(widthDp = 350, heightDp = 420, showBackground = true)
@Composable
private fun NoteListPreview() {
    AshinaTheme { NoteList(NoteListState(Notebook(emptyList(), emptyList()), "", null), onIntent = {}) }
}
