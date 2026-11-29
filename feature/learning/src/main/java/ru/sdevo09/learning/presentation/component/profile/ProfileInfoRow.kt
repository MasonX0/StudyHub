package ru.sdevo09.learning.presentation.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.learning.R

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