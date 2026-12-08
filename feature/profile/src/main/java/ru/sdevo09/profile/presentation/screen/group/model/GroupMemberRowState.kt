// Назначение: Модель состояния GroupMemberRowState для профиля.
package ru.sdevo09.profile.presentation.screen.group.model

internal data class GroupMemberRowState(val name: String, val details: String? = null, val role: String? = null, val avatarUrl: String? = null)
