// Назначение: Компонент интерфейса EmptyNoteBlocks для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.components.emptyblocks

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.notes.R
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle

@Composable
internal fun EmptyNoteBlocks(onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val stroke = AshinaTheme.stroke
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    val shape = RoundedCornerShape(shapes.high)
    Column(
        modifier.fillMaxWidth().heightIn(min = 126.dp)
            .border(stroke.small, colors.text.secondary, shape)
            .clickable(role = Role.Button, onClick = onIntent).padding(spacing.s500),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s300, Alignment.CenterVertically),
    ) {
        ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_notes_add_block,
            stringResource(DesignR.string.studyhub_common_add_block), ActionIconStyle.Accent, squared = true),
            onIntent = { onIntent() })
        Text(stringResource(R.string.notes_add_block_hint), style = typography.label.regular, color = colors.text.secondary)
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun EmptyNoteBlocksPreview() {
    AshinaTheme { EmptyNoteBlocks(onIntent = {}) }
}
