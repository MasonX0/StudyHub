package ru.sdevo09.notes.presentation.component

import androidx.compose.runtime.*
import ru.sdevo09.design_system.component.molecule.feedbacktoast.TransientFeedbackToast

import ru.sdevo09.notes.presentation.component.notecontextmenu.NoteContextMenu
import ru.sdevo09.notes.presentation.component.notecontextmenu.NoteContextMenuIntent
import ru.sdevo09.notes.presentation.component.notecontextmenu.NoteContextMenuState
import ru.sdevo09.notes.presentation.component.notelessonpicker.NoteLessonPicker
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialog
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogIntent
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogState
import ru.sdevo09.design_system.effect.EffectHandler
import ru.sdevo09.notes.presentation.component.topicpicker.NoteTopicPicker
import ru.sdevo09.notes.presentation.component.topicpicker.NoteTopicPickerIntent
import ru.sdevo09.notes.presentation.component.topicpicker.NoteTopicPickerState
import ru.sdevo09.notes.presentation.component.blockpicker.NoteBlockPicker
import ru.sdevo09.notes.presentation.component.blockpicker.NoteBlockPickerIntent
import ru.sdevo09.notes.presentation.component.blockpicker.NoteBlockPickerState
import ru.sdevo09.notes.presentation.model.NotesEffect
import ru.sdevo09.notes.presentation.model.NotesOverlay
import ru.sdevo09.notes.presentation.model.NotesIntent

@Composable
internal fun NotesEffectHandler(effects: Flow<NotesEffect>, active: NotesOverlay?,
    loadLessons: suspend (java.time.LocalDate) -> List<ru.sdevo09.notes.domain.model.NoteLessonOption>, onIntent: (NotesIntent) -> Unit, onBack: () -> Unit) {
    val dismiss = { onIntent(NotesIntent.Navigation.DismissOverlay) }
    var feedback by remember { mutableStateOf<NotesEffect.Feedback?>(null, neverEqualPolicy()) }
    var sequence by remember { mutableIntStateOf(0) }
    EffectHandler(effects) { effect ->
        when (effect) {
            NotesEffect.NavigateBack -> onBack()
            is NotesEffect.Feedback -> { feedback = effect; sequence++ }
        }
    }
    feedback?.let { notice ->
        key(sequence) {
            TransientFeedbackToast(notice.error ?: stringResource(StudyLocale.string.studyhub_common_saved)) { feedback = null }
        }
    }
    when (val overlay = active) {
        is NotesOverlay.NoteMenu -> NoteContextMenu(NoteContextMenuState(overlay.note.pinned, canDetach = overlay.canDetach), onIntent = { intent ->
            dismiss()
            when (intent) {
                NoteContextMenuIntent.Delete -> onIntent(NotesIntent.Navigation.ConfirmDeletion(NotesIntent.Delete.DeleteNote(overlay.note.id)))
                NoteContextMenuIntent.Pin -> onIntent(NotesIntent.Notebook.SetPinned(overlay.note.id, !overlay.note.pinned))
                NoteContextMenuIntent.Edit -> onIntent(NotesIntent.Notebook.OpenNote(overlay.note, edit = true))
                NoteContextMenuIntent.RemoveFromTopic -> onIntent(NotesIntent.Notebook.RemoveFromTopic(overlay.note.id))
                NoteContextMenuIntent.Select -> onIntent(NotesIntent.Selection.ToggleNoteSelection(overlay.note.id))
                NoteContextMenuIntent.Dismiss -> Unit
            }
        })
        NotesOverlay.ConfirmDiscard -> ConfirmationDialog(
            state = ConfirmationDialogState(
                stringResource(StudyLocale.string.studyhub_notes_discard_question),
                null,
                stringResource(StudyLocale.string.studyhub_notes_discard),
            ),
            onIntent = { intent ->
                dismiss()
                if (intent == ConfirmationDialogIntent.Confirm) onIntent(NotesIntent.Navigation.Close)
            },
        )
        is NotesOverlay.ConfirmDelete -> {
            val description = stringResource(StudyLocale.string.studyhub_common_note_delete_topic_description)
                .takeIf { overlay.action is NotesIntent.Delete.DeleteTopic }
            ConfirmationDialog(
                state = ConfirmationDialogState(stringResource(StudyLocale.string.studyhub_common_remove_question), description, stringResource(StudyLocale.string.studyhub_common_remove)),
                onIntent = { intent ->
                    dismiss()
                    if (intent == ConfirmationDialogIntent.Confirm) onIntent(overlay.action)
                },
            )
        }
        is NotesOverlay.PickLesson -> AshinaSheet(AshinaSheetState(true), onIntent = { dismiss() }) {
            NoteLessonPicker(loadLessons, overlay.attached, onClose = dismiss, onConfirm = {
                dismiss()
                onIntent(NotesIntent.Editor.SetNoteLesson(it))
            })
        }
        is NotesOverlay.PickEmoji -> {
            val select: (String?) -> Unit = { emoji ->
                onIntent(NotesIntent.Editor.SelectEmoji(emoji))
            }
            ru.sdevo09.design_system.component.organism.emojipicker.EmojiPickerSheet(
                title = stringResource(StudyLocale.string.studyhub_common_emoji),
                onClear = if (overlay.selected != null) ({ select(null) }) else null,
                onDismiss = dismiss, onSelect = select,
            )
        }
        NotesOverlay.PickBlock -> AshinaSheet(AshinaSheetState(true), onIntent = { dismiss() }) {
            NoteBlockPicker(NoteBlockPickerState(), onIntent = { intent ->
                dismiss()
                if (intent == NoteBlockPickerIntent.AddText) onIntent(NotesIntent.Blocks.OpenBlock(null))
            })
        }
        is NotesOverlay.PickTopic -> AshinaSheet(AshinaSheetState(true), onIntent = { dismiss() }) {
            NoteTopicPicker(NoteTopicPickerState(
                listOf(stringResource(StudyLocale.string.studyhub_common_general) to null) + overlay.options,
                overlay.selectedId,
            ), onIntent = { intent ->
                dismiss()
                if (intent is NoteTopicPickerIntent.Select) onIntent(NotesIntent.Notebook.SetNoteTopic(intent.id))
            })
        }
        null -> Unit
    }
}
