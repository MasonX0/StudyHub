package ru.sdevo09.auth.presentation.screen
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import android.content.res.Resources

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.auth.R
import ru.sdevo09.auth.presentation.component.AuthEffectHandler
import ru.sdevo09.auth.presentation.component.authfield.AuthField
import ru.sdevo09.auth.presentation.component.authfield.AuthFieldAppearance
import ru.sdevo09.auth.presentation.component.authfield.AuthFieldIntent
import ru.sdevo09.auth.presentation.component.authfield.AuthFieldState
import ru.sdevo09.auth.presentation.model.AuthEffect
import ru.sdevo09.auth.presentation.model.AuthIntent
import ru.sdevo09.auth.presentation.model.AuthStep
import ru.sdevo09.auth.presentation.model.AuthUiState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState

@Composable
fun AuthScreen(
    state: AuthUiState,
    onIntent: (AuthIntent) -> Unit,
    effects: Flow<AuthEffect>,
    onLanguageChange: (String) -> Unit,
) {
    val themeTypography = AshinaTheme.typography
    val display = state.toDisplayState(LocalContext.current.resources)
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val spacing = AshinaTheme.spacing
    val back = { onIntent(AuthIntent.Navigation.Back) }
    BackHandler(enabled = display.back, onBack = back)
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background.secondary).safeDrawingPadding().imePadding()) {
        val availableHeight = maxHeight
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = availableHeight)
                .padding(start = spacing.s500, end = spacing.s500, bottom = spacing.s500,
                    top = if (display.avatar != null) spacing.s0 else spacing.s500),
            verticalArrangement = Arrangement.spacedBy(spacing.s300),
        ) {
            display.avatar?.let { avatar ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.s300, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically) {
                    ActionIcon(
                        ActionIconState(StudyStrings.drawable.ic_studyhub_auth_info, stringResource(R.string.auth_about)),
                        onIntent = { onIntent(AuthIntent.Navigation.ShowInformation) },
                    )
                    val languageMenu = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                    Box(Modifier.size(44.dp).background(colors.other.accentTint, RoundedCornerShape(shapes.medium))
                        .clickable(role = Role.Button) { languageMenu.value = true },
                        contentAlignment = Alignment.Center) {
                        androidx.compose.material3.DropdownMenu(languageMenu.value, { languageMenu.value = false }) {
                            listOf("ru" to "Русский", "en" to "English").forEach { (tag, label) ->
                                androidx.compose.material3.DropdownMenuItem(text = { Text(label) }, onClick = {
                                    languageMenu.value = false
                                    onLanguageChange(tag)
                                })
                            }
                        }
                        Image(painterResource(StudyStrings.drawable.ic_studyhub_auth_language),
                            contentDescription = stringResource(R.string.auth_language),
                            modifier = Modifier.size(spacing.s600), colorFilter = ColorFilter.tint(colors.icon.primary))
                    }
                }
                Spacer(Modifier.height(spacing.s200))
                Image(painterResource(avatar), contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterHorizontally).size(170.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop)
            }
            if (display.back) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.s300),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ActionIcon(
                        ActionIconState(StudyStrings.drawable.ic_studyhub_back, stringResource(R.string.auth_back),
                            interaction = if (display.loading) InteractionState.Disabled else InteractionState.Default),
                        onIntent = { back() },
                    )
                    val title = when (state.form.step) {
                        AuthStep.Email, AuthStep.Code -> stringResource(R.string.auth_restore_access)
                        AuthStep.Reset, AuthStep.Success -> stringResource(R.string.auth_change_password)
                        AuthStep.Login -> display.title
                    }
                    Text(title, style = themeTypography.title.emphasized, color = colors.text.primary)
                }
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
    AuthEffectHandler(effects, onIntent)
}

private data class AuthDisplayState(
    val title: String,
    val submit: PrimaryButtonState,
    val loading: Boolean,
    val back: Boolean,
    val avatar: Int?,
    val fields: List<AuthDisplayField>,
    val hint: String?,
    val footer: String?,
    val requirements: String?,
    val error: String?,
    val action: AuthDisplayAction?,
)

private data class AuthDisplayField(val state: AuthFieldState, val edit: (String) -> AuthIntent)
private data class AuthDisplayAction(val label: String, val intent: AuthIntent, val enabled: Boolean)

private fun AuthUiState.toDisplayState(resources: Resources): AuthDisplayState {
    val loading = this is AuthUiState.Loading
    val error = (this as? AuthUiState.Error)?.message?.let { resources.getString(it) }
    val step = form.step
    val login = step == AuthStep.Login
    val reset = step == AuthStep.Reset
    val code = step == AuthStep.Code
    val appearance = if (error == null) AuthFieldAppearance.Default else AuthFieldAppearance.Error
    val title = when (step) {
        AuthStep.Login -> resources.getString(R.string.auth_brand)
        AuthStep.Email -> resources.getString(R.string.auth_recover)
        AuthStep.Code -> resources.getString(R.string.auth_check_mail)
        AuthStep.Reset -> resources.getString(R.string.auth_new_password_title)
        AuthStep.Success -> resources.getString(R.string.auth_changed)
    }
    val button = when (step) {
        AuthStep.Login -> resources.getString(R.string.auth_sign_in)
        AuthStep.Email -> resources.getString(R.string.auth_send)
        AuthStep.Code -> resources.getString(R.string.auth_confirm)
        AuthStep.Reset -> resources.getString(R.string.auth_save_password)
        AuthStep.Success -> resources.getString(R.string.auth_return)
    }
    val fields = buildList {
        if (login || step == AuthStep.Email) add(AuthDisplayField(
            AuthFieldState(resources.getString(R.string.auth_email), form.email, KeyboardType.Email, !loading, appearance = appearance),
            { AuthIntent.Form.EditEmail(it) },
        ))
        if (login || reset) add(AuthDisplayField(
            AuthFieldState(
                if (reset) resources.getString(R.string.auth_new_password) else resources.getString(R.string.auth_password), form.password, KeyboardType.Password, !loading,
                hidden = !form.passwordVisible, toggleLabel = if (form.passwordVisible) resources.getString(R.string.auth_hide) else resources.getString(R.string.auth_show),
                appearance = appearance,
            ), { AuthIntent.Form.EditPassword(it) },
        ))
        if (code) add(AuthDisplayField(
            AuthFieldState(resources.getString(R.string.auth_code), form.code, KeyboardType.Number, !loading, appearance = appearance),
            { AuthIntent.Form.EditCode(it) },
        ))
        if (reset) add(AuthDisplayField(
            AuthFieldState(resources.getString(R.string.auth_repeat), form.repeat, KeyboardType.Password, !loading,
                hidden = !form.passwordVisible, appearance = appearance), { AuthIntent.Form.EditRepeatedPassword(it) },
        ))
    }
    return AuthDisplayState(
        title, PrimaryButtonState(button, !loading && form.canSubmit), loading, !login,
        R.drawable.auth_avatar.takeIf { login }, fields,
        hint = when {
            login -> resources.getString(R.string.auth_login_hint)
            code -> resources.getString(R.string.auth_sent, form.email.trim())
            else -> null
        },
        footer = resources.getString(R.string.auth_footer).takeIf { login },
        requirements = resources.getString(R.string.auth_requirements).takeIf { reset },
        error = error,
        action = when {
            code -> AuthDisplayAction(
                if (form.resendIn > 0) resources.getString(R.string.auth_resend_in, form.resendIn) else resources.getString(R.string.auth_resend),
                AuthIntent.Recovery.ResendCode, !loading && form.resendIn == 0,
            )
            else -> null
        },
    )
}
