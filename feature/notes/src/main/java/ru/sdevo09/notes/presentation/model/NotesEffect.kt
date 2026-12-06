package ru.sdevo09.notes.presentation.model

/** One-time notebook navigation events. */
sealed interface NotesEffect {
    data class Feedback(val error: String? = null) : NotesEffect
    data object NavigateBack : NotesEffect
}
