// Назначение: Компонент интерфейса NoteViewerHeader для блокнота.
package ru.sdevo09.notes.presentation.screen.noteviewer.components.noteviewer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.notes.presentation.screen.noteviewer.model.NoteViewerIntent
import ru.sdevo09.notes.presentation.screen.noteviewer.model.NoteViewerRole
import ru.sdevo09.notes.presentation.screen.noteviewer.model.NoteViewerState
import ru.sdevo09.notes.presentation.screen.noteviewer.utils.toDisplay

@Composable
internal fun NoteViewerHeader(state: NoteViewerState, onIntent: (NoteViewerIntent) -> Unit) {
    val display = state.toDisplay(LocalContext.current.resources)
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s300),
        verticalAlignment = Alignment.CenterVertically) {
        ActionIcon(ActionIconState(R.drawable.ic_studyhub_back, stringResource(StudyStrings.string.studyhub_common_back)),
            onIntent = { onIntent(NoteViewerIntent.Back) })
        Text(buildAnnotatedString {
            append(display.title)
            display.roleLabel?.let { role ->
                append(" ")
                val roleColor = if (state.role == NoteViewerRole.Teacher) colors.other.noteHigh else colors.other.successForeground
                withStyle(SpanStyle(color = roleColor)) { append(role) }
            }
        }, style = typography.title.emphasized, color = colors.text.primary)
    }
}
