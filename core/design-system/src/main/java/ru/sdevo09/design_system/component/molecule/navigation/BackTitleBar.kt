package ru.sdevo09.design_system.component.molecule.navigation
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.state.InteractionState

@Composable
fun BackTitleBar(state: BackTitleBarState, onIntent: (BackTitleBarIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    Row(
        modifier.fillMaxWidth().height(64.dp).padding(horizontal = spacing.s500),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s300),
    ) {
        ActionIcon(
            state = ActionIconState(
                R.drawable.ic_studyhub_back,
                stringResource(R.string.studyhub_icon_back),
                interaction = if (state.backEnabled) InteractionState.Default else InteractionState.Disabled,
            ),
            onIntent = { onIntent(BackTitleBarIntent.Back) },
        )
        Text(
            text = state.title,
            modifier = Modifier.weight(1f),
            color = colors.text.primary,
            style = themeTypography.title.emphasized,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun BackTitleBarPreview() {
    AshinaTheme(isDarkTheme = false) {
        Column {
            BackTitleBar(BackTitleBarState(stringResource(StudyLocale.string.studyhub_ui_preview_schedule)), {})
            BackTitleBar(BackTitleBarState(stringResource(StudyLocale.string.studyhub_ui_preview_schedule), backEnabled = false), {})
        }
    }
}
