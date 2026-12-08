// Назначение: Модель состояния NotesContentModel для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.model

internal data class NotesDisplayState(
    val title: String,
    val inputLabel: String,
    val inputValue: String,
    val onEdit: (String) -> NotesIntent,
    val description: String? = null,
    val isTopicEditor: Boolean = false,
    val deleteBeforeSave: Boolean = false,
    val lessonTitle: String? = null,
    val blockTitle: String? = null,
    val blockEmoji: String? = null,
    val topicLabel: String? = null,
    val rows: List<NotesDisplayRow> = emptyList(),
    val secondary: NotesDisplayRow? = null,
    val controls: NotesDisplayControls? = null,
)

internal data class NotesDisplayRow(val label: String, val action: NotesIntent, val key: String = label, val preview: String = "", val emoji: String? = null)

internal data class NotesDisplayControls(
    val canSave: Boolean, val save: NotesIntent, val delete: NotesIntent.Delete?,
)
