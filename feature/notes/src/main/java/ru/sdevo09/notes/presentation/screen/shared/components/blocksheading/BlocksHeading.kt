// Назначение: Компонент интерфейса BlocksHeading для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.components.blocksheading
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun BlocksHeading(title: String, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(title, style = themeTypography.title.emphasized, color = colors.text.primary)
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun BlocksHeadingPreview() {
    AshinaTheme(isDarkTheme = false) {
        BlocksHeading(stringResource(StudyLocale.string.studyhub_common_note_blocks))
    }
}
