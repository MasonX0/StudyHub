// Назначение: Действия профиля и загрузки состава группы.
package ru.sdevo09.profile.presentation.shared.model

/** Действия пользователя: профиль, состав группы и успеваемость. */
sealed interface ProfileIntent {

    /** Handles screen navigation and session actions. */
    data class ChangeAvatar(val uri: String) : ProfileIntent

    sealed interface Navigation : ProfileIntent {
        data object LoadGroup : Navigation
        data object RefreshGroup : Navigation
        data object Refresh : Navigation
        data object Retry : Navigation
        data object Back : Navigation
        data object OpenNotes : Navigation
        data object SignOut : Navigation
        data class OpenPlaceholder(val title: String) : Navigation
        data class OpenPage(val page: ProfilePage) : Navigation
    }

    /** Handles drawer actions. */
    sealed interface Menu : ProfileIntent {
        data object ShowMenu : Menu
        data object ShowFeedback : Menu
        data object ShowInformation : Menu
        data object DismissMenu : Menu
    }
}
