// Назначение: Преобразование данных для интерфейса NoteContextMenuUtils для блокнота.
package ru.sdevo09.notes.presentation.screen.noteslist.utils

import android.content.res.Resources
import androidx.compose.foundation.layout.*
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteContextMenuIntent
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteContextMenuState
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteMenuRow

internal fun NoteContextMenuState.toRows(localized: Resources) = buildList {
    if (personal) add(NoteMenuRow(localized.getString(StudyLocale.string.studyhub_common_remove), DesignR.drawable.ic_studyhub_note_action_delete, NoteContextMenuIntent.Delete))
    if (personal && canDetach) add(NoteMenuRow(localized.getString(ru.sdevo09.notes.R.string.remove_from_topic),
        DesignR.drawable.ic_studyhub_chat_deassign_topic, NoteContextMenuIntent.RemoveFromTopic))
    if (canPin) add(NoteMenuRow(if (pinned) localized.getString(StudyLocale.string.studyhub_common_unpin) else localized.getString(StudyLocale.string.studyhub_common_pin),
        DesignR.drawable.ic_studyhub_note_action_pin, NoteContextMenuIntent.Pin))
    if (!personal) return@buildList
    add(NoteMenuRow(localized.getString(StudyLocale.string.studyhub_common_add_to_topic),
        DesignR.drawable.ic_studyhub_chat_assign_topic, NoteContextMenuIntent.Assign))
    add(NoteMenuRow(localized.getString(ru.sdevo09.notes.R.string.notes_select),
        DesignR.drawable.ic_studyhub_selection_empty, NoteContextMenuIntent.Select))
    add(NoteMenuRow(localized.getString(StudyLocale.string.studyhub_common_edit), DesignR.drawable.ic_studyhub_note_action_edit, NoteContextMenuIntent.Edit))
}
