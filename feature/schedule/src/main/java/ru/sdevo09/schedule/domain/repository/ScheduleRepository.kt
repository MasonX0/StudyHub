package ru.sdevo09.schedule.domain.repository

import ru.sdevo09.schedule.domain.model.Schedule
import ru.sdevo09.schedule.domain.model.ScheduleItem

interface ScheduleRepository {
    fun getSchedule(groupId:String): Schedule
    //Позже по назв группы \ препода и тд
    fun getScheduleItem(scheduleItemId:String): ScheduleItem
}
