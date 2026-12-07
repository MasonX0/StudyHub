// Назначение: Компонент интерфейса ChatTopicEditor для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.components.topiceditor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicEditorIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicEditorState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.molecule.textinput.TextInput
import ru.sdevo09.design_system.component.molecule.textinput.TextInputState
import ru.sdevo09.design_system.component.state.InteractionState

@Composable
internal fun ChatTopicEditor(
    state: ChatTopicEditorState,
    onIntent: (ChatTopicEditorIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val type = AshinaTheme.typography
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s400)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s300),
        ) {
            // Слева — всегда «назад», без превращений
            ActionIcon(
                ActionIconState(
                    R.drawable.ic_studyhub_back,
                    stringResource(StudyStrings.string.studyhub_common_back),
                ),
                onIntent = { onIntent(ChatTopicEditorIntent.Close) },
            )
            Text(
                state.title,
                Modifier.weight(1f),
                color = colors.text.primary,
                style = type.body.emphasized,
            )
            // Справа — группа: [Delete?] [Save]
            // В ChatTopicEditor.kt
            if (state.canDelete) {
                ActionIcon(
                    ActionIconState(
                        R.drawable.ic_studyhub_note_action_delete,
                        stringResource(StudyStrings.string.studyhub_common_remove),
                        style = ActionIconStyle.Surface, // <--- Серый квадрат
                        interaction = InteractionState.Default,
                    ),
                    onIntent = { onIntent(ChatTopicEditorIntent.Delete) },
                )
            }
            ActionIcon(
                ActionIconState(
                    R.drawable.ic_studyhub_save_ready,
                    stringResource(StudyStrings.string.studyhub_common_save),
                    style = ActionIconStyle.Surface, // <--- Принудительно серый квадрат, игнорируем canSave для формы
                    interaction = if (state.canSave) InteractionState.Default else InteractionState.Disabled,
                ),
                onIntent = { onIntent(ChatTopicEditorIntent.Save) },
            )
        }
        ru.sdevo09.notes.presentation.screen.shared.components.notescontent.TopicNameField(state.draft) {
            onIntent(ChatTopicEditorIntent.Change(it))
        }
        // Нижнюю кнопку удаления убираем — удаление теперь в шапке
        // (если нужно оставить и там — верните блок ниже)
        // if (state.canDelete) {
        //     DialogAction(
        //         DialogActionState(stringResource(StudyStrings.string.studyhub_common_remove), DialogActionTone.Destructive),
        //         { onIntent(ChatTopicEditorIntent.Delete) },
        //         Modifier.fillMaxWidth(),
        //     )
        // }
    }
}

@Preview(widthDp = 350)
@Composable
private fun ChatTopicEditorPreview() {
    AshinaTheme {
        Column {
            ChatTopicEditor(
                ChatTopicEditorState(
                    stringResource(StudyLocale.string.studyhub_common_creating_topic), "", false, false,
                ),
                {},
            )
            ChatTopicEditor(
                ChatTopicEditorState(
                    stringResource(StudyLocale.string.studyhub_common_editing_topic),
                    stringResource(StudyLocale.string.studyhub_ui_preview_physics), true, true,
                ),
                {},
            )
        }
    }
}
