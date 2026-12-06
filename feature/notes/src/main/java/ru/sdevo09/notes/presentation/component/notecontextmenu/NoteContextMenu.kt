package ru.sdevo09.notes.presentation.component.notecontextmenu
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun NoteContextMenu(state: NoteContextMenuState, onIntent: (NoteContextMenuIntent) -> Unit,
    modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.medium)
    Dialog(onDismissRequest = { onIntent(NoteContextMenuIntent.Dismiss) }) {
        Column(modifier.width(216.dp).clip(shape).background(colors.background.secondary)
            .border(themeStroke.small, colors.other.borderDefault, shape).padding(spacing.s200)) {
            state.toRows(LocalContext.current.resources).forEach { row ->
                val color = if (row.action == NoteContextMenuIntent.Delete) colors.other.noteHigh else colors.text.primary
                Row(Modifier.fillMaxWidth().height(44.dp).clickable(role = Role.Button) { onIntent(row.action) }
                    .padding(horizontal = spacing.s300), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                    Image(painterResource(row.icon), null, Modifier.size(20.dp), colorFilter = ColorFilter.tint(color))
                    Text(row.label, style = themeTypography.body.regular, color = color)
                }
            }
        }
    }
}
