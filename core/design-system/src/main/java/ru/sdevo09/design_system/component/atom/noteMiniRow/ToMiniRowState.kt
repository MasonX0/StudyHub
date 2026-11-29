package ru.sdevo09.design_system.component.atom.noteMiniRow

import ru.sdevo09.domain.model.Note

fun Note.toMiniRowState(): NoteMiniRowState {
    return NoteMiniRowState(
        title = this.description,
        tagSide = this.emoji + " " + this.title,
        type = this.noteType
    )
}
