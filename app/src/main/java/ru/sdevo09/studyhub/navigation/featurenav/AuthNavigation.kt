package ru.sdevo09.studyhub.navigation.featurenav

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.auth.presentation.screen.login.LoginScreen
import ru.sdevo09.auth.presentation.screen.recovery.RecoveryScreen
import ru.sdevo09.auth.presentation.shared.model.AuthIntent
import ru.sdevo09.auth.presentation.shared.model.AuthStep
import ru.sdevo09.auth.presentation.shared.model.AuthUiState
import ru.sdevo09.auth.presentation.viewmodel.AuthViewModel

@Serializable internal data object AuthGraph
@Serializable private data object LoginRoute
@Serializable private data object RecoveryRoute
@Serializable internal data object SignedInRoute

@Composable
private fun authModel(controller: NavHostController, entry: NavBackStackEntry): AuthViewModel {
    val graph = remember(entry) { controller.getBackStackEntry<AuthGraph>() }
    return koinViewModel(viewModelStoreOwner = graph)
}

/**
 * Extension-функция для сборки Auth-графа.
 * Лямбда signedInContent принимает userId и колбэк выхода (SignOut).
 */
internal fun NavGraphBuilder.authGraph(
    controller: NavHostController,
    onLanguageChange: (String) -> Unit,
    signedInContent: @Composable (userId: String, onSignOut: () -> Unit) -> Unit
) {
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
                signedInContent(session.userId) {
                    auth.dispatch(AuthIntent.Navigation.SignOut)
                }
            }
        } else if (state !is AuthUiState.Loading) {
            LaunchedEffect(entry) { controller.popBackStack<LoginRoute>(inclusive = false) }
        }
    }
}