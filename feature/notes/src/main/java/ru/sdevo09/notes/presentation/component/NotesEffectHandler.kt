package ru.sdevo09.notes.presentation.component
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import ru.sdevo09.notes.presentation.component.emojipicker.NoteEmojiPicker
import ru.sdevo09.notes.presentation.component.emojipicker.NoteEmojiPickerIntent
import ru.sdevo09.notes.presentation.component.emojipicker.NoteEmojiPickerState
import ru.sdevo09.notes.presentation.model.NotesEffect
import ru.sdevo09.notes.presentation.model.NotesIntent

@Composable
internal fun NotesEffectHandler(effects: Flow<NotesEffect>, onIntent: (NotesIntent) -> Unit, onBack: () -> Unit) {
    var active by remember { mutableStateOf<NotesEffect?>(null) }
    val dismiss = { onIntent(NotesIntent.DismissOverlay) }
    EffectHandler(effects) { effect ->
        when (effect) {
            NotesEffect.ConfirmDiscard, is NotesEffect.ConfirmDelete, is NotesEffect.PickTopic, NotesEffect.PickBlock, is NotesEffect.PickLesson, is NotesEffect.PickEmoji, is NotesEffect.NoteMenu -> active = effect
            NotesEffect.DismissOverlay -> active = null
            NotesEffect.NavigateBack -> onBack()
        }
    }
    when (val overlay = active) {
        is NotesEffect.NoteMenu -> NoteContextMenu(NoteContextMenuState(overlay.note.pinned), onIntent = { intent ->
            dismiss()
            when (intent) {
                NoteContextMenuIntent.Delete -> onIntent(NotesIntent.AskDelete(NotesIntent.DeleteNote(overlay.note.id)))
                NoteContextMenuIntent.Pin -> onIntent(NotesIntent.PinNote(overlay.note.id, !overlay.note.pinned))
                NoteContextMenuIntent.Edit -> onIntent(NotesIntent.OpenNote(overlay.note, edit = true))
                NoteContextMenuIntent.Select -> onIntent(NotesIntent.ToggleNoteSelection(overlay.note.id))
                NoteContextMenuIntent.Dismiss -> Unit
            }
        })
        NotesEffect.ConfirmDiscard -> ConfirmationDialog(
            state = ConfirmationDialogState(
                stringResource(StudyLocale.string.studyhub_notes_discard_question),
                null,
                stringResource(StudyLocale.string.studyhub_notes_discard),
            ),
            onIntent = { intent ->
                dismiss()
                if (intent == ConfirmationDialogIntent.Confirm) onIntent(NotesIntent.Close)
            },
        )
        is NotesEffect.ConfirmDelete -> {
            val description = stringResource(StudyLocale.string.studyhub_common_note_delete_topic_description)
                .takeIf { overlay.action is NotesIntent.DeleteTopic }
            ConfirmationDialog(
                state = ConfirmationDialogState(stringResource(StudyLocale.string.studyhub_common_remove_question), description, stringResource(StudyLocale.string.studyhub_common_remove)),
                onIntent = { intent ->
                    dismiss()
                    if (intent == ConfirmationDialogIntent.Confirm) onIntent(overlay.action)
                },
            )
        }
        is NotesEffect.PickLesson -> AshinaSheet(AshinaSheetState(true), onIntent = { dismiss() }) {
            NoteLessonPicker(overlay.load, overlay.attached, onClose = dismiss, onConfirm = {
                dismiss()
                onIntent(NotesIntent.SetNoteLesson(it))
            })
        }
        is NotesEffect.PickEmoji -> AshinaSheet(AshinaSheetState(true), onIntent = { dismiss() }) {
            NoteEmojiPicker(NoteEmojiPickerState(overlay.selected), onIntent = { intent ->
                dismiss()
                if (intent is NoteEmojiPickerIntent.Select) onIntent(NotesIntent.EditBlockEmoji(intent.emoji.orEmpty()))
            })
        }
        NotesEffect.PickBlock -> AshinaSheet(AshinaSheetState(true), onIntent = { dismiss() }) {
            NoteBlockPicker(NoteBlockPickerState(), onIntent = { intent ->
                dismiss()
                if (intent == NoteBlockPickerIntent.AddText) onIntent(NotesIntent.OpenBlock(null))
            })
        }
        is NotesEffect.PickTopic -> AshinaSheet(AshinaSheetState(true), onIntent = { dismiss() }) {
            NoteTopicPicker(NoteTopicPickerState(
                listOf(stringResource(StudyLocale.string.studyhub_common_general) to null) + overlay.options,
                overlay.selectedId,
            ), onIntent = { intent ->
                dismiss()
                if (intent is NoteTopicPickerIntent.Select) onIntent(NotesIntent.SetNoteTopic(intent.id))
            })
        }
        else -> Unit
    }
}
