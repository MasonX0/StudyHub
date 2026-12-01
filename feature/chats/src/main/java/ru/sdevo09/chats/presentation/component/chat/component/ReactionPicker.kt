package ru.sdevo09.chats.presentation.component.chat.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.atom.pill.PillSize
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState

@Composable
internal fun ReactionPicker(onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    AshinaSheet(AshinaSheetState(true), onIntent = { onDismiss() }) {
        ReactionPickerContent(onDismiss, onSelect)
    }
}

@Composable
private fun ReactionPickerContent(onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    val spacing = AshinaTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
        SheetCloseHeader(stringResource(R.string.studyhub_common_reactions), onIntent = onDismiss)
        ReactionPickerChoices.chunked(5).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { emoji -> Pill(PillState(emoji, PillSize.Medium), onIntent = { onSelect(emoji) }) }
            }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun ReactionPickerPreview() {
    AshinaTheme { ReactionPickerContent(onDismiss = {}, onSelect = {}) }
}
internal val ReactionPickerChoices = listOf(
    "👍", "❤️", "🔥", "🎉", "😂", "👏", "🙏", "😮", "😢", "🤔",
    "👀", "✅", "💯", "💡", "🙂", "🤝", "✨", "🚀", "👎", "🙌",
)
