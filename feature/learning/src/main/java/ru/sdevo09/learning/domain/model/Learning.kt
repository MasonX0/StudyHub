package ru.sdevo09.learning.domain.model

data class Learning(val profile: Profile, val courses: List<Course>? = null, val classmates: List<GroupMember>? = null)

data class GroupMember(val name: String, val birthDate: String, val role: String? = null)
