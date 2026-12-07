// Преобразования данных ChatTopicEditorUtils.
package ru.sdevo09.chats.presentation.screen.chatlist.utils

import android.content.res.Resources
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicEditorState
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.state.InteractionState

internal fun ChatTopicEditorState.toSaveIcon(localized: Resources) = ActionIconState(
    R.drawable.ic_studyhub_save_ready,
    localized.getString(StudyLocale.string.studyhub_common_save),
    style = if (canSave) ActionIconStyle.Accent else ActionIconStyle.Surface,
    interaction = if (canSave) InteractionState.Default else InteractionState.Disabled,
)
