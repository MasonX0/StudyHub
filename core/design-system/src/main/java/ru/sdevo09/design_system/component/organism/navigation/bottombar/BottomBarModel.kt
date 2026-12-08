package ru.sdevo09.design_system.component.organism.navigation.bottombar

import ru.sdevo09.design_system.component.organism.navigation.bottombaritem.BottomBarItemDisplayState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ru.sdevo09.design_system.R

data class BottomBarState(
    val selected: BottomBarDestination,
    val appearance: BottomBarAppearance = BottomBarAppearance.Standard,
)

enum class BottomBarAppearance { Standard, Idle, Practice, Lecture, Lab, Conference, ScheduleLoading, ActionsLocked }

enum class BottomBarDestination(@param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    Profile(R.string.studyhub_tab_profile, R.drawable.ic_studyhub_person),
    Schedule(R.string.studyhub_tab_schedule, R.drawable.ic_studyhub_nav_schedule_exact),
    Chats(R.string.studyhub_tab_chats, R.drawable.ic_studyhub_nav_chats);

    companion object {
        /** Порядок вкладок на панели и при горизонтальной навигации. */
        val ordered = listOf(Profile, Schedule, Chats)
    }
}

sealed interface BottomBarIntent {
    data class Navigate(val destination: BottomBarDestination) : BottomBarIntent
}

internal data class BottomBarDisplayState(
    val width: Dp,
    val height: Dp,
    val background: Color,
    val outline: Color?,
    val glow: Color?,
    val items: List<BottomBarItemDisplayState>,
)
