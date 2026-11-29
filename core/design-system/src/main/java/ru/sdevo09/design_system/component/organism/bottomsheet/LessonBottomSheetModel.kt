package ru.sdevo09.design_system.component.organism.bottomsheet

import ru.sdevo09.domain.model.Note


data class BottomSheetState(
    val name: String,
    val description: String,
    val location: String,
    val format: String,
    val group: String,
    val teacher: String,
    val lastMess: String,
    val notes: List<Note> = emptyList()
)


