// Назначение: Преобразование данных для интерфейса NoteBlockPickerUtils для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.utils

import android.content.res.Resources
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.notes.presentation.screen.noteeditor.model.NoteBlockChoice
import ru.sdevo09.notes.presentation.screen.shared.model.NoteBlockPickerIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NoteBlockPickerState

internal fun NoteBlockPickerState.toChoices(localized: Resources, colors: ColorSchemeAlias): List<NoteBlockChoice> = listOf(
    NoteBlockChoice(localized.getString(StudyLocale.string.studyhub_common_text_block), null, R.drawable.ic_studyhub_edit,
        NoteBlockPickerIntent.AddText.takeIf { textEnabled },
        if (textEnabled) colors.other.accentTint else colors.other.surfacePressed,
        colors.background.secondary, if (textEnabled) colors.text.primary else colors.text.secondary),
    NoteBlockChoice(localized.getString(StudyLocale.string.studyhub_common_media), localized.getString(StudyLocale.string.studyhub_common_media_detail), R.drawable.ic_studyhub_image, null,
        colors.other.surfacePressed, colors.other.noteLowBackground, colors.text.secondary),
    NoteBlockChoice(localized.getString(StudyLocale.string.studyhub_common_voice), localized.getString(StudyLocale.string.studyhub_common_voice_detail), R.drawable.ic_studyhub_microphone, null,
        colors.other.surfacePressed, colors.other.accentSubtle, colors.text.secondary),
)
