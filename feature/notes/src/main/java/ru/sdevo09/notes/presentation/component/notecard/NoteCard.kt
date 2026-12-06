package ru.sdevo09.notes.presentation.component.notecard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale

@Composable
internal fun NoteCard(state: NoteCardState, onIntent: (NoteCardIntent) -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeSpacing = AshinaTheme.spacing
    val themeStroke = AshinaTheme.stroke
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val display = state.toDisplay(colors)
    val shape = RoundedCornerShape(shapes.medium)

    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(display.fill)
            .border(themeStroke.small, display.border, shape)
            .combinedClickable(
                onClick = { onIntent(NoteCardIntent.Open) },
                onLongClick = { onIntent(NoteCardIntent.ShowMenu) },
                onLongClickLabel = stringResource(StudyLocale.string.studyhub_common_note_actions),
            )
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(themeSpacing.s200),
        ) {
            Text(
                state.title,
                Modifier.weight(1f),
                style = typography.title.emphasized,
                color = colors.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (state.pinned) {
                Icon(
                    painterResource(StudyLocale.drawable.ic_studyhub_pin_compact),
                    null,
                    Modifier.size(themeSpacing.s400),
                    tint = colors.icon.primary,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(themeSpacing.s300),
        ) {
            state.date?.let {
                Text(it, style = typography.label.regular, color = colors.text.secondary)
            }
            state.preview?.let {
                Text(
                    it,
                    Modifier.weight(1f),
                    style = typography.body.emphasized,
                    color = colors.other.brandNavy,
                    maxLines = display.previewLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun NoteCardPreview() {
    AshinaTheme(isDarkTheme = false) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NoteCard(
                NoteCardState(
                    title = stringResource(StudyLocale.string.studyhub_ui_preview_exam),
                    preview = stringResource(StudyLocale.string.studyhub_ui_preview_review),
                    pinned = true,
                    date = "08.12.2026",
                ),
                onIntent = {},
            )
            NoteCard(
                NoteCardState(
                    title = stringResource(StudyLocale.string.studyhub_ui_preview_exam),
                    preview = stringResource(StudyLocale.string.studyhub_ui_preview_review),
                    pinned = false,
                    date = "08.12.2026",
                ),
                onIntent = {},
            )
        }
    }
}