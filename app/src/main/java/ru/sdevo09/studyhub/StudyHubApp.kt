package ru.sdevo09.studyhub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.auth.presentation.model.AuthIntent
import ru.sdevo09.auth.presentation.model.AuthUiState
import ru.sdevo09.auth.presentation.screen.AuthScreen
import ru.sdevo09.auth.presentation.viewmodel.AuthViewModel
import ru.sdevo09.studyhub.navigation.SignedInNavigation

/** Выбирает экран входа или граф навигации текущей сессии. */
@Composable
fun StudyHubApp(darkTheme: Boolean, onLanguageChange: (String) -> Unit, onThemeChange: (Boolean) -> Unit) {
    val auth: AuthViewModel = koinViewModel()
    val state by auth.uiState.collectAsStateWithLifecycle()
    val session = (state as? AuthUiState.SignedIn)?.session
    if (session != null) {
        key(session.userId, session.expiresAt) {
            SignedInNavigation(
                userId = session.userId,
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onSignOut = { auth.dispatch(AuthIntent.Navigation.SignOut) },
            )
        }
    } else {
        AuthScreen(state, auth::dispatch, auth.effects, onLanguageChange)
    }
}
