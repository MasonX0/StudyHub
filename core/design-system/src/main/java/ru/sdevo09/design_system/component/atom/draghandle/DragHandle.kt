package ru.sdevo09.design_system.component.atom.draghandle

import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun DragHandle(modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    Box(modifier.size(width = 40.dp, height = themeSpacing.s100)
        .background(colors.other.borderDefault, CircleShape))
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DragHandlePreview() {
    AshinaTheme(isDarkTheme = false) {
        DragHandle()
    }
}
