// Назначение: Компонент интерфейса NoteList для блокнота.
package ru.sdevo09.notes.presentation.screen.noteslist.components.notelist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.molecule.search.NoResults
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.notes.R as FeatureStrings
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.presentation.screen.noteslist.components.notecard.NoteCard
import ru.sdevo09.notes.presentation.screen.noteslist.components.notecontextmenu.*
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteCardIntent
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteContextMenuIntent
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteContextMenuState
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteListState
import ru.sdevo09.notes.presentation.screen.noteslist.utils.toDisplay
import ru.sdevo09.notes.presentation.screen.shared.NotebookScaffold
import ru.sdevo09.notes.presentation.screen.shared.model.NoteSort
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent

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
        NotebookScaffold(header = {
            NoteListHeader(state, display, searching, onSearch = { searching = true }, closeSearch = closeSearch,
                onSort = { sorting = true }, onIntent = onIntent)
        }) { body ->
            LazyColumn(body.padding(horizontal = spacing.s500, vertical = spacing.s300), verticalArrangement = Arrangement.spacedBy(spacing.s300),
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
