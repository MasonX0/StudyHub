// Назначение: Компонент интерфейса NoteContextMenu для блокнота.
package ru.sdevo09.notes.presentation.screen.noteslist.components.notecontextmenu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.iconbutton.*
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteContextMenuIntent
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteContextMenuState
import ru.sdevo09.notes.presentation.screen.noteslist.utils.toRows

private object NoteMenuPosition : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val x = anchorBounds.center.x - popupContentSize.width / 2
        val y = if (anchorBounds.bottom + popupContentSize.height <= windowSize.height) anchorBounds.bottom
            else anchorBounds.top - popupContentSize.height
        return IntOffset(x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)), y.coerceAtLeast(0))
    }
}

@Composable
internal fun NoteContextMenu(state: NoteContextMenuState, onIntent: (NoteContextMenuIntent) -> Unit) {
    val spacing = AshinaTheme.spacing
    Popup(NoteMenuPosition, onDismissRequest = { onIntent(NoteContextMenuIntent.Dismiss) },
        properties = PopupProperties(focusable = true)) {
        Row(Modifier.background(AshinaTheme.colorScheme.background.secondary, CircleShape).padding(spacing.s100),
            horizontalArrangement = Arrangement.spacedBy(spacing.s100)) {
            state.toRows(LocalContext.current.resources).forEach { action ->
                ActionIcon(ActionIconState(action.icon, action.label, ActionIconStyle.Subtle, glyphSize = 18.dp),
                    onIntent = { onIntent(action.action) })
            }
        }
    }
}
