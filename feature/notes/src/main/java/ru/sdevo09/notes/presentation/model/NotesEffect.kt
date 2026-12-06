package ru.sdevo09.notes.presentation.model

/** One-time notebook navigation events. */
sealed interface NotesEffect {
    data object NavigateBack : NotesEffect
}
