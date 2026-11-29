package ru.sdevo09.design_system.component.molecule.navigation



data class BackTitleBarState(val title: String, val backEnabled: Boolean = true)

enum class BackTitleBarIntent { Back }
