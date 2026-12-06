package ru.sdevo09.profile.presentation.component.featurerow

internal data class FeatureRowState(
    val label: String,
    val enabled: Boolean = true,
    val icon: Int? = null,          // ← добавили
)