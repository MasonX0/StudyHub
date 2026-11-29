package ru.sdevo09.design_system.component.atom.prioritychip

import ru.sdevo09.domain.model.Priority

internal val mockPriorityChipStates = listOf(PriorityChipState("Важно","\uD83E\uDD29",
    Priority.HARD), PriorityChipState("Напоминаю","\uD83E\uDD1D",
    Priority.MEDIUM),PriorityChipState("Подготовиться к кр","\uD83D\uDE0E",
    Priority.LOW))
