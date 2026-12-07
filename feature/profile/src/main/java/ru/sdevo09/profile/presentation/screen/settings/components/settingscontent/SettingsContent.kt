// Назначение: Компонент интерфейса SettingsContent для профиля.
package ru.sdevo09.profile.presentation.screen.settings.components.settingscontent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.settings.model.SettingsContentState

@Composable
internal fun SettingsContent(state: SettingsContentState, onIntent: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        val dark = state.darkTheme
        Row(
            Modifier.fillMaxWidth().heightIn(min = 58.dp).border(AshinaTheme.stroke.small, colors.other.borderDefault,
                RoundedCornerShape(AshinaTheme.shape.small)
            ).toggleable(value = dark, role = Role.Switch, onValueChange = { onIntent(it) })
                .padding(horizontal = spacing.s400),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("◐", Modifier.padding(end = spacing.s400), color = colors.other.accentPrimary, style = typography.title.emphasized)
            Text(stringResource(R.string.profile_dark), Modifier.weight(1f),
                style = typography.body.emphasized, color = colors.text.primary)
            Box(
                Modifier.size(width = 44.dp, height = 26.dp)
                    .background(if (dark) colors.other.accentPrimary else colors.other.surfacePressed, CircleShape)
                    .padding(spacing.s050),
                contentAlignment = if (dark) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Box(Modifier.size(22.dp).background(colors.background.secondary, CircleShape))
            }
        }
        EditorActionSurface(Modifier.align(Alignment.CenterHorizontally).width(100.dp))
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun SettingsContentPreview() {
    AshinaTheme { SettingsContent(SettingsContentState(false), onIntent = {}) }
}
