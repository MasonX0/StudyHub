package ru.sdevo09.notes.presentation.component.editorheader
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconState
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus

internal data class NoteEditorHeaderDisplay(
    val save: SaveIconState,
    val delete: ActionIconState?,
)

internal fun NoteEditorHeaderState.toDisplay(localized: Resources) = NoteEditorHeaderDisplay(
    save = SaveIconState(SaveIconStatus.Ready, canSave),
    delete = ActionIconState(R.drawable.ic_studyhub_note_action_delete, localized.getString(StudyLocale.string.studyhub_common_remove), ActionIconStyle.Accent,
        interaction = if (canDelete) InteractionState.Default else InteractionState.Disabled, squared = true)
        .takeIf { showDelete },
)
