package ru.sdevo09.profile.presentation.model

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import ru.sdevo09.profile.domain.model.ProfileOverview

/** Tracks the profile page stack and its loading state. */
sealed interface ProfileState {
    data object Loading : ProfileState
    data object Error : ProfileState
    data class Content(val overview: ProfileOverview, val pages: List<ProfilePage> = listOf(ProfilePage.Profile),
        val courseId: String? = null, val pageLoad: ProfilePageLoad = ProfilePageLoad.Ready) : ProfileState
}
