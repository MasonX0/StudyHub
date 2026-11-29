package ru.sdevo09.studyhub.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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

@Composable
fun MainScreen(darkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
    val context = LocalContext.current.applicationContext

    var previewSignedIn by rememberSaveable { mutableStateOf(false) }
    KoinApplication(application = {
        androidContext(context)
        modules(authModule, scheduleModule, notesModule, chatsModule, learningModule, lessonNotesModule)
    }) {
        if (previewSignedIn) {
            SignedInNavigation(
                userId = "1",
                sessionKey = 0L,
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onSignOut = { previewSignedIn = false },
            )
        } else {
            val auth: AuthViewModel = koinViewModel()
            val state by auth.uiState.collectAsStateWithLifecycle()
            AuthScreen(state, auth::onIntent, auth.effects, onPreviewSignIn = { previewSignedIn = true })
        }
    }
}
