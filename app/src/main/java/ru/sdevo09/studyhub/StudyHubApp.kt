// Назначение: Маршруты входа и восстановления используют одну модель графа до завершения сессии.
package ru.sdevo09.studyhub

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import androidx.navigation.navigation
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.auth.presentation.screen.login.LoginScreen
import ru.sdevo09.auth.presentation.screen.recovery.RecoveryScreen
import ru.sdevo09.auth.presentation.viewmodel.AuthViewModel
import ru.sdevo09.auth.presentation.shared.model.AuthIntent
import ru.sdevo09.auth.presentation.shared.model.AuthStep
import ru.sdevo09.auth.presentation.shared.model.AuthUiState
import ru.sdevo09.studyhub.navigation.SignedInNavigation

@Serializable private data object AuthGraph
@Serializable private data object LoginRoute
@Serializable private data object RecoveryRoute
@Serializable private data object SignedInRoute

@Composable
private fun authModel(controller: NavHostController, entry: NavBackStackEntry): AuthViewModel {
    val graph = remember(entry) { controller.getBackStackEntry<AuthGraph>() }
    return koinViewModel(viewModelStoreOwner = graph)
}

@Composable
fun StudyHubApp(darkTheme: Boolean, onLanguageChange: (String) -> Unit, onThemeChange: (Boolean) -> Unit) {
    val controller = rememberNavController()
    NavHost(controller, startDestination = AuthGraph) {
        navigation<AuthGraph>(startDestination = LoginRoute) {
            composable<LoginRoute> { entry ->
                val auth = authModel(controller, entry)
                val state by auth.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(state, entry) {
                    if (controller.currentBackStackEntry == entry) {
                        if (state is AuthUiState.SignedIn) controller.navigate(SignedInRoute)
                        else if (state.form.step != AuthStep.Login) controller.navigate(RecoveryRoute)
                    }
                }
                LoginScreen(auth, onLanguageChange)
            }
            composable<RecoveryRoute> { entry ->
                val auth = authModel(controller, entry)
                val state by auth.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(state.form.step) {
                    if (state.form.step == AuthStep.Login && controller.currentBackStackEntry == entry) controller.popBackStack()
                }
                RecoveryScreen(auth, onLanguageChange)
            }
        }
        composable<SignedInRoute> { entry ->
            val auth = authModel(controller, entry)
            val state by auth.uiState.collectAsStateWithLifecycle()
            val session = (state as? AuthUiState.SignedIn)?.session
            val activity = LocalContext.current as? Activity
            BackHandler { activity?.finish() }
            if (session != null) {
                key(session.userId, session.expiresAt) {
                    SignedInNavigation(session.userId, darkTheme, onThemeChange) {
                        auth.dispatch(AuthIntent.Navigation.SignOut)
                    }
                }
            } else if (state !is AuthUiState.Loading) {
                LaunchedEffect(entry) { controller.popBackStack<LoginRoute>(inclusive = false) }
            }
        }
    }
}
