// Назначение: Модель состояния ProfileSideMenuModel для профиля.
package ru.sdevo09.profile.presentation.screen.overview.model

import ru.sdevo09.profile.presentation.shared.model.ProfileSideMenuIntent

internal data class ProfileSideMenuAction(val label: Int, val icon: Int, val intent: ProfileSideMenuIntent)
