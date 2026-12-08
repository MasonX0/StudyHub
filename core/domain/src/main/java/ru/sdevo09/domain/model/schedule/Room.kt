package ru.sdevo09.domain.model.schedule

data class Room(
    val id: String,
    val number: String,
    val building: String,
    val capacity: Int,
    val hasProjector: Boolean
)
