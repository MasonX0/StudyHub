// Назначение: Преобразование данных для интерфейса NoteEditorHeaderUtils для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.utils

import android.content.res.Resources
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.notes.presentation.screen.shared.model.NoteEditorHeaderDisplay
import ru.sdevo09.notes.presentation.screen.shared.model.NoteEditorHeaderState
import ru.sdevo09.design_system.R as StudyLocale

internal fun NoteEditorHeaderState.toDisplay(localized: Resources) = NoteEditorHeaderDisplay(
    save = SaveIconState(saveStatus, canSave),
    delete = ActionIconState(
        R.drawable.ic_studyhub_note_action_delete,
        localized.getString(StudyLocale.string.studyhub_common_remove),
        ActionIconStyle.Accent,
        interaction = if (canDelete) InteractionState.Default else InteractionState.Disabled,
        squared = true
    )
        .takeIf { showDelete },
)
