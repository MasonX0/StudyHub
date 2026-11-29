package ru.sdevo09.design_system.component.atom.noteMiniRow
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.domain.model.Priority

@Composable
fun NoteMiniRow(
    state: NoteMiniRowState,
    onClick: () -> Unit = {}
) {
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val noteMiniRowColors = getNoteColors(state)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(shape.medium))
            .background(noteMiniRowColors.backgroundColor)
            .clickable(onClick = onClick)
            .padding(spacing.s300),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = state.tagSide,
            style = typography.label.emphasized,
            color = noteMiniRowColors.textColor
        )
        Text(
            text = state.title,
            style = typography.body.regular,
            color = colors.text.primary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
        )
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
fun BottomSheetContentPreview() {
    AshinaTheme {

        NoteMiniRow(NoteMiniRowState(stringResource(StudyLocale.string.studyhub_common_note),"Smile", Priority.HARD))
    }
}
