package ru.sdevo09.design_system.component.atom.dialogaction



data class DialogActionState(val label: String, val tone: DialogActionTone, val enabled: Boolean = true)

enum class DialogActionTone { Neutral, Destructive }
