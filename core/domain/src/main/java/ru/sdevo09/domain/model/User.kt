package ru.sdevo09.domain.model

class User(
    val id:String,
    val person: Person,
    val avatar: Int,
    val role: Role,
    val notes: List<Note>,
    )
{

}


