package ru.sdevo09.notes.data

import retrofit2.http.*
import ru.sdevo09.notes.data.dto.TopicDto
import ru.sdevo09.notes.domain.model.Topic

internal fun TopicDto.toDomain() = Topic(id, name)
