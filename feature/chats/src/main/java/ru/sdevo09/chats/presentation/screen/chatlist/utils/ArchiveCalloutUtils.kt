// Назначение: Преобразование данных для интерфейса ArchiveCalloutUtils для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.utils

import android.content.res.Resources
import ru.sdevo09.chats.presentation.screen.chatlist.model.ArchiveCalloutState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatsListState
import ru.sdevo09.design_system.R as StudyLocale

internal fun ChatsListState.toArchiveCalloutState(localized: Resources): ArchiveCalloutState? =
    ArchiveCalloutState(
        title = localized.getString(StudyLocale.string.studyhub_common_archive_history),
        description = localized.getString(StudyLocale.string.studyhub_common_archive_description),
    ).takeIf { archived && selectedChannelIds.isEmpty() }

// Если callout нужен только на экране списка:
internal fun ChatListState.Content.toArchiveCalloutState(localized: Resources): ArchiveCalloutState? =
    list.toArchiveCalloutState(localized)
