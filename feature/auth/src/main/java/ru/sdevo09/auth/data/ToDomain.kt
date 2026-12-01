package ru.sdevo09.auth.data

import ru.sdevo09.auth.data.dto.SessionDto
import ru.sdevo09.auth.domain.model.Session

internal fun SessionDto.toDomain(cookie: String) = Session(userId.toString(), cookie,
    java.time.LocalDateTime.parse(expiresAt).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli())
