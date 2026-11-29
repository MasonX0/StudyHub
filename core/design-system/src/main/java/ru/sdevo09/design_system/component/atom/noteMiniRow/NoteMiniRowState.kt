package ru.sdevo09.design_system.component.atom.noteMiniRow

import ru.sdevo09.domain.model.Priority

data class NoteMiniRowState(
    val title: String,
    val tagSide: String,
    val type: Priority
)
