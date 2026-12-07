// Назначение: Компонент интерфейса ProfileShortcut для профиля.
package ru.sdevo09.profile.presentation.screen.overview.components.profileshortcut

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.overview.model.ProfileShortcutState
import ru.sdevo09.profile.presentation.screen.overview.utils.toDisplay

@Composable
internal fun ProfileShortcut(state: ProfileShortcutState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val themeTypography = AshinaTheme.typography
    val shapes = AshinaTheme.shape
    val display = state.toDisplay(colors)
    Box(
        modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(shapes.small))
            .background(display.background)
            .clickable(enabled = state.enabled, role = Role.Button, onClick = onIntent)
            .padding(horizontal = themeSpacing.s400),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(themeSpacing.s200)) {
            state.icon?.let { Icon(painterResource(it), null, Modifier.size(themeSpacing.s500), tint = display.foreground) }
            Text(state.title, style = themeTypography.body.emphasized, color = display.foreground)
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun ProfileShortcutPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        Column(verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
            ProfileShortcut(ProfileShortcutState(stringResource(R.string.profile_notes), quick = true), {})
            ProfileShortcut(ProfileShortcutState(stringResource(R.string.profile_submit), enabled = false, quick = true), {})
            ProfileShortcut(ProfileShortcutState(stringResource(R.string.profile_tests), enabled = false), {})
        }
    }
}
