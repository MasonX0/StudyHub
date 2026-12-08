// Назначение: Модель состояния GroupSearchStatus для расписания.
package ru.sdevo09.schedule.presentation.shared.model

/** Tracks the outcome of the current directory lookup. */
enum class GroupSearchStatus { Idle, Loading, Complete, Failed }
