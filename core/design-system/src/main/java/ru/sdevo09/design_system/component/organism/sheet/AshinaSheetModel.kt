package ru.sdevo09.design_system.component.organism.sheet



data class AshinaSheetState(val visible: Boolean, val dismissible: Boolean = true)

enum class AshinaSheetIntent { Dismiss }
