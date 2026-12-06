package ru.sdevo09.studyhub.navigation

import ru.sdevo09.design_system.gesture.horizontalSwipe
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.chats.presentation.viewmodel.ChatViewModel
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBar
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarDestination
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarIntent
import ru.sdevo09.profile.presentation.model.ProfilePage
import ru.sdevo09.profile.presentation.model.ProfileState
import ru.sdevo09.profile.presentation.viewmodel.ProfileViewModel
import ru.sdevo09.schedule.presentation.component.scheduletools.toBottomBarAppearance
import ru.sdevo09.schedule.presentation.model.ScheduleToolsMode
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleViewModel

/** Размещает граф активной сессии и общую панель вкладок. */
@Composable
internal fun SignedInNavigation(
    userId: String,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    var menuVisible by remember { mutableStateOf(false) }
    val bottomBar = entry?.let { current ->
        val schedule = sessionSchedule(navController, current, userId)
        val appearance by remember(schedule) {
            schedule.schedule.map { it.toBottomBarAppearance() }.distinctUntilChanged()
        }.collectAsStateWithLifecycle(schedule.schedule.value.toBottomBarAppearance())
        val bar = current.destination.toBottomBarState(appearance)
        bar?.takeIf {
            when (it.selected) {
                BottomBarDestination.Schedule -> {
                    val mode by schedule.toolsMode.collectAsStateWithLifecycle()
                    mode != ScheduleToolsMode.Search
                }
                BottomBarDestination.Chats -> {
                    val chat: ChatViewModel = koinViewModel(viewModelStoreOwner = current)
                    val visible by remember(chat) {
                        chat.uiState.map { it.showsBottomBar() }.distinctUntilChanged()
                    }.collectAsStateWithLifecycle(chat.uiState.value.showsBottomBar())
                    visible
                }
                BottomBarDestination.Profile -> {
                    val profile: ProfileViewModel = koinViewModel(viewModelStoreOwner = current)
                    val state by profile.uiState.collectAsStateWithLifecycle()
                    val page = (state as? ProfileState.Content)?.pages?.lastOrNull()
                    !menuVisible && (page == null || page == ProfilePage.Profile)
                }
            }
        }
    }
    fun switchTab(destination: BottomBarDestination) {
        if (navController.currentBackStackEntry?.lifecycle?.currentState != Lifecycle.State.RESUMED ||
            destination == bottomBar?.selected) return
        navController.navigate(destination.toRoute()) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing

    Scaffold(containerColor = colors.background.secondary) { padding ->
        Box(Modifier.fillMaxSize()) {
            StudyHubNavHost(navController, userId, darkTheme, onThemeChange, onSignOut,
                onMenuVisibility = { menuVisible = it },
                modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding().clipToBounds().horizontalSwipe(bottomBar != null) { right ->
                    bottomBar?.selected?.let { current ->
                        val next = BottomBarDestination.ordered.indexOf(current) + if (right) -1 else 1
                        BottomBarDestination.ordered.getOrNull(next)?.let(::switchTab)
                    }
                })
            bottomBar?.let { state ->
                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .navigationBarsPadding().padding(bottom = spacing.s500),
                    contentAlignment = Alignment.Center,
                ) {
                    BottomBar(state, onIntent = { intent ->
                        if (intent is BottomBarIntent.Navigate) switchTab(intent.destination)
                    })
                }
            }
        }
    }
}
/** Расписание общее для вкладок: цвет нижней панели зависит от текущей пары. */
@Composable
internal fun sessionSchedule(controller: NavHostController, entry: NavBackStackEntry, userId: String): ScheduleViewModel {
    val owner = remember(controller, entry) { controller.getBackStackEntry(controller.graph.id) }
    return koinViewModel(viewModelStoreOwner = owner) { parametersOf(userId) }
}

/** Скрывает вкладки внутри канала и архива, включая промежуточную загрузку. */
internal fun ChatScreenState.showsBottomBar(): Boolean {
    val content = when (this) {
        is ChatScreenState.Content -> this
        is ChatScreenState.Error -> previous
        is ChatScreenState.Loading -> previous
    }
    return content?.list?.archived != true && content?.openChannelId == null
}
