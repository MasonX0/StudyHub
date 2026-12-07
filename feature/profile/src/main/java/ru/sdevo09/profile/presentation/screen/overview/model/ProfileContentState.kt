// Назначение: Модель состояния ProfileContentState для профиля.
package ru.sdevo09.profile.presentation.screen.overview.model

internal data class ProfileContentState(
    val identity: AccountIdentityState,
    val institute: String?,
    val program: String?,
    val studyForm: String?,
    val email: String?,
    val group: String,
    val course: Int,
)
