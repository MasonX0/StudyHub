package ru.sdevo09.design_system.component.organism.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun InfoRow(label: String, value: String) {
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = typography.body.regular,
            color = colors.text.secondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = typography.label.emphasized,
            color = colors.text.primary
        )
    }
}
