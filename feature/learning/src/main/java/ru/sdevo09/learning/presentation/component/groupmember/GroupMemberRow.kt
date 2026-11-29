package ru.sdevo09.learning.presentation.component.groupmember

import androidx.compose.ui.res.stringResource

import ru.sdevo09.learning.R

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun GroupMemberRow(state: GroupMemberRowState, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    Column(modifier.fillMaxWidth().clickable { clipboard.setText(androidx.compose.ui.text.AnnotatedString(listOfNotNull(state.name, state.details).joinToString(" "))) }.padding(spacing.s300),
        verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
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
    AshinaTheme { GroupMemberRow(GroupMemberRowState(stringResource(R.string.learning_preview_member), stringResource(R.string.learning_preview_member_detail))) }
}
