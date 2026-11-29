package ru.sdevo09.design_system.component.organism.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import ru.sdevo09.design_system.R

data class BottomBarState(
    val selected: BottomBarDestination,
    val appearance: BottomBarAppearance = BottomBarAppearance.Standard,
)

enum class BottomBarAppearance { Standard, Idle, Practice, Lecture, Lab, Conference, ScheduleLoading, LearningLoading, ActionsLocked }

enum class BottomBarDestination(@param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    Learning(R.string.studyhub_tab_learning, R.drawable.ic_studyhub_nav_learning),
    Schedule(R.string.studyhub_tab_schedule, R.drawable.ic_studyhub_nav_schedule_exact),
    Chats(R.string.studyhub_tab_chats, R.drawable.ic_studyhub_nav_chats),
}

sealed interface BottomBarIntent {
    data class Navigate(val destination: BottomBarDestination) : BottomBarIntent
}
