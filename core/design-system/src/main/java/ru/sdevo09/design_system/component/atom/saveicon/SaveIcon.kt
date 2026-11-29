package ru.sdevo09.design_system.component.atom.saveicon

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun SaveIcon(state: SaveIconState, onIntent: (SaveIconIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val display = state.toSaveIconDisplayState(colors)
    val shape = RoundedCornerShape(shapes.medium)
    Box(
        modifier.size(44.dp).clip(shape).background(display.background)
            .clickable(enabled = display.enabled, role = Role.Button, onClick = { onIntent(SaveIconIntent.Save) }),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(display.icon),
            contentDescription = stringResource(display.description),
            colorFilter = ColorFilter.tint(display.tint),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SaveIconPreview() {
    AshinaTheme(isDarkTheme = false) {
        Row {
            SaveIconStatus.entries.forEach { status -> SaveIcon(SaveIconState(status, true), {}) }
            SaveIcon(SaveIconState(SaveIconStatus.Ready, false), {})
        }
    }
}
