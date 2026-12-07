// Назначение: Компонент интерфейса AuthEffectHandler для авторизации.
package ru.sdevo09.auth.presentation.shared.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.auth.R
import ru.sdevo09.auth.presentation.shared.model.AuthEffect
import ru.sdevo09.auth.presentation.shared.model.AuthIntent
import ru.sdevo09.design_system.component.organism.notice.NoticeDialog
import ru.sdevo09.design_system.component.organism.notice.NoticeDialogState
import ru.sdevo09.design_system.effect.EffectHandler

@Composable
internal fun AuthEffectHandler(effects: Flow<AuthEffect>, onIntent: (AuthIntent) -> Unit) {
    var info by rememberSaveable { mutableStateOf<Int?>(null) }
    EffectHandler(effects) { effect ->
        info = when (effect) {
            AuthEffect.ShowInformation -> R.string.auth_information
            AuthEffect.DismissInformation -> null
        }
    }
    info?.let { message ->
        val close = { onIntent(AuthIntent.Navigation.DismissInformation) }
        NoticeDialog(NoticeDialogState(stringResource(R.string.auth_app_name), stringResource(message),
            stringResource(R.string.auth_ok)), onIntent = close)
    }
}
