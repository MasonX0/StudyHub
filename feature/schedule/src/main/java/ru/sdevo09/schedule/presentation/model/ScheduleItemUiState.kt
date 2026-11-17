package ru.sdevo09.schedule.presentation.model

import ru.sdevo09.schedule.domain.model.CheckedIn
import ru.sdevo09.schedule.domain.model.NoteType
import java.time.DayOfWeek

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
)
{
}
