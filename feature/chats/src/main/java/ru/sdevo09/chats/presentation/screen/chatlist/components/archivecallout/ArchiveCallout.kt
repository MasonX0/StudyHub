// Компонент ArchiveCallout.
package ru.sdevo09.chats.presentation.screen.chatlist.components.archivecallout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.chats.presentation.screen.chatlist.model.ArchiveCalloutState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale

@Composable
internal fun ArchiveCallout(state: ArchiveCalloutState, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    Column(
        modifier.fillMaxWidth()
            .background(colors.other.accentSubtle, RoundedCornerShape(shapes.medium))
            .padding(horizontal = spacing.s400, vertical = spacing.s150),
        verticalArrangement = Arrangement.spacedBy(spacing.s200),
    ) {
        Text(state.title, color = colors.other.accentPrimary, style = typography.label.emphasized)
        Text(state.description, color = colors.text.secondary, style = typography.label.emphasized)
    }
}

@Preview(widthDp = 350)
@Composable
private fun ArchiveCalloutPreview() {
    AshinaTheme {
        ArchiveCallout(
            ArchiveCalloutState(
                stringResource(StudyLocale.string.studyhub_common_archive_history),
                stringResource(StudyLocale.string.studyhub_common_archive_description),
            ),
        )
    }
}
