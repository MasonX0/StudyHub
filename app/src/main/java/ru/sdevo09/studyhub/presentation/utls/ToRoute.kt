package ru.sdevo09.studyhub.presentation.utls

import ru.sdevo09.design_system.component.organism.navigation.BottomBarDestination
import ru.sdevo09.studyhub.navigation.rout.ChatsRoute
import ru.sdevo09.studyhub.navigation.rout.LearningRoute
import ru.sdevo09.studyhub.navigation.rout.ScheduleRoute

internal fun BottomBarDestination.toRoute(): Any = when (this) {
    BottomBarDestination.Learning -> LearningRoute
    BottomBarDestination.Schedule -> ScheduleRoute
    BottomBarDestination.Chats -> ChatsRoute
}
