// Назначение: Компонент интерфейса ProfileAction для профиля.
package ru.sdevo09.profile.presentation.screen.overview.components.profileaction

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR

@Composable
internal fun ProfileAction(title: String, subtitle: String, icon: Int, showArrow: Boolean, onIntent: () -> Unit) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val stroke = AshinaTheme.stroke
    val typography = AshinaTheme.typography
    val shapes = AshinaTheme.shape
    val shape = RoundedCornerShape(shapes.small)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 58.dp).clip(shape).border(stroke.small, colors.other.strongOutline, shape)
            .clickable(onClick = onIntent).padding(start = 23.dp, end = spacing.s300),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Icon(painterResource(icon), null, Modifier.size(spacing.s600), tint = colors.other.accentPrimary)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
            Text(title, style = typography.body.emphasized, color = colors.text.primary)
            Text(subtitle, style = typography.label.regular, color = colors.text.secondary)
        }
        if (showArrow) {
            Icon(painterResource(DesignR.drawable.ic_studyhub_back), null,
                Modifier.size(spacing.s400).rotate(180f), tint = colors.icon.secondary)
        }
    }
}
@Preview(widthDp = 350, showBackground = true)
@Composable
private fun ProfileActionPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            ProfileAction(
                title = "Hooow",
                subtitle = "Hooow",
                icon = DesignR.drawable.ic_studyhub_check,
                showArrow = true,
                onIntent = {},
            )
            ProfileAction(
                title = "Hooow",
                subtitle = "Hooow",
                icon = DesignR.drawable.ic_studyhub_person,
                showArrow = false,
                onIntent = {},
            )
        }
    }
}
