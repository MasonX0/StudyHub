// Назначение: Данные профиля и состояния запросов профиля и группы.
package ru.sdevo09.profile.presentation.shared.model

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import ru.sdevo09.profile.domain.model.ProfileOverview

/** Хранит данные профиля и независимые статусы запросов. */
sealed interface ProfileState {
    data object Loading : ProfileState
    data object Error : ProfileState
    data class Content(val overview: ProfileOverview, val groupLoad: ProfilePageLoad = ProfilePageLoad.Ready,
        val pageLoad: ProfilePageLoad = ProfilePageLoad.Ready) : ProfileState
}
