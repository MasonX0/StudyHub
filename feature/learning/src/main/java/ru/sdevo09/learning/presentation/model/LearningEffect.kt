package ru.sdevo09.learning.presentation.model

sealed interface LearningEffect {
    data class ShowMenu(val profileName: String) : LearningEffect
    data class Notice(val title: Int, val message: Int) : LearningEffect
    data object DismissMenu : LearningEffect
    data object OpenNotes : LearningEffect
    data object SignOut : LearningEffect
    data class OpenPlaceholder(val title: String) : LearningEffect
}
