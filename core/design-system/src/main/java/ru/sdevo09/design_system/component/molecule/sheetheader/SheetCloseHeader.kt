package ru.sdevo09.design_system.component.molecule.sheetheader
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import ru.sdevo09.design_system.R

@Composable
fun SheetCloseHeader(title: String, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeSpacing = AshinaTheme.spacing
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    Row(modifier.fillMaxWidth().padding(start = 25.dp, end = 15.dp), horizontalArrangement = Arrangement.spacedBy(themeSpacing.s200),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = themeTypography.title.emphasized, color = colors.text.secondary)
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(shapes.medium))
            .background(colors.other.noteLowBackground)
            .clickable(role = Role.Button, onClick = onIntent),
            contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.ic_studyhub_close), contentDescription = stringResource(R.string.studyhub_icon_close),
                modifier = Modifier.size(24.dp), colorFilter = ColorFilter.tint(colors.icon.primary))
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SheetCloseHeaderPreview() {
    AshinaTheme(isDarkTheme = false) {
        SheetCloseHeader(stringResource(StudyLocale.string.studyhub_common_sort), onIntent = {})
    }
}
