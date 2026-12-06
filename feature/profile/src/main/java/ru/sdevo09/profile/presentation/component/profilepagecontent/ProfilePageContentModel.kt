package ru.sdevo09.profile.presentation.component.profilepagecontent

import ru.sdevo09.profile.presentation.component.profilecontent.ProfileContentState
import ru.sdevo09.profile.presentation.component.profilesummarycard.ProfileSummaryCardState
import ru.sdevo09.profile.presentation.component.profile.component.gradesummary.GradeSummaryState
import ru.sdevo09.profile.presentation.component.profile.component.groupmember.GroupMemberRowState
import ru.sdevo09.profile.presentation.model.ProfileIntent
import ru.sdevo09.profile.presentation.model.ProfilePageLoad

internal data class ProfileDisplayState(
    val title: String,
    val settings: Boolean = false,
    val topAction: ProfileDisplayAction,
    val handleBack: Boolean,
    val load: ProfilePageLoad,
    val hero: ProfileSummaryCardState? = null,
    val quickActions: List<ProfileDisplayAction> = emptyList(),
    val section: String? = null,
    val profile: ProfileContentState? = null,
    val grade: GradeSummaryState? = null,
    val members: List<GroupMemberRowState> = emptyList(),
    val actions: List<ProfileDisplayAction> = emptyList(),
)

internal data class ProfileDisplayAction(
    val label: String,
    val intent: ProfileIntent,
    val enabled: Boolean = true,
    val icon: Int? = null,
)
