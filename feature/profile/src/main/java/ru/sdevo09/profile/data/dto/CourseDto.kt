package ru.sdevo09.profile.data.dto

import kotlinx.serialization.Serializable

@Serializable data class CourseDto(val id: String, val title: String, val teacher: String, val resources: List<String>)
