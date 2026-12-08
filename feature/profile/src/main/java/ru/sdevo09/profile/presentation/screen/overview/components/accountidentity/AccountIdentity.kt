// Назначение: Компонент интерфейса AccountIdentity для профиля.
package ru.sdevo09.profile.presentation.screen.overview.components.accountidentity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.overview.model.AccountIdentityState
import ru.sdevo09.profile.presentation.shared.components.profileavatar.ProfileAvatar

@Composable
internal fun AccountIdentity(state: AccountIdentityState, modifier: Modifier = Modifier, onChangeAvatar: () -> Unit = {}) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    Column(modifier.fillMaxWidth().padding(start = spacing.s600, end = spacing.s200, top = spacing.s300, bottom = spacing.s300),
        verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
            ProfileAvatar(state.avatarUrl, R.drawable.learning_profile_avatar, Modifier.size(100.dp).clip(CircleShape).clickable(onClickLabel = stringResource(R.string.profile_change_avatar), role = androidx.compose.ui.semantics.Role.Button, onClick = onChangeAvatar))
            Text(state.name, style = typography.headline.emphasized, color = colors.text.primary)
        }
        Text(state.subtitle, style = typography.body.regular, color = colors.text.secondary)
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun AccountIdentityPreview() {
    AshinaTheme { AccountIdentity(AccountIdentityState(stringResource(R.string.profile_preview_name), stringResource(R.string.profile_student_subtitle, stringResource(R.string.profile_preview_group), 3), stringResource(R.string.profile_preview_initials))) }
}
