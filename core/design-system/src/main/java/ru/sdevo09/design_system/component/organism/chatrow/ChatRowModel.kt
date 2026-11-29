package ru.sdevo09.design_system.component.organism.chatrow

import androidx.annotation.DrawableRes
import ru.sdevo09.design_system.R
import ru.sdevo09.domain.model.Priority

data class ChatRowState(
    val name :String,
    val lastMessage :String,
    val lastMessageTime :String,
    val lastMess:String,
    val important: Priority?=null,
    @DrawableRes val avatar: Int = R.drawable.mock1
)
