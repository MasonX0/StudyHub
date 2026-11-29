package ru.sdevo09.studyhub.navigation

import ru.sdevo09.design_system.component.organism.navigation.BottomBarDestination

internal fun BottomBarDestination.toRoute(): Any = when (this) {
    BottomBarDestination.Learning -> LearningRoute
    BottomBarDestination.Schedule -> ScheduleRoute
    BottomBarDestination.Chats -> ChatsRoute
}
