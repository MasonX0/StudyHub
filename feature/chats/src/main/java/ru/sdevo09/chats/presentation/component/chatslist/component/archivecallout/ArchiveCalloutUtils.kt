package ru.sdevo09.chats.presentation.component.chatslist.component.archivecallout

import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.chats.presentation.model.ChatsListState
import ru.sdevo09.chats.presentation.model.ChatScreenState

internal fun ChatsListState.toArchiveCalloutState(localized: Resources): ArchiveCalloutState? =
    ArchiveCalloutState(
        title = localized.getString(StudyLocale.string.studyhub_common_archive_history),
        description = localized.getString(StudyLocale.string.studyhub_common_archive_description),
    ).takeIf { archived && selectedChannelIds.isEmpty() }

// Если callout нужен только на экране списка:
internal fun ChatScreenState.Content.toArchiveCalloutState(localized: Resources): ArchiveCalloutState? =
    if (openChannelId == null) list.toArchiveCalloutState(localized) else null