// Назначение: Показывает диалоги блокнота и передаёт навигационные эффекты владельцу маршрута.
package ru.sdevo09.notes.presentation.screen.shared.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.design_system.component.molecule.feedbacktoast.TransientFeedbackToast
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialog
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogIntent
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogState
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState
import ru.sdevo09.design_system.effect.EffectHandler
import ru.sdevo09.notes.presentation.screen.noteeditor.components.blockpicker.NoteBlockPicker
import ru.sdevo09.notes.presentation.screen.noteeditor.components.notelessonpicker.NoteLessonPicker
import ru.sdevo09.notes.presentation.screen.shared.model.NoteBlockPickerIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NoteBlockPickerState
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesOverlay
import ru.sdevo09.design_system.R as StudyLocale

@Composable
internal fun NotesEffectHandler(effects: Flow<NotesEffect>, active: NotesOverlay?,
                                loadLessons: suspend (java.time.LocalDate) -> List<ru.sdevo09.notes.domain.model.NoteLessonOption>, onIntent: (NotesIntent) -> Unit, onNavigate: (NotesEffect.Navigation) -> Unit) {
    val dismiss = { onIntent(NotesIntent.Navigation.DismissOverlay) }
    var feedback by remember { mutableStateOf<NotesEffect.Feedback?>(null, neverEqualPolicy()) }
    var sequence by remember { mutableIntStateOf(0) }
    EffectHandler(effects) { effect ->
        when (effect) {
            is NotesEffect.Navigation -> onNavigate(effect)
            is NotesEffect.Feedback -> { feedback = effect; sequence++ }
        }
    }
    feedback?.let { notice ->
        key(sequence) {
            TransientFeedbackToast(notice.error ?: stringResource(StudyLocale.string.studyhub_common_saved)) { feedback = null }
        }
    }
    when (val overlay = active) {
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
        null -> Unit
    }
}
