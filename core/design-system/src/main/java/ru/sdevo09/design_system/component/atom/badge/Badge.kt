package ru.sdevo09.design_system.component.atom.badge

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun Badge(state: BadgeState, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    val display = state.toBadgeDisplayState(colors)
    val spacing = AshinaTheme.spacing
    Box(modifier.background(display.background).padding(horizontal = spacing.s200, vertical = spacing.s100)) {
        Text(display.label, style = themeTypography.label.emphasized, color = display.foreground)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BadgePreview() {
    AshinaTheme(isDarkTheme = false) {
        Column { BadgeTone.entries.forEach { tone -> Badge(BadgeState(tone.name, tone)) } }
    }
}
