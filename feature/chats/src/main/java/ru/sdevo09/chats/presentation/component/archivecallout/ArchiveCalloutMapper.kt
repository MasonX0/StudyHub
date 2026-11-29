package ru.sdevo09.chats.presentation.component.archivecallout
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.chats.presentation.model.ChatState

internal fun ChatState.Content.toArchiveCalloutState(localized: Resources): ArchiveCalloutState? =
    ArchiveCalloutState(
        title = localized.getString(StudyLocale.string.studyhub_common_archive_history),
        description = localized.getString(StudyLocale.string.studyhub_common_archive_description),
    ).takeIf { archived && selected.isEmpty() }
