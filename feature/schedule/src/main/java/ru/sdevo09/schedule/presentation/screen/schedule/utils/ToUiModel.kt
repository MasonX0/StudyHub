// Назначение: Модель состояния ToUiModel для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.utils

import ru.sdevo09.schedule.domain.model.ScheduleItem
import ru.sdevo09.schedule.presentation.shared.model.ScheduleItemUiState

internal fun ScheduleItem.toUiModel(): ScheduleItemUiState {
        return ScheduleItemUiState(
            id = this.id,
            discipline = this.discipline,
            dayOfWeek = this.dayOfWeek,
            time = this.time,
            weekNumber = this.weekNumber,
            type = this.type, // Пока String, потом поменяешь на Enum
            subgroupNumber = this.subgroupNumber,
            lector = this.lector,
            location = this.location,
            checkedIn = this.checkedIn,
            noteType = this.noteType,
            date = date,
            startsAt = startsAt,
            endsAt = endsAt,
        )
    }
