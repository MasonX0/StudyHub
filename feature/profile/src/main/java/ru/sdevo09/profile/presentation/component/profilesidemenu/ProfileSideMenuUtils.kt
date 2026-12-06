package ru.sdevo09.profile.presentation.component.profilesidemenu

import ru.sdevo09.profile.R

import ru.sdevo09.design_system.R as DesignR

internal fun ProfileSideMenuState.toDisplay(): Pair<String, List<ProfileSideMenuAction>> {
    val parts = profileName.trim().split(Regex("\\s+"))
    val name = parts.take(2).let { names ->
        names.getOrNull(1)?.firstOrNull()?.let { "${names.first()} $it." } ?: names.firstOrNull().orEmpty()
    }
    return name to listOf(
        ProfileSideMenuAction(R.string.profile_settings, DesignR.drawable.ic_studyhub_profile_drawer_settings, ProfileSideMenuIntent.Settings),
        ProfileSideMenuAction(R.string.profile_feedback, DesignR.drawable.ic_studyhub_profile_drawer_feedback, ProfileSideMenuIntent.Feedback),
        ProfileSideMenuAction(R.string.profile_about, DesignR.drawable.ic_studyhub_profile_drawer_info, ProfileSideMenuIntent.Information),
    )
}
