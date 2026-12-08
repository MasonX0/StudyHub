// Назначение: Компонент интерфейса ProfileSideMenu для профиля.
package ru.sdevo09.profile.presentation.screen.overview.components.profilesidemenu

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.overview.utils.toDisplay
import ru.sdevo09.profile.presentation.shared.components.profileavatar.ProfileAvatar
import ru.sdevo09.profile.presentation.shared.model.ProfileSideMenuIntent
import ru.sdevo09.profile.presentation.shared.model.ProfileSideMenuState

@Composable
internal fun ProfileSideMenu(state: ProfileSideMenuState, onIntent: (ProfileSideMenuIntent) -> Unit,
                              modifier: Modifier = Modifier) {
    val (name, actions) = state.toDisplay()
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    Column(
        modifier.fillMaxHeight().fillMaxWidth()
            .background(colors.background.secondary).safeDrawingPadding()
            .padding(spacing.s500),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
        Column(
            modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) { Image(
            painter = painterResource(R.drawable.learning_drawer_brand),
            contentDescription = null,
            modifier = Modifier.size(120.dp).clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
            Text(stringResource(R.string.profile_brand), style = typography.headline.regular,
                color = colors.other.accentPrimary)}

        Row(Modifier.fillMaxWidth().padding(vertical = spacing.s400), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
            ProfileAvatar(state.avatarUrl, R.drawable.learning_drawer_profile, Modifier.size(60.dp)
                .clip(RoundedCornerShape(shapes.medium)).clickable(role = Role.Button) { onIntent(
                    ProfileSideMenuIntent.Profile) })
            Text(name, modifier = Modifier.weight(1f), style = typography.title.emphasized, color = colors.text.primary)
            Box(Modifier.size(44.dp).clickable(role = Role.Button) { onIntent(
                ProfileSideMenuIntent.SignOut) },
                contentAlignment = Alignment.Center) {
                Image(painterResource(DesignR.drawable.ic_studyhub_profile_drawer_logout), stringResource(R.string.profile_sign_out), Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(colors.icon.secondary))
            }
        }
        androidx.compose.material3.HorizontalDivider()
        actions.forEach { action ->
            Row(Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(shapes.small))
                .background(colors.other.noteLowBackground).clickable(role = Role.Button) { onIntent(action.intent) }
                .padding(horizontal = spacing.s300), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
                Image(painterResource(action.icon), null, Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(colors.icon.primary))
                Text(stringResource(action.label), style = typography.body.emphasized, color = colors.text.primary)
            }
        }
    }
}
@Preview(widthDp = 350, heightDp = 700, showBackground = true)
@Composable
private fun ProfileSideMenuPreview() {
    AshinaTheme {
        ProfileSideMenu(
            ProfileSideMenuState(profileName = "Иван Иванов"),
            onIntent = {},
        )
    }
}
