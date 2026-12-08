package ru.sdevo09.studyhub.navigation.featurenav

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.*
import androidx.navigation.navigation
import kotlinx.serialization.Serializable
import ru.sdevo09.chats.presentation.screen.chatdetail.ChatDetailScreen
import ru.sdevo09.chats.presentation.screen.chatlist.ChatListScreen

@Serializable internal data object ChatsGraph
@Serializable internal data object ChatListRoute
@Serializable internal data class ChatDetailRoute(val channelId: String)

@Composable
internal fun ChatsNavigation(onTeacher: (String) -> Unit, onBarVisibilityChange: (Boolean) -> Unit) {
    val controller = rememberNavController()
    val entry by controller.currentBackStackEntryAsState()
    var listBarVisible by rememberSaveable { mutableStateOf(true) }
    val showBottomBar = entry?.destination?.hasRoute<ChatListRoute>() == true && listBarVisible
    SideEffect { onBarVisibilityChange(showBottomBar) }
    NavHost(controller, startDestination = ChatsGraph) {
        navigation<ChatsGraph>(startDestination = ChatListRoute) {
            composable<ChatListRoute> {
                ChatListScreen(
                    onNavigateToDetail = { controller.navigate(ChatDetailRoute(it)) { launchSingleTop = true } },
                    onBarVisibilityChange = { listBarVisible = it },
                    onTeacher = onTeacher,
                )
            }
            composable<ChatDetailRoute> {
                ChatDetailScreen(onBack = { controller.navigateUp() }, onTeacher = onTeacher)
            }
        }
    }
}
