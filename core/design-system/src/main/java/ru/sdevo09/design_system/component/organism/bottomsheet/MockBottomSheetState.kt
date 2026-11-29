package ru.sdevo09.design_system.component.organism.bottomsheet

import ru.sdevo09.domain.model.Note
import ru.sdevo09.domain.model.Priority

internal val mockBottomSheetState = listOf(
    BottomSheetState(
        name = "Дифференциальные уравнения",
        description = "Пн, 16 ноября • 10:40–12:10 • 12 неделя",
        location = "312 • корпус 1",
        format = "Практика • подгруппа 1",
        group = "подгруппа 1",
        teacher = "Иванова М. А.",
        lastMess = "",
        notes = listOf(
            Note(
                "note_1",
                "user_1",
                "Важно",
                "\uD83D\uDD8B\uFE0F",
                "Подготовка к практике — сохранено",
                currentDate,
                currentDate,
                Priority.HARD,
                null
            ),
            Note("note_2", "user_1", "Не забыть", "\uD83D\uDD8B\uFE0F", "Взять тетрадь с практикой", currentDate, currentDate, Priority.MEDIUM, null),
            Note("note_3", "user_1", "Для себя", "\uD83D\uDD8B\uFE0F", "Спросить про метод Эйлера", currentDate, currentDate, Priority.LOW, null)
        )
    )
)
