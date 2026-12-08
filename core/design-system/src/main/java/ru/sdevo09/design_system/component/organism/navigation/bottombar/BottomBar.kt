package ru.sdevo09.design_system.component.organism.navigation.bottombar

import ru.sdevo09.design_system.component.organism.navigation.bottombaritem.BottomBarItem

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun BottomBar(state: BottomBarState, onIntent: (BottomBarIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val themeStroke = AshinaTheme.stroke
    val display = state.toBottomBarDisplayState(colors)
    Row(
        modifier.requiredWidth(display.width).height(display.height)
            .then(display.glow?.let { Modifier.dropShadow(CircleShape, Shadow(radius = 10.dp, color = it)) } ?: Modifier)
            .clip(CircleShape)
            .background(display.background)
            .then(display.outline?.let { Modifier.border(themeStroke.small, it, CircleShape) } ?: Modifier)
            .selectableGroup()
            .padding(horizontal = themeSpacing.s200),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        display.items.forEach { item ->
            BottomBarItem(item, onIntent = { item.navigation?.let(onIntent) },
                modifier = Modifier.weight(item.weight).height(64.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BottomBarPreview() {
    AshinaTheme(isDarkTheme = false) {
        Column {
            BottomBarAppearance.entries.forEach { appearance ->
                BottomBar(BottomBarState(BottomBarDestination.Schedule, appearance), {})
            }
        }
    }
}
