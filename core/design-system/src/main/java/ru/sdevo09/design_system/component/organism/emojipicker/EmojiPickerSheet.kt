package ru.sdevo09.design_system.component.organism.emojipicker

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
fun EmojiPickerSheet(title: String, onClear: (() -> Unit)? = null, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    AshinaSheet(AshinaSheetState(true), onIntent = { onDismiss() }) {
        EmojiPickerContent(title, onClear, onDismiss, onSelect)
    }
}

@Composable
private fun EmojiPickerContent(title: String, onClear: (() -> Unit)?, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    val spacing = AshinaTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
        SheetCloseHeader(title, onIntent = onDismiss)
        onClear?.let { clear -> Pill(PillState(stringResource(R.string.studyhub_common_without_emoji)), onIntent = { clear() }) }
        emojiChoices.chunked(5).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { emoji -> Pill(PillState(emoji, PillSize.Medium), onIntent = { onSelect(emoji) }) }
            }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun EmojiPickerSheetPreview() {
    AshinaTheme { EmojiPickerContent(stringResource(R.string.studyhub_common_emoji), null, onDismiss = {}, onSelect = {}) }
}
private val emojiChoices = listOf(
    "👍", "❤️", "🔥", "🎉", "😂", "👏", "🙏", "😮", "😢", "🤔",
    "👀", "✅", "💯", "💡", "🙂", "🤝", "✨", "🚀", "👎", "🙌",
)
