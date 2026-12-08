// Назначение: Компонент интерфейса AuthField для авторизации.
package ru.sdevo09.auth.presentation.shared.components.authfield

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.auth.R
import ru.sdevo09.auth.presentation.shared.model.AuthFieldIntent
import ru.sdevo09.auth.presentation.shared.model.AuthFieldState
import ru.sdevo09.auth.presentation.shared.utils.toDisplayState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignResources
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.state.InteractionState

@Composable
internal fun AuthField(state: AuthFieldState, onIntent: (AuthFieldIntent) -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    var focused by remember { mutableStateOf(false) }
    val colors = AshinaTheme.colorScheme
    val display = state.toDisplayState(focused, colors)
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.medium)
    BasicTextField(
        value = state.value,
        onValueChange = { onIntent(AuthFieldIntent.Edit(it)) },
        modifier = modifier.onFocusChanged { focused = it.isFocused }.heightIn(min = 54.dp)
            .background(colors.background.secondary, shape).border(themeStroke.small, display.outline, shape)
            .semantics { contentDescription = state.label },
        enabled = state.enabled,
        singleLine = true,
        textStyle = typography.body.regular.copy(color = display.foreground),
        keyboardOptions = KeyboardOptions(keyboardType = state.keyboard),
        visualTransformation = display.transformation,
        cursorBrush = SolidColor(colors.other.accentPrimary),
        decorationBox = { input ->
            Row(
                Modifier.padding(horizontal = spacing.s400, vertical = spacing.s200),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s100),
            ) {
                Column(Modifier.weight(1f)) {
                    display.caption?.let { Text(it, style = typography.label.regular, color = colors.text.secondary) }
                    Box {
                        display.placeholder?.let {
                            Text(it, style = typography.body.regular, color = colors.text.secondary)
                        }
                        input()
                    }
                }
                state.toggleLabel?.takeIf { state.value.isNotEmpty() }?.let { label ->
                    val icon = if (state.hidden) DesignResources.drawable.ic_studyhub_auth_eye
                        else DesignResources.drawable.ic_studyhub_auth_eye_off
                    ActionIcon(
                        ActionIconState(icon, label, interaction =
                            if (state.enabled) InteractionState.Default else InteractionState.Disabled),
                        onIntent = { onIntent(AuthFieldIntent.ToggleVisibility) },
                    )
                }
            }
        },
    )
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun AuthFieldPreview() {
    AshinaTheme {
        val email = stringResource(R.string.auth_email)
        Column {
            AuthField(AuthFieldState(email, "", KeyboardType.Email, true), onIntent = {})
            AuthField(AuthFieldState(email, "student@example.com", KeyboardType.Email, true), onIntent = {})
            AuthField(AuthFieldState(email, "student@example.com", KeyboardType.Email, false), onIntent = {})
        }
    }
}
