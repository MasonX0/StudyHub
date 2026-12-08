package ru.sdevo09.studyhub.navigation.utils

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarDestination
import ru.sdevo09.studyhub.navigation.main.toRoute

internal fun NavDestination.slideDirectionTo(target: NavDestination, returning: Boolean): SlideDirection {
    val destinations = BottomBarDestination.ordered
    val from = destinations.indexOfFirst { hasRoute(it.toRoute()::class) }
    val to = destinations.indexOfFirst { target.hasRoute(it.toRoute()::class) }
    val forward = if (from >= 0 && to >= 0 && from != to) to > from else !returning
    return if (forward) SlideDirection.Left else SlideDirection.Right
}
