// Назначение: Подключает граф блокнота и глобальный маршрут настроек.
package ru.sdevo09.studyhub.navigation

import androidx.compose.runtime.setValue
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import ru.sdevo09.design_system.component.screen.PlaceholderScreen
import ru.sdevo09.studyhub.navigation.routes.NotesRoute
import ru.sdevo09.studyhub.navigation.routes.PlaceholderRoute
import ru.sdevo09.studyhub.navigation.routes.ScheduleRoute
import ru.sdevo09.studyhub.navigation.utils.slideDirectionTo

/** Связывает типизированные маршруты с экранами и их навигационными действиями. */
@Composable
internal fun StudyHubNavHost(
    navController: NavHostController,
    userId: String,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    tabs: @Composable () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = ScheduleRoute,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(
                initialState.destination.slideDirectionTo(targetState.destination, false),
                tween(260),
            )
        },
        exitTransition = {
            slideOutOfContainer(
                initialState.destination.slideDirectionTo(targetState.destination, false),
                tween(260),
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                initialState.destination.slideDirectionTo(targetState.destination, true),
                tween(260),
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                initialState.destination.slideDirectionTo(targetState.destination, true),
                tween(260),
            )
        },
    ) {
        composable<ScheduleRoute> { tabs() }
        composable<NotesRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<NotesRoute>()
            NotesNavigation(route, userId) { navController.navigateUp() }

        }
        composable<SettingsRoute> {
            ru.sdevo09.profile.presentation.screen.settings.SettingsScreen(darkTheme, onThemeChange) { navController.navigateUp() }
        }
        composable<PlaceholderRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<PlaceholderRoute>()
            var showFeedback by androidx.compose.runtime.remember(route.title) { androidx.compose.runtime.mutableStateOf(true) }
            if (showFeedback) ru.sdevo09.design_system.component.molecule.feedbacktoast.TransientFeedbackToast(route.title) { showFeedback = false }
            PlaceholderScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
