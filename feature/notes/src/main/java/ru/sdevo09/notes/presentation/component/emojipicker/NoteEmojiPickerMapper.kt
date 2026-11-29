package ru.sdevo09.notes.presentation.component.emojipicker
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.state.InteractionState

internal fun NoteEmojiPickerState.toChoices(localized: Resources): List<Pair<PillState, String?>> =
    (listOf<String?>(null, "🦊", "🤝", "📚", "📍", "💡", "⭐", "🔥", "📝")).map { emoji ->
        PillState(emoji ?: localized.getString(StudyLocale.string.studyhub_common_without_emoji), interaction =
            if (emoji == selected) InteractionState.Selected else InteractionState.Default) to emoji
    }
