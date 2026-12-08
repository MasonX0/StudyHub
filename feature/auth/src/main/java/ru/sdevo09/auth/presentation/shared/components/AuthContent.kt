// Назначение: Компонент интерфейса AuthContent для авторизации.
package ru.sdevo09.auth.presentation.shared.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.sdevo09.auth.R
import ru.sdevo09.auth.presentation.shared.components.authfield.AuthField
import ru.sdevo09.auth.presentation.shared.model.AuthDisplayState
import ru.sdevo09.auth.presentation.shared.model.AuthFieldIntent
import ru.sdevo09.auth.presentation.shared.model.AuthIntent
import ru.sdevo09.auth.presentation.shared.model.AuthStep
import ru.sdevo09.auth.presentation.shared.model.AuthUiState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface

@Composable
internal fun AuthContent(state: AuthUiState, display: AuthDisplayState, onIntent: (AuthIntent) -> Unit, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val themeTypography = AshinaTheme.typography
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(start = spacing.s500, end = spacing.s500, bottom = spacing.s500,
                top = spacing.s300),
        verticalArrangement = Arrangement.spacedBy(spacing.s300),
    ) {
        display.avatar?.let { avatar ->
            Spacer(Modifier.height(spacing.s200))
            Image(painterResource(avatar), contentDescription = null,
                modifier = Modifier.align(Alignment.CenterHorizontally).size(170.dp).clip(CircleShape),
                contentScale = ContentScale.Crop)
        }
        if (state.form.step == AuthStep.Email) {
            Column(
                Modifier.fillMaxWidth().padding(top = spacing.s600, bottom = spacing.s500),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.s100),
            ) {
                Image(painterResource(StudyStrings.drawable.ic_studyhub_mail), null,
                    Modifier.size(60.dp), colorFilter = ColorFilter.tint(colors.other.accentPrimary))
                Text(stringResource(R.string.auth_forgot), style = themeTypography.headline.emphasized,
                    color = colors.text.primary)
                Text(stringResource(R.string.auth_recovery_email_hint), Modifier.padding(horizontal = spacing.s600),
                    textAlign = TextAlign.Center, style = themeTypography.body.regular,
                    color = colors.text.secondary)
            }
        } else {
            Text(
                display.title,
                modifier = if (display.avatar == null) Modifier else Modifier.align(Alignment.CenterHorizontally),
                style = if (display.avatar == null) themeTypography.headline.emphasized else themeTypography.display.emphasized,
                color = if (display.avatar == null) colors.text.primary else colors.other.accentPrimary,
            )
        }
        display.hint?.let { Text(it, style = themeTypography.body.regular, color = colors.text.secondary) }
        display.fields.forEach { field ->
            AuthField(field.state, onIntent = { event ->
                when (event) {
                    is AuthFieldIntent.Edit -> onIntent(field.edit(event.text))
                    AuthFieldIntent.ToggleVisibility -> onIntent(AuthIntent.Form.TogglePasswordVisibility)
                }
            }, modifier = Modifier.fillMaxWidth())
        }
        display.requirements?.let { requirements ->
            Column(Modifier.fillMaxWidth().background(colors.other.accentSubtle, RoundedCornerShape(shapes.medium))
                .padding(spacing.s400), verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
                Text(stringResource(R.string.auth_password_strength), style = themeTypography.body.emphasized,
                    color = colors.text.primary)
                Text(requirements, style = themeTypography.body.regular, color = colors.text.secondary)
            }
        }
        display.error?.let { Text(it, color = colors.other.noteHigh) }
        PrimaryButton(
            display.submit,
            onIntent = { onIntent(AuthIntent.Form.Submit) },
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.form.step == AuthStep.Email) {
            EditorActionSurface(Modifier.align(Alignment.End).width(135.dp))
            Text(stringResource(R.string.auth_recovery_code_hint), Modifier.align(Alignment.End),
                style = themeTypography.body.regular, color = colors.text.secondary)
        }
        display.footer?.let {
            Text(it, modifier = Modifier.align(Alignment.CenterHorizontally).widthIn(max = 300.dp),
                textAlign = TextAlign.Center,
                style = themeTypography.body.regular, color = colors.text.primary)
            EditorActionSurface(Modifier.align(Alignment.CenterHorizontally).width(135.dp))
        }
        display.action?.let { action ->
            Text(
                action.label,
                modifier = Modifier.align(Alignment.End)
                    .clickable(enabled = action.enabled, role = Role.Button) { onIntent(action.intent) }
                    .padding(vertical = spacing.s100),
                style = themeTypography.body.emphasized,
                color = if (action.enabled) colors.other.accentPrimary else colors.other.disabledForeground,
            )
        }
        if (display.avatar != null) {
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.auth_version), style = themeTypography.body.emphasized,
                color = colors.text.secondary)
        }
    }
}
