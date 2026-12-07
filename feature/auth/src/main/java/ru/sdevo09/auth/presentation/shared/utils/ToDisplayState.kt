// Назначение: Компонент интерфейса AuthContent для авторизации.
package ru.sdevo09.auth.presentation.shared.utils

import android.content.res.Resources
import androidx.compose.ui.text.input.KeyboardType
import ru.sdevo09.auth.R
import ru.sdevo09.auth.presentation.shared.components.AuthContent
import ru.sdevo09.auth.presentation.shared.model.AuthDisplayAction
import ru.sdevo09.auth.presentation.shared.model.AuthDisplayField
import ru.sdevo09.auth.presentation.shared.model.AuthDisplayState
import ru.sdevo09.auth.presentation.shared.model.AuthFieldAppearance
import ru.sdevo09.auth.presentation.shared.model.AuthFieldState
import ru.sdevo09.auth.presentation.shared.model.AuthIntent
import ru.sdevo09.auth.presentation.shared.model.AuthStep
import ru.sdevo09.auth.presentation.shared.model.AuthUiState
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState

internal fun AuthUiState.toDisplayState(resources: Resources): AuthDisplayState {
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
