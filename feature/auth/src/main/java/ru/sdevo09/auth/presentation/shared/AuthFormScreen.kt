// Назначение: Показывает форму текущего шага и обрабатывает действия авторизации.
package ru.sdevo09.auth.presentation.shared

import ru.sdevo09.auth.presentation.shared.utils.toDisplayState
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.auth.presentation.shared.components.AuthContent
import ru.sdevo09.auth.presentation.shared.components.AuthEffectHandler
import ru.sdevo09.auth.presentation.shared.components.AuthHeader
import ru.sdevo09.auth.presentation.shared.model.AuthEffect
import ru.sdevo09.auth.presentation.shared.model.AuthIntent
import ru.sdevo09.auth.presentation.shared.model.AuthUiState
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun AuthFormScreen(
    state: AuthUiState,
    onIntent: (AuthIntent) -> Unit,
    effects: Flow<AuthEffect>,
    onLanguageChange: (String) -> Unit,
) {
    val display = state.toDisplayState(LocalContext.current.resources)
    BackHandler(enabled = display.back) { onIntent(AuthIntent.Navigation.Back) }
    Scaffold(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        containerColor = AshinaTheme.colorScheme.background.secondary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { AuthHeader(state, display, onIntent, onLanguageChange) },
    ) { padding ->
        AuthContent(state, display, onIntent, Modifier.padding(padding).consumeWindowInsets(padding))
    }
    AuthEffectHandler(effects, onIntent)
}
