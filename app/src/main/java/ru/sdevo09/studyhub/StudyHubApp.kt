package ru.sdevo09.studyhub

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import ru.sdevo09.studyhub.navigation.featurenav.AuthGraph
import ru.sdevo09.studyhub.navigation.main.SignedInNavigation
import ru.sdevo09.studyhub.navigation.featurenav.authGraph

@Composable
fun StudyHubApp(
    darkTheme: Boolean,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (Boolean) -> Unit
) {
    val controller = rememberNavController()

    NavHost(controller, startDestination = AuthGraph) {
        authGraph(
            controller = controller,
            onLanguageChange = onLanguageChange
        ) { userId, onSignOut ->
            SignedInNavigation(
                userId = userId,
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                onSignOut = onSignOut
            )
        }
    }
}