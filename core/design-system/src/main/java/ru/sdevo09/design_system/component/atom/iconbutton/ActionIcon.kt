package ru.sdevo09.design_system.component.atom.iconbutton
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.state.InteractionState

@Composable
fun ActionIcon(state: ActionIconState, onIntent: (ActionIconIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val display = state.toActionIconDisplayState(hovered, pressed, colors, shapes)
    Box(
        modifier.size(display.size)
            .clip(display.shape).background(display.background)
            .then(display.border?.let { Modifier.border(themeStroke.small, it, display.shape) } ?: Modifier)
            .clickable(interactionSource = source, indication = null, enabled = display.enabled, role = Role.Button,
                onClick = { onIntent(ActionIconIntent.Click) }),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(display.icon), contentDescription = display.description,
            tint = display.tint,
            modifier = Modifier.size(state.glyphSize))
    }
}


@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ActionIconPreview() {
    AshinaTheme(isDarkTheme = false) {
        val spacing = AshinaTheme.spacing
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
            ActionIconStyle.entries.forEach { style ->
                ActionIcon(ActionIconState(R.drawable.ic_studyhub_close, stringResource(StudyLocale.string.studyhub_common_close), style), onIntent = {})
            }
            ActionIcon(
                ActionIconState(R.drawable.ic_studyhub_close, stringResource(StudyLocale.string.studyhub_common_close), interaction = InteractionState.Disabled),
                onIntent = {},
            )
        }
    }
}
