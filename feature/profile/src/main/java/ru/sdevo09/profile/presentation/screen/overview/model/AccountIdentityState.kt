// Назначение: Модель состояния AccountIdentityState для профиля.
package ru.sdevo09.profile.presentation.screen.overview.model

internal data class AccountIdentityState(val name: String, val subtitle: String, val initials: String, val avatarUrl: String? = null)
