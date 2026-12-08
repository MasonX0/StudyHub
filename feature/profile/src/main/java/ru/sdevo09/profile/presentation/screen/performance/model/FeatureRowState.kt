// Назначение: Модель состояния FeatureRowState для профиля.
package ru.sdevo09.profile.presentation.screen.performance.model

internal data class FeatureRowState(
    val label: String,
    val enabled: Boolean = true,
    val icon: Int? = null,          // ← добавили
)
