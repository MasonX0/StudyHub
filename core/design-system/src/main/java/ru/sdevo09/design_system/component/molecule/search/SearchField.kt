package ru.sdevo09.design_system.component.molecule.search
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R

@Composable
fun SearchField(state: SearchFieldState, onIntent: (SearchFieldIntent) -> Unit, modifier: Modifier = Modifier, autoFocus: Boolean = false) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.medium)
    val textStyle = themeTypography.body.regular
    val iconColor = colors.icon.secondary
    val stroke = if (state.showClose) themeStroke.medium else themeStroke.small
    val outline = if (state.showClose) colors.icon.primary else colors.other.borderDefault
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(autoFocus, state.enabled) {
        if (autoFocus && state.enabled) focusRequester.requestFocus()
    }
    BasicTextField(
        value = state.query,
        onValueChange = { onIntent(SearchFieldIntent.Change(it)) },
        modifier = modifier.focusRequester(focusRequester).height(52.dp).clip(shape)
            .background(colors.background.secondary)
            .border(stroke, outline, shape)
            .semantics { contentDescription = state.hint },
        enabled = state.enabled,
        singleLine = true,
        textStyle = textStyle.copy(color = colors.text.secondary),
        cursorBrush = SolidColor(colors.other.accentPrimary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onIntent(SearchFieldIntent.Submit) }),
        decorationBox = { input ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(48.dp), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_studyhub_search_field), contentDescription = null, modifier = Modifier.size(24.dp), tint = iconColor)
                }
                Box(Modifier.weight(1f).padding(start = spacing.s100, end = spacing.s300)) {
                    if (state.query.isEmpty()) Text(state.hint, color = colors.text.secondary, style = textStyle)
                    input()
                }
                if (state.showClose) Icon(
                    painterResource(R.drawable.ic_studyhub_close), stringResource(R.string.studyhub_icon_close_search),
                    Modifier.size(32.dp).clickable(role = Role.Button) { onIntent(SearchFieldIntent.Close) }
                        .padding(spacing.s100), tint = colors.icon.primary,
                )
            }
        },
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SearchFieldPreview() {
    AshinaTheme(isDarkTheme = false) {
        Column {
            SearchField(SearchFieldState("", stringResource(StudyLocale.string.studyhub_ui_preview_chat_search)), {})
            SearchField(SearchFieldState(stringResource(StudyLocale.string.studyhub_ui_preview_physics), stringResource(StudyLocale.string.studyhub_ui_preview_chat_search), showClose = true), {})
            SearchField(SearchFieldState("", stringResource(StudyLocale.string.studyhub_ui_preview_chat_search), enabled = false), {})
        }
    }
}
