package ru.sdevo09.design_system.component.organism.bottomsheet
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.botton.Botton
import ru.sdevo09.design_system.component.atom.noteMiniRow.NoteMiniRow
import ru.sdevo09.design_system.component.atom.noteMiniRow.toMiniRowState

@Composable
fun LessonBottomSheetContent(
    state: BottomSheetState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onClose: () -> Unit = {}
) {
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(spacing.s500),
        verticalArrangement = Arrangement.spacedBy(spacing.s300)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(StudyLocale.string.studyhub_common_lesson_about),
                style = typography.title.emphasized,
                color = colors.text.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(R.drawable.i24_archive),
                contentDescription = stringResource(StudyLocale.string.studyhub_common_close),
                tint = colors.icon.tertiary,
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onClose)
            )
        }

        Text(
            text = state.name,
            style = typography.headline.emphasized,
            color = colors.text.primary
        )
        Text(
            text = state.description,
            style = typography.label.regular,
            color = colors.text.secondary
        )

        InfoRow(label = stringResource(StudyLocale.string.studyhub_common_room), value = state.location)
        InfoRow(label = stringResource(StudyLocale.string.studyhub_common_format), value = state.format)
        InfoRow(label = stringResource(StudyLocale.string.studyhub_common_teacher), value = state.teacher)

        Column(verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
            for (note in state.notes) {
                val noteState = note.toMiniRowState()
                NoteMiniRow(state = noteState)
            }
        }

        Spacer(modifier = Modifier.height(spacing.s100))

        Botton(stringResource(StudyLocale.string.studyhub_common_add_note), true)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.s200)
        ) {
            Botton(stringResource(StudyLocale.string.studyhub_common_contact), true, modifier = Modifier.weight(1f))
            Botton(stringResource(StudyLocale.string.studyhub_common_share), true, modifier = Modifier.weight(1f))
        }
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
fun BottomSheetContentPreview() {
    AshinaTheme {
        LessonBottomSheetContent(
            state = mockBottomSheetState[0],
            onClose = {}
        )
    }
}
