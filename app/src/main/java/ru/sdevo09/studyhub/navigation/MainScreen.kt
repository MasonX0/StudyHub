package ru.sdevo09.studyhub.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import ru.sdevo09.design_system.AshinaTheme

@Serializable
data object MainScreen
@Composable

fun MainScreen(){
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val colors = AshinaTheme.colorScheme
    Scaffold() {
            innerPadding->
        NavHost(navController=navController,
            startDestination = MainScreen,
            modifier = Modifier.padding(innerPadding)){
        }
    }
}