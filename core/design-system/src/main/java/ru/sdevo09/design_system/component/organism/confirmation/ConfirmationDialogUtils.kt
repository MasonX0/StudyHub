package ru.sdevo09.design_system.component.organism.confirmation
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.design_system.component.atom.dialogaction.DialogActionState
import ru.sdevo09.design_system.component.atom.dialogaction.DialogActionTone
import ru.sdevo09.design_system.component.molecule.dialogactions.DialogActionsState

internal fun ConfirmationDialogState.toActions(localized: Resources) = DialogActionsState(
    cancel = DialogActionState(localized.getString(StudyLocale.string.studyhub_common_cancel), DialogActionTone.Neutral),
    confirm = DialogActionState(confirmLabel, DialogActionTone.Destructive),
)
