// Назначение: Показывает заголовок маршрута профиля и кнопку меню или возврата.
package ru.sdevo09.profile.presentation.shared.components.profileheader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignResources
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.shared.model.ProfileHeaderState
import ru.sdevo09.profile.presentation.shared.model.ProfileIntent

@Composable
internal fun ProfileHeader(
    state: ProfileHeaderState,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme

    val icon = if (state.isMenu) DesignResources.drawable.menu else DesignResources.drawable.ic_studyhub_back
    val description = stringResource(if (state.isMenu) R.string.profile_menu else R.string.profile_back)

    Row(
        modifier.fillMaxWidth().statusBarsPadding().height(78.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s300),
    ) {
            ActionIcon(
                ActionIconState(icon, description, interaction = InteractionState.Default),
                onIntent = { onIntent(state.action)},
            )
        Text(
            state.title,
            style = typography.headline.emphasized,
            color = colors.text.primary,
        )
    }
}
