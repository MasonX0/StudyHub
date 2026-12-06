package ru.sdevo09.profile.domain.model

data class ProfileOverview(val profile: Profile, val courses: List<Course>? = null, val classmates: List<GroupMember>? = null)

data class GroupMember(val name: String, val birthDate: String, val role: String? = null, val avatarUrl: String? = null)
