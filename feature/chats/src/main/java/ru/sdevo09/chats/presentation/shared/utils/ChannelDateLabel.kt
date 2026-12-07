// Назначение: Компонент интерфейса ChannelDateLabel для чатов.
package ru.sdevo09.chats.presentation.shared.utils

import android.content.res.Resources
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import ru.sdevo09.chats.R

internal fun LocalDate.toChannelDateLabel(resources: Resources): String =
    if (this == LocalDate.now()) resources.getString(R.string.chats_today)
    else format(DateTimeFormatter.ofPattern("d MMMM", resources.configuration.locales[0] ?: Locale.getDefault()))
