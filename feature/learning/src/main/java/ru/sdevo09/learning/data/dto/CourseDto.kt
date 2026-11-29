package ru.sdevo09.learning.data.dto

import kotlinx.serialization.Serializable

@Serializable data class CourseDto(val id: String, val title: String, val teacher: String, val resources: List<String>)
