package ru.sdevo09.design_system.component.molecule.loading

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun CardSkeleton(label: String, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    Box(modifier.fillMaxWidth().padding(horizontal = spacing.s200, vertical = spacing.s100)) {
        Text(label, color = colors.text.secondary, style = themeTypography.body.regular)
    }
}
