package ru.sdevo09.design_system.component.atom.scrim

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun OverlayScrim(modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    Box(modifier.fillMaxSize().background(colors.other.brandNavy.copy(alpha = .22f)))
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun OverlayScrimPreview() {
    AshinaTheme(isDarkTheme = false) {
        OverlayScrim(Modifier.size(80.dp))
    }
}
