package ru.sdevo09.learning.presentation.component.uploadempty

internal data class UploadEmptyStateCardState(
    val title: String,
    val formats: String,
    val actionLabel: String,
    val enabled: Boolean = true,
)
