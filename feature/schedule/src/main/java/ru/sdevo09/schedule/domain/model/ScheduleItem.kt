package ru.sdevo09.schedule.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class ScheduleItem (
    val id:String,
    val discipline:String,
    val dayOfWeek: DayOfWeek,
    val time:String,
    val weekNumber: String,
    val type:String, //CКорее енум
    val subgroupNumber:Int,
    val lector:String,
    val location:String,
    val checkedIn: CheckedIn? = null,
    val noteType: NoteType? = null,
    val date: LocalDate? = null,
    val startsAt: LocalTime? = null,
    val endsAt: LocalTime? = null,
)
