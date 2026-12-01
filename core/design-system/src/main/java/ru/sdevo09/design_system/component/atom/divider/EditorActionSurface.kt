package ru.sdevo09.design_system.component.atom.divider

import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun EditorActionSurface(modifier: Modifier = Modifier,color: Color =AshinaTheme.colorScheme.text.secondary ) {
    val themeStroke = AshinaTheme.stroke
    Box(modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = themeStroke.small)) {
        Box(Modifier.fillMaxWidth().height(themeStroke.small).background(color))
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun EditorActionSurfacePreview() {
    AshinaTheme(isDarkTheme = false) {
        EditorActionSurface()
    }
}
