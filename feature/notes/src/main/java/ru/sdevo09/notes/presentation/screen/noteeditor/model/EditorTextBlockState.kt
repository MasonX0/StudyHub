// Назначение: Модель состояния EditorTextBlockState для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.model

internal data class EditorTextBlockState(val title: String, val text: String, val emoji: String? = null)
