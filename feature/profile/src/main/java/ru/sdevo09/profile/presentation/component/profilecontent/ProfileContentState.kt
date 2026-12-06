package ru.sdevo09.profile.presentation.component.profilecontent

import ru.sdevo09.profile.presentation.component.profile.component.accountidentity.AccountIdentityState

internal data class ProfileContentState(
    val identity: AccountIdentityState,
    val institute: String?,
    val program: String?,
    val studyForm: String?,
    val email: String?,
    val group: String,
    val course: Int,
)