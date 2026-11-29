package ru.sdevo09.learning.presentation.component.settingdetail

internal data class SettingDetailRowState(
    val title: String,
    val description: String,
    val value: String? = null,
    val enabled: Boolean = true,
)
