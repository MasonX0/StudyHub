package ru.sdevo09.studyhub.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute

internal fun NavDestination.slideDirectionTo(target: NavDestination, returning: Boolean): SlideDirection {
    val destinations = listOf(LearningRoute::class, ScheduleRoute::class, ChatsRoute::class)
    val from = destinations.indexOfFirst { hasRoute(it) }
    val to = destinations.indexOfFirst { target.hasRoute(it) }
    val forward = if (from >= 0 && to >= 0 && from != to) to > from else !returning
    return if (forward) SlideDirection.Left else SlideDirection.Right
}
