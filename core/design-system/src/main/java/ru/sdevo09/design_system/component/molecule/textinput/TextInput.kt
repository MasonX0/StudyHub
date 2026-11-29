package ru.sdevo09.design_system.component.molecule.textinput
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun TextInput(state: TextInputState, onIntent: (String) -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val themeColors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.medium)
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val colors = state.toColors(focused, themeColors)
    BasicTextField(
        value = state.value,
        onValueChange = onIntent,
        modifier = modifier.fillMaxWidth().heightIn(min = 62.dp)
            .background(themeColors.background.secondary, shape)
            .border(themeStroke.small, colors.border, shape)
            .semantics { contentDescription = state.label },
        enabled = state.enabled,
        singleLine = state.singleLine,
        interactionSource = interactions,
        textStyle = typography.title.regular.copy(color = colors.text),
        cursorBrush = SolidColor(themeColors.other.accentPrimary),
        decorationBox = { input ->
            Column(
                Modifier.padding(horizontal = spacing.s400 + themeStroke.small, vertical = spacing.s200 + themeStroke.small),
                verticalArrangement = Arrangement.spacedBy(spacing.s100),
            ) {
                Text(state.label, style = typography.label.regular, color = colors.label)
                Box(Modifier.fillMaxWidth().heightIn(min = spacing.s600)) {
                    if (state.value.isEmpty()) {
                        state.placeholder?.let { Text(it, style = typography.title.regular, color = colors.label) }
                    }
                    input()
                }
            }
        },
    )
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun TextInputPreview() {
    AshinaTheme {
        val themeSpacing = AshinaTheme.spacing
        Column(verticalArrangement = Arrangement.spacedBy(themeSpacing.s300)) {
            TextInput(TextInputState(stringResource(StudyLocale.string.studyhub_common_name), "", singleLine = true), onIntent = {})
            TextInput(TextInputState(stringResource(StudyLocale.string.studyhub_common_name), stringResource(StudyLocale.string.studyhub_ui_preview_physics), singleLine = true), onIntent = {})
            TextInput(TextInputState(stringResource(StudyLocale.string.studyhub_common_note), stringResource(StudyLocale.string.studyhub_ui_preview_outline)), onIntent = {})
            TextInput(TextInputState(stringResource(StudyLocale.string.studyhub_common_name), stringResource(StudyLocale.string.studyhub_ui_preview_physics), enabled = false), onIntent = {})
        }
    }
}
