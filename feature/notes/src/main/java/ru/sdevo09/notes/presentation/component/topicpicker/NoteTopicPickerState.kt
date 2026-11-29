package ru.sdevo09.notes.presentation.component.topicpicker

internal data class NoteTopicPickerState(
    val options: List<Pair<String, String?>>,
    val selectedId: String?,
)

internal sealed interface NoteTopicPickerIntent {
    data object Close : NoteTopicPickerIntent
    data class Select(val id: String?) : NoteTopicPickerIntent
}
