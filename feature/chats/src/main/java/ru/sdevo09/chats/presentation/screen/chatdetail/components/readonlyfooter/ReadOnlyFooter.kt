// Назначение: Показывает пояснение, когда отправка сообщений недоступна.
package ru.sdevo09.chats.presentation.screen.chatdetail.components.readonlyfooter
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun ReadOnlyFooter(label: String, modifier: Modifier = Modifier) {
    val themeSpacing = AshinaTheme.spacing
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    Box(
        modifier.fillMaxWidth().heightIn(min = 55.dp).background(colors.background.secondary, CircleShape)
            .border(themeStroke.small, colors.other.accentTint, CircleShape)
            .padding(horizontal = themeSpacing.s400, vertical = themeSpacing.s200),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = themeTypography.label.regular, color = colors.text.secondary,
            textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun ReadOnlyFooterPreview() {
    AshinaTheme(isDarkTheme = false) {
        ReadOnlyFooter(stringResource(StudyLocale.string.studyhub_ui_preview_readonly))
    }
}
