package ru.sdevo09.learning.presentation.component.settingdetail

import androidx.compose.ui.res.stringResource

import ru.sdevo09.learning.R

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun SettingDetailRow(state: SettingDetailRowState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    Column(
        modifier.fillMaxWidth().clickable(enabled = state.enabled, role = Role.Button, onClick = onIntent)
            .padding(vertical = spacing.s100),
        verticalArrangement = Arrangement.spacedBy(spacing.s100),
    ) {
        Text(state.title, style = typography.body.emphasized, color = colors.text.primary)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.s200),
            verticalAlignment = Alignment.CenterVertically) {
            Text(state.description, Modifier.weight(1f), style = typography.label.regular, color = colors.text.secondary)
            state.value?.let { Text(it, style = typography.label.emphasized, color = colors.other.accentPrimary) }
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun SettingDetailRowPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        Column(verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
            SettingDetailRow(SettingDetailRowState(stringResource(R.string.learning_reminders), stringResource(R.string.learning_reminder_lead), stringResource(R.string.learning_reminder_time)), {})
            SettingDetailRow(SettingDetailRowState(stringResource(R.string.learning_language), stringResource(R.string.learning_russian)), {})
        }
    }
}
