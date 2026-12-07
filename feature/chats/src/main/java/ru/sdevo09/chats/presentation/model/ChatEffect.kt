package ru.sdevo09.chats.presentation.model

sealed interface ChatEffect {
    data class ShowOverlay(val overlay: ChatOverlay) : ChatEffect
    data class TopicSaved(val id: String) : ChatEffect
    data class TopicSaveFailed(val message: String) : ChatEffect
    data object DismissOverlay : ChatEffect
    data class OpenTeacher(val name: String) : ChatEffect
}
