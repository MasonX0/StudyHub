package ru.sdevo09.design_system.component.atom.avatar

import androidx.annotation.DrawableRes
import ru.sdevo09.design_system.R

data class AvatarState(
    @param:DrawableRes val avatar: Int = R.drawable.mock1,
    val initials: String? = null,
)
