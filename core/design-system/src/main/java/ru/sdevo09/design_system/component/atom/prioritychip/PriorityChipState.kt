package ru.sdevo09.design_system.component.atom.prioritychip

import ru.sdevo09.domain.model.Priority

data class PriorityChipState(
    val text :String,
    val emoji : String,
    val priority: Priority
)
