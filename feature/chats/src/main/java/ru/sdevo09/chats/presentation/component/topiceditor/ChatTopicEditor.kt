package ru.sdevo09.chats.presentation.component.topiceditor
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.dialogaction.DialogAction
import ru.sdevo09.design_system.component.atom.dialogaction.DialogActionState
import ru.sdevo09.design_system.component.atom.dialogaction.DialogActionTone
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.molecule.textinput.TextInput
import ru.sdevo09.design_system.component.molecule.textinput.TextInputState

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
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
            ActionIcon(ActionIconState(R.drawable.ic_studyhub_back, stringResource(StudyStrings.string.studyhub_common_back)), { onIntent(ChatTopicEditorIntent.Close) })
            Text(state.title, Modifier.weight(1f), color = colors.text.primary, style = type.body.emphasized)
            ActionIcon(state.toSaveIcon(LocalContext.current.resources), { onIntent(ChatTopicEditorIntent.Save) })
        }
        TextInput(
            TextInputState(stringResource(StudyStrings.string.studyhub_common_name), state.draft, singleLine = true),
            onIntent = { onIntent(ChatTopicEditorIntent.Change(it)) },
        )
        if (state.canDelete) {
            DialogAction(DialogActionState(stringResource(StudyStrings.string.studyhub_common_remove), DialogActionTone.Destructive),
                { onIntent(ChatTopicEditorIntent.Delete) }, Modifier.fillMaxWidth())
        }
    }
}

@Preview(widthDp = 350)
@Composable
private fun ChatTopicEditorPreview() {
    AshinaTheme {
        Column {
            ChatTopicEditor(ChatTopicEditorState(stringResource(StudyLocale.string.studyhub_common_creating_topic), "", false, false), {})
            ChatTopicEditor(ChatTopicEditorState(stringResource(StudyLocale.string.studyhub_common_editing_topic), stringResource(StudyLocale.string.studyhub_ui_preview_physics), true, true), {})
        }
    }
}
