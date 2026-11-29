package ru.sdevo09.notes.presentation.component.emojipicker

internal data class NoteEmojiPickerState(val selected: String?)

internal sealed interface NoteEmojiPickerIntent {
    data object Close : NoteEmojiPickerIntent
    data class Select(val emoji: String?) : NoteEmojiPickerIntent
}
