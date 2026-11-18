package ru.sdevo09.design_system.component.organism.chatrow

import androidx.annotation.DrawableRes
import ru.sdevo09.design_system.R

data class ChatRowState(
    val text :String,
    val description :String,
    val lastMessageTime :String,
    val lastMess:String,
    @DrawableRes val avatar: Int = R.drawable.mock1
)
