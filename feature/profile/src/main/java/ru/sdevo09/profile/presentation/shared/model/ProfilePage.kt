// Назначение: Компонент интерфейса ProfilePage для профиля.
package ru.sdevo09.profile.presentation.shared.model

import ru.sdevo09.profile.R

enum class ProfilePage(val title: Int) {
    Profile(R.string.profile_title),
    Group(R.string.profile_group),
    Performance(R.string.profile_performance),
    Settings(R.string.profile_settings),
}
