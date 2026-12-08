// Модели ChatTopicEditorState.
package ru.sdevo09.chats.presentation.screen.chatlist.model

internal data class ChatTopicEditorState(
    val title: String,
    val draft: String,
    val canSave: Boolean,
    val canDelete: Boolean,
)

internal sealed interface ChatTopicEditorIntent {
    data class Change(val value: String) : ChatTopicEditorIntent
    data object Save : ChatTopicEditorIntent
    data object Delete : ChatTopicEditorIntent
    data object Close : ChatTopicEditorIntent
}
