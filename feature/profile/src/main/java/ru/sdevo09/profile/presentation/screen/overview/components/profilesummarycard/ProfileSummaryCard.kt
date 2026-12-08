// Назначение: Компонент интерфейса ProfileSummaryCard для профиля.
package ru.sdevo09.profile.presentation.screen.overview.components.profilesummarycard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.avatar.Avatar
import ru.sdevo09.design_system.component.atom.avatar.AvatarState
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.overview.model.ProfileSummaryCardState
import ru.sdevo09.profile.presentation.screen.overview.utils.toDisplay

@Composable
internal fun ProfileSummaryCard(state: ProfileSummaryCardState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val display = state.toDisplay(LocalContext.current.resources)
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    Column(
        modifier.fillMaxWidth().background(colors.background.tertiary, RoundedCornerShape(shapes.high))
            .padding(horizontal = spacing.s200, vertical = spacing.s500),
        verticalArrangement = Arrangement.spacedBy(spacing.s300),
    ) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(shapes.medium)).background(colors.background.secondary)
                .clickable(role = Role.Button, onClick = onIntent).padding(spacing.s400),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s300),
        ) {
            Avatar(AvatarState(), modifier = Modifier.size(60.dp),rounded = false)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.profile_title), style = typography.body.emphasized, color = colors.text.primary)
                Text(display.subtitle, style = typography.label.regular, color = colors.text.secondary)
            }
            Text("→", color = colors.icon.secondary)
        }
        Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(spacing.s100),
            verticalAlignment = Alignment.CenterVertically) {
            Text(display.weekly, style = typography.title.emphasized, color = colors.other.accentPrimary)
            Text(stringResource(R.string.profile_weekly), style = typography.body.emphasized, color = colors.text.primary)
        }
        Text(display.total, Modifier.align(Alignment.CenterHorizontally), style = typography.label.regular, color = colors.text.primary)
        Text(stringResource(R.string.profile_autumn), style = typography.label.regular, color = colors.text.primary)
        state.semesterProgress?.let { progress ->
            Box(Modifier.fillMaxWidth().height(spacing.s100)
                .background(colors.other.accentSubtle, RoundedCornerShape(shapes.full))) {
                Box(Modifier.fillMaxWidth(progress).height(spacing.s100)
                    .background(colors.other.brandPeach, RoundedCornerShape(shapes.full)))
            }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun ProfileSummaryCardPreview() {
    AshinaTheme { ProfileSummaryCard(ProfileSummaryCardState(stringResource(R.string.profile_preview_group), 3, 3, 8), onIntent = {}) }
}
