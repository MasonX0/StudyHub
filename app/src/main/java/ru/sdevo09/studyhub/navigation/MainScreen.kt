package ru.sdevo09.studyhub.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

@Serializable
data object MainScreen
@Composable

fun MainScreen1(){}



@Composable

fun MainScreen(){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = MainScreen) {




    }


}