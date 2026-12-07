// Назначение: Компонент интерфейса UploadEmptyStateCard для профиля.
package ru.sdevo09.profile.presentation.screen.overview.components.uploadempty

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignResources
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.overview.model.UploadEmptyStateCardState
import ru.sdevo09.profile.presentation.screen.overview.utils.toActionColors

@Composable
internal fun UploadEmptyStateCard(
    state: UploadEmptyStateCardState,
    onIntent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    val shapes = AshinaTheme.shape
    val actionShape = RoundedCornerShape(shapes.medium)
    val actionColors = state.toActionColors(colors)
    Column(
        modifier.fillMaxWidth().background(colors.background.secondary, RoundedCornerShape(shapes.high))
            .padding(spacing.s600),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s300),
    ) {
        Icon(painterResource(DesignResources.drawable.ic_studyhub_upload), null, Modifier.size(32.dp), tint = colors.other.accentPrimary)
        Text(state.title, style = typography.body.emphasized, color = colors.text.primary, textAlign = TextAlign.Center)
        Text(state.formats, style = typography.label.regular, color = colors.text.secondary, textAlign = TextAlign.Center)
        Box(
            Modifier.fillMaxWidth().heightIn(min = spacing.s1200).clip(actionShape).background(actionColors.first)
                .clickable(enabled = state.enabled, role = Role.Button, onClick = onIntent),
            contentAlignment = Alignment.Center,
        ) {
            Text(state.actionLabel, style = typography.body.emphasized, color = actionColors.second)
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun UploadEmptyStateCardPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        val state = UploadEmptyStateCardState(stringResource(R.string.profile_upload_title), stringResource(R.string.profile_upload_formats), stringResource(R.string.profile_upload_action))
        Column(verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
            UploadEmptyStateCard(state, onIntent = {})
            UploadEmptyStateCard(state.copy(enabled = false), onIntent = {})
        }
    }
}
