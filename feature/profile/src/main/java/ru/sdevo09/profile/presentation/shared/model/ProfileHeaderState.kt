// Назначение: Компонент интерфейса ProfileHeader для профиля.
package ru.sdevo09.profile.presentation.shared.model

import ru.sdevo09.profile.presentation.shared.components.profileheader.ProfileHeader

internal data class ProfileHeaderState(
    val title: String,
    val action: ProfileIntent,
    val isMenu: Boolean,
)
