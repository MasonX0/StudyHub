package ru.sdevo09.design_system.component.atom.button

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun PrimaryButton(state: PrimaryButtonState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val themeTypography = AshinaTheme.typography
    val display = state.toDisplayState(colors)
    Box(
        modifier.height(48.dp).clip(RoundedCornerShape(shapes.medium)).background(display.background)
            .clickable(enabled = state.enabled, role = Role.Button, onClick = onIntent),
        contentAlignment = Alignment.Center,
    ) {
        Text(state.label, color = display.foreground, style = themeTypography.body.emphasized)
    }
}
