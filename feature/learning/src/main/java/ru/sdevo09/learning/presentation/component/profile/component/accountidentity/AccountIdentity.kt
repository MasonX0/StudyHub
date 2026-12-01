package ru.sdevo09.learning.presentation.component.profile.component.accountidentity

import androidx.compose.ui.res.stringResource

import ru.sdevo09.learning.R

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp

@Composable
internal fun AccountIdentity(state: AccountIdentityState, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    Column(modifier.fillMaxWidth().padding(start = spacing.s600, end = spacing.s200, top = spacing.s300, bottom = spacing.s300),
        verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
            Image(painterResource(R.drawable.learning_profile_avatar), null, Modifier.size(100.dp))
            Text(state.name, style = typography.headline.emphasized, color = colors.text.primary)
        }
        Text(state.subtitle, style = typography.body.regular, color = colors.text.secondary)
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun AccountIdentityPreview() {
    AshinaTheme { AccountIdentity(AccountIdentityState(stringResource(R.string.learning_preview_name), stringResource(R.string.learning_student_subtitle, stringResource(R.string.learning_preview_group), 3), stringResource(R.string.learning_preview_initials))) }
}
