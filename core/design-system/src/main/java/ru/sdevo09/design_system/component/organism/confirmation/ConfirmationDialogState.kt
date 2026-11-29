package ru.sdevo09.design_system.component.organism.confirmation

data class ConfirmationDialogState(val title: String, val message: String?, val confirmLabel: String)

enum class ConfirmationDialogIntent { Cancel, Confirm }
