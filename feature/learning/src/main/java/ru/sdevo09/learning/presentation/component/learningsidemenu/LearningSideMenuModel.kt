package ru.sdevo09.learning.presentation.component

internal data class LearningSideMenuState(val profileName: String)

internal enum class LearningSideMenuIntent { Dismiss, Profile, SignOut, Settings, Feedback, Information }

internal data class LearningSideMenuAction(val label: Int, val icon: Int, val intent: LearningSideMenuIntent)
