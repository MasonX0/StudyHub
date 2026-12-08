// Назначение: Компонент интерфейса ProfileInfoRow для профиля.
package ru.sdevo09.profile.presentation.screen.overview.components.profileinforow

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.profile.R

@Composable
internal fun ProfileInfoRow(label: String, value: String?, emphasized: Boolean = false) {
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
        Text(label, Modifier.width(130.dp), color = colors.text.secondary, style = typography.body.regular)
        Text(value ?: stringResource(R.string.profile_missing), Modifier.weight(1f), color = colors.text.primary,
            style = if (emphasized) typography.body.emphasized else typography.body.regular)
    }
}
@Preview(widthDp = 350, showBackground = true)
@Composable
private fun ProfileInfoRowPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            ProfileInfoRow(stringResource(R.string.profile_institute), "Институт информационных технологий", emphasized = true)
            ProfileInfoRow(stringResource(R.string.profile_program), "Программная инженерия", emphasized = true)
            ProfileInfoRow(stringResource(R.string.profile_email), "student@example.com")
            ProfileInfoRow(stringResource(R.string.profile_group_label), "ИВТ-21-1")
            ProfileInfoRow(stringResource(R.string.profile_role), null)   // проверка value = null → profile_missing
        }
    }
}
