package ru.sdevo09.learning.presentation.component.featurerow

internal data class FeatureRowState(
    val label: String,
    val enabled: Boolean = true,
    val icon: Int? = null,          // ← добавили
)