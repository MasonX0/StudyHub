package ru.sdevo09.notes.presentation.component.topicpicker

import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.state.InteractionState

internal fun NoteTopicPickerState.toChoices(): List<Pair<PillState, NoteTopicPickerIntent.Select>> =
    options.map { (label, id) ->
        val interaction = if (selectedId == id) InteractionState.Selected else InteractionState.Default
        PillState(label, interaction = interaction) to NoteTopicPickerIntent.Select(id)
    }
