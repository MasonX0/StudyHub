package ru.sdevo09.studyhub.navigation.main

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarAppearance
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarDestination
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarState
import ru.sdevo09.studyhub.navigation.routes.ChatsRoute
import ru.sdevo09.studyhub.navigation.routes.ProfileRoute
import ru.sdevo09.studyhub.navigation.routes.ScheduleRoute

/**
 * Определяет состояние нижней панели навигации на основе текущего экрана.
 * Возвращает null, если на текущем экране панель не должна отображаться
 */
internal fun NavDestination?.toBottomBarState(scheduleAppearance: BottomBarAppearance): BottomBarState? = when {
    // Если экран не определен (null) или это вкладка "Расписание" — показываем панель с активной вкладкой Schedule.
    this == null || hasRoute<ScheduleRoute>() -> BottomBarState(BottomBarDestination.Schedule, scheduleAppearance)

    // Если это вкладка "Чаты" — подсвечиваем Chats.
    hasRoute<ChatsRoute>() -> BottomBarState(BottomBarDestination.Chats, scheduleAppearance)

    // Если это вкладка "Профиль" — подсвечиваем Profile.
    hasRoute<ProfileRoute>() -> BottomBarState(BottomBarDestination.Profile, scheduleAppearance)

    // Для всех остальных экранов (заметки, настройки и т.д.) возвращаем null — панель будет скрыта.
    else -> null
}