// Назначение: Модель состояния UploadEmptyStateCardState для профиля.
package ru.sdevo09.profile.presentation.screen.overview.model

internal data class UploadEmptyStateCardState(
    val title: String,
    val formats: String,
    val actionLabel: String,
    val enabled: Boolean = true,
)
