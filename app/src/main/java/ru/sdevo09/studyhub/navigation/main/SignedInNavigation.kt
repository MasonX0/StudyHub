// Назначение: Отображает вкладки приложения и учитывает видимость панели на дочерних маршрутах.
package ru.sdevo09.studyhub.navigation.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.organism.navigation.bottombar.*
import ru.sdevo09.studyhub.navigation.routes.NotesRoute
import ru.sdevo09.studyhub.navigation.routes.PlaceholderRoute
import ru.sdevo09.studyhub.navigation.routes.SettingsRoute
import ru.sdevo09.studyhub.navigation.featurenav.ChatsNavigation
import ru.sdevo09.studyhub.navigation.featurenav.ProfileNavigation
import ru.sdevo09.studyhub.navigation.featurenav.ScheduleNavigation

@Composable
internal fun SignedInNavigation(
    userId: String,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()
    Scaffold(containerColor = AshinaTheme.colorScheme.background.secondary) { padding ->
        StudyHubNavHost(
            navController = navController,
            userId = userId,
            darkTheme = darkTheme,
            onThemeChange = onThemeChange,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding()
                .clipToBounds(),
        ) {
            SignedInTabs(
                userId, darkTheme, onThemeChange, onSignOut,
                onNotes = { navController.navigate(it) },
                onSettings = { navController.navigate(SettingsRoute) },
                onPlaceholder = { navController.navigate(PlaceholderRoute(it)) },
            )
        }
    }
}

@Composable
private fun SignedInTabs(
    userId: String,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onNotes: (NotesRoute) -> Unit,
    onSettings: () -> Unit,
    onPlaceholder: (String) -> Unit,
) {
    val tabs = BottomBarDestination.ordered
    val home = tabs.indexOf(BottomBarDestination.Schedule)
    val pager = rememberPagerState(initialPage = home) { tabs.size }
    val selected = tabs[pager.settledPage]
    val scope = rememberCoroutineScope()
    var appearance by remember { mutableStateOf(BottomBarAppearance.Idle) }
    var scheduleBarVisible by rememberSaveable { mutableStateOf(true) }
    var profileBarVisible by rememberSaveable { mutableStateOf(true) }
    var chatBarVisible by rememberSaveable { mutableStateOf(true) }
    val showBar = when (selected) {
        BottomBarDestination.Schedule -> scheduleBarVisible
        BottomBarDestination.Chats -> chatBarVisible
        BottomBarDestination.Profile -> profileBarVisible
    }

    BackHandler(enabled = selected != BottomBarDestination.Schedule) {
        scope.launch { pager.animateScrollToPage(home) }
    }
    Box(Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pager,
            key = { tabs[it].name },
            userScrollEnabled = showBar,
            modifier = Modifier.fillMaxSize(),
        ) { index ->
            val owner = rememberLifecycleOwner(
                maxLifecycle = if (index == pager.settledPage) Lifecycle.State.RESUMED else Lifecycle.State.CREATED,
            )
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                when (tabs[index]) {
                    BottomBarDestination.Schedule -> ScheduleNavigation(
                        userId,
                        onNotes,
                        onPlaceholder,
                        onAppearance = { appearance = it },
                        onBarVisibility = { scheduleBarVisible = it })
                    BottomBarDestination.Chats -> ChatsNavigation(onPlaceholder) {
                        chatBarVisible = it
                    }
                    BottomBarDestination.Profile -> ProfileNavigation(
                        onNotes = { onNotes(NotesRoute()) },
                        onSignOut = onSignOut,
                        onMock = onPlaceholder,
                        onSettings = onSettings,
                        onBarVisibility = { profileBarVisible = it },
                    )
                }
            }
        }
        if (showBar) {
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .navigationBarsPadding().padding(bottom = AshinaTheme.spacing.s500),
                contentAlignment = Alignment.Center,
            ) {
                BottomBar(BottomBarState(tabs[pager.currentPage], appearance), onIntent = { intent ->
                    if (intent is BottomBarIntent.Navigate) {
                        scope.launch { pager.animateScrollToPage(tabs.indexOf(intent.destination)) }
                    }
                })
            }
        }
    }
}
