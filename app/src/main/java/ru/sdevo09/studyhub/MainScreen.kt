package ru.sdevo09.studyhub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import ru.sdevo09.auth.presentation.model.AuthIntent
import ru.sdevo09.auth.presentation.model.AuthUiState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.auth.di.authModule
import ru.sdevo09.auth.presentation.screen.AuthScreen
import ru.sdevo09.auth.presentation.viewmodel.AuthViewModel
import androidx.compose.ui.platform.LocalContext
import org.koin.android.ext.koin.androidContext
import org.koin.compose.KoinApplication
import ru.sdevo09.chats.di.chatsModule
import ru.sdevo09.learning.di.learningModule
import ru.sdevo09.notes.di.notesModule
import ru.sdevo09.schedule.di.scheduleModule
import ru.sdevo09.studyhub.navigation.SignedInNavigation
import ru.sdevo09.studyhub.navigation.utils.lessonNotesModule

@Composable
fun MainScreen(darkTheme: Boolean, onLanguageChange: (String) -> Unit, onThemeChange: (Boolean) -> Unit) {
    val context = LocalContext.current.applicationContext

    KoinApplication(application = {
        androidContext(context)
        modules(authModule, scheduleModule, notesModule, chatsModule, learningModule,
            lessonNotesModule
        )
    }) {
        val auth: AuthViewModel = koinViewModel()
        val state by auth.uiState.collectAsStateWithLifecycle()
        val session = (state as? AuthUiState.SignedIn)?.session
        if (session != null) {
            SignedInNavigation(
                userId = session.userId,
                sessionKey = session.expiresAt,
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onSignOut = { auth.onIntent(AuthIntent.SignOut) },
            )
        } else {
            AuthScreen(state, auth::onIntent, auth.effects, onLanguageChange)
        }
    }
}
