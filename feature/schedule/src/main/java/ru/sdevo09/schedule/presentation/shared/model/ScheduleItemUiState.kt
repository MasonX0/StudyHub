// Назначение: Модель состояния ScheduleItemUiState для расписания.
package ru.sdevo09.schedule.presentation.shared.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import ru.sdevo09.schedule.domain.model.CheckedIn
import ru.sdevo09.schedule.domain.model.NoteType

data class ScheduleItemUiState(
    val id:String,
    val discipline:String,
    val dayOfWeek: DayOfWeek,
    val time:String,
    val weekNumber: String,
    val type:String, //CКорее енум
    val subgroupNumber:Int, //тоже позже в енум
    val lector:String,
    val location:String,
    val checkedIn: CheckedIn? = null, //тоже в енум
    val noteType: NoteType? = null,
    val isFocused: Boolean = false,
    val date: LocalDate? = null,
    val startsAt: LocalTime? = null,
    val endsAt: LocalTime? = null,
)
{
}
