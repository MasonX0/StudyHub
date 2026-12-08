// Назначение: Однократные команды навигации и сообщения профиля.
package ru.sdevo09.profile.presentation.shared.model

sealed interface ProfileEffect {
    data class ShowMenu(val profileName: String) : ProfileEffect
    data class Notice(val title: Int, val message: Int) : ProfileEffect
    data object DismissMenu : ProfileEffect
    data class Navigate(val page: ProfilePage) : ProfileEffect
    data object NavigateBack : ProfileEffect
    data object OpenNotes : ProfileEffect
    data object SignOut : ProfileEffect
    data class OpenPlaceholder(val title: String) : ProfileEffect
}
