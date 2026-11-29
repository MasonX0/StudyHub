package ru.sdevo09.design_system.component.molecule.textinput

data class TextInputState(
    val label: String,
    val value: String,
    val singleLine: Boolean = false,
    val enabled: Boolean = true,
    val placeholder: String? = null,
)
