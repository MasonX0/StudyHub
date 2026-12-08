// Назначение: Компонент интерфейса ChannelDate для чатов.
package ru.sdevo09.chats.presentation.shared.utils

import java.time.Instant
import java.time.ZoneId

internal fun Long.toChannelDate() = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()
