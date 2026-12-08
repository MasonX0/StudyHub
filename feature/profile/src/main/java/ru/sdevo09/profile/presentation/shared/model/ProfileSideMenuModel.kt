// Назначение: Модель состояния ProfileSideMenuModel для профиля.
package ru.sdevo09.profile.presentation.shared.model

internal data class ProfileSideMenuState(val profileName: String, val avatarUrl: String? = null)

internal enum class ProfileSideMenuIntent { Dismiss, Profile, SignOut, Settings, Feedback, Information }
