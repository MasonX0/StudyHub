package ru.sdevo09.profile.presentation.component.profilesidemenu

internal data class ProfileSideMenuState(val profileName: String, val avatarUrl: String? = null)

internal enum class ProfileSideMenuIntent { Dismiss, Profile, SignOut, Settings, Feedback, Information }

internal data class ProfileSideMenuAction(val label: Int, val icon: Int, val intent: ProfileSideMenuIntent)
