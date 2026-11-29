package ru.sdevo09.notes.domain.model

data class Block(val id: String, val text: String, val title: String = "", val emoji: String? = null)
