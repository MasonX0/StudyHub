// Назначение: Связывает три маршрута профиля с общей ViewModel и контроллером навигации.
package ru.sdevo09.studyhub.navigation.featurenav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.profile.presentation.screen.group.GroupScreen
import ru.sdevo09.profile.presentation.screen.overview.ProfileOverviewScreen
import ru.sdevo09.profile.presentation.screen.performance.PerformanceScreen
import ru.sdevo09.profile.presentation.shared.ProfileViewModel
import ru.sdevo09.profile.presentation.shared.model.ProfilePage

@Serializable private data object ProfileGraph
@Serializable private data object OverviewRoute
@Serializable private data object GroupRoute
@Serializable private data object PerformanceRoute

@Composable
internal fun ProfileNavigation(onNotes: () -> Unit, onSignOut: () -> Unit, onMock: (String) -> Unit,
    onSettings: () -> Unit, onBarVisibility: (Boolean) -> Unit) {
    val controller = rememberNavController()
    val current by controller.currentBackStackEntryAsState()
    var menuOpen by remember { mutableStateOf(false) }
    SideEffect { onBarVisibility(!menuOpen && current?.destination?.hasRoute<OverviewRoute>() != false) }
    val open: (ProfilePage) -> Unit = { page ->
        when (page) {
            ProfilePage.Profile -> controller.popBackStack<OverviewRoute>(false)
            ProfilePage.Group -> controller.navigate(GroupRoute) { launchSingleTop = true }
            ProfilePage.Performance -> controller.navigate(PerformanceRoute) { launchSingleTop = true }
            ProfilePage.Settings -> onSettings()
        }
    }
    val back: () -> Unit = { controller.popBackStack() }
    NavHost(controller, startDestination = ProfileGraph) {
        navigation<ProfileGraph>(startDestination = OverviewRoute) {
            composable<OverviewRoute> { entry ->
                val owner = remember(entry) { controller.getBackStackEntry<ProfileGraph>() }
                val vm: ProfileViewModel = koinViewModel(viewModelStoreOwner = owner)
                ProfileOverviewScreen(vm, open, back, onNotes, onSignOut, onMock) { menuOpen = it }
            }
            composable<GroupRoute> { entry ->
                val owner = remember(entry) { controller.getBackStackEntry<ProfileGraph>() }
                val vm: ProfileViewModel = koinViewModel(viewModelStoreOwner = owner)
                GroupScreen(vm, back)
            }
            composable<PerformanceRoute> { entry ->
                val owner = remember(entry) { controller.getBackStackEntry<ProfileGraph>() }
                val vm: ProfileViewModel = koinViewModel(viewModelStoreOwner = owner)
                PerformanceScreen(vm, back)
            }
        }
    }
}
