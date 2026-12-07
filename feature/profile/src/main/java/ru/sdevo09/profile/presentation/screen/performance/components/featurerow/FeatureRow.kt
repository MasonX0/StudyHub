// Назначение: Компонент интерфейса FeatureRow для профиля.
package ru.sdevo09.profile.presentation.screen.performance.components.featurerow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignResources
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.performance.model.FeatureRowState

@Composable
internal fun FeatureRow(state: FeatureRowState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    val shapes = AshinaTheme.shape
    val stroke = AshinaTheme.stroke
    val shape = RoundedCornerShape(shapes.small)

    val background = if (state.enabled) colors.background.secondary else colors.other.surfacePressed
    val foreground = if (state.enabled) colors.text.primary else colors.text.secondary

    Row(
        modifier.fillMaxWidth().heightIn(min = 58.dp).clip(shape)
            .background(background).border(stroke.small, colors.other.borderDefault, shape)
            .clickable(enabled = state.enabled, role = Role.Button, onClick = onIntent)
            .padding(horizontal = spacing.s500),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s400),
    ) {
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            val iconRes = state.icon ?: DesignResources.drawable.ic_studyhub_check
            Icon(
                painterResource(iconRes),
                null,
                tint = if (state.enabled) colors.other.accentPrimary else colors.icon.secondary,
            )
        }
        Text(state.label, Modifier.weight(1f), style = typography.label.emphasized, color = foreground)
        Icon(
            painterResource(DesignResources.drawable.ic_studyhub_search_result_forward),
            null,
            Modifier.size(16.dp),
            tint = colors.icon.secondary,
        )
    }
}
@Preview(widthDp = 350, showBackground = true)
@Composable
private fun ThemeRowPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        Column(verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
            FeatureRow(FeatureRowState(stringResource(R.string.profile_dark), true), onIntent = {})
            FeatureRow(FeatureRowState(stringResource(R.string.profile_light), false), onIntent = {})
            FeatureRow(FeatureRowState(stringResource(R.string.profile_light), true, ), onIntent = {})
            FeatureRow(FeatureRowState(stringResource(R.string.profile_light), false, ), onIntent = {})
        }
    }
}
