// Назначение: Компонент интерфейса GroupMemberRow для профиля.
package ru.sdevo09.profile.presentation.screen.group.components.groupmember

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.group.model.GroupMemberRowState

@Composable
internal fun GroupMemberRow(state: GroupMemberRowState, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val clipboard = LocalClipboardManager.current
    Column(modifier.fillMaxWidth().clickable { clipboard.setText(AnnotatedString(listOfNotNull(state.name, state.details).joinToString(" "))) }.padding(spacing.s300),
        verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
        state.avatarUrl?.let { ru.sdevo09.profile.presentation.shared.components.profileavatar.ProfileAvatar(it, R.drawable.learning_drawer_profile, Modifier.size(40.dp).clip(CircleShape)) }
        Text(state.name, style = typography.body.emphasized, color = colors.text.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
            state.details?.let { Text(it, style = typography.label.regular, color = colors.text.secondary) }
            state.role?.let { Text(it, style = typography.label.regular, color = colors.other.accentPrimary) }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun GroupMemberRowPreview() {
    AshinaTheme { GroupMemberRow(GroupMemberRowState(stringResource(R.string.profile_preview_member), stringResource(R.string.profile_preview_member_detail))) }
}
