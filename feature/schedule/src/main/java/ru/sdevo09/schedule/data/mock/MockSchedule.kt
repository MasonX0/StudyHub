package ru.sdevo09.schedule.data.mock

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.DayOfWeek
import ru.sdevo09.schedule.domain.model.Schedule
import ru.sdevo09.schedule.domain.model.ScheduleItem

@RequiresApi(Build.VERSION_CODES.O)
val mockSchedule: Schedule = Schedule(
    groupId= "1",
    title = "Бпо09-24-02",
    schedule = listOf(
        ScheduleItem(
            id = "1",
            discipline = "Базы данных",
            dayOfWeek = DayOfWeek.FRIDAY,
            time = "08:45 - 10:20",
            weekNumber = "11",
            type = "1 практика",
            subgroupNumber = 0, // Группа целиком
            lector = "Мулуюкова Ксения Владимировна",
            location = "1-333",
            checkedIn = ru.sdevo09.schedule.domain.model.CheckedIn.NEED_TO_CHECK,
            noteType = ru.sdevo09.schedule.domain.model.NoteType.LECTOR,
        ),
        ScheduleItem(
            id = "2",
            discipline = "Объектно-ориентированное программирование",
            dayOfWeek = DayOfWeek.FRIDAY,
            time = "10:30 - 12:05",
            weekNumber = "11",
            type = "2 лабораторная работа",
            subgroupNumber = 1,
            lector = "Зайдуллина Светлана Галимулловна",
            location = "1-334"
        ),
        ScheduleItem(
            id = "3",
            discipline = "Объектно-ориентированное программирование",
            dayOfWeek = DayOfWeek.FRIDAY,
            time = "10:30 - 12:05",
            weekNumber = "11",
            type = "2 лабораторная работа",
            subgroupNumber = 2,
            lector = "Дружинская Елена Владимировна",
            location = "1-333"
        ),
        ScheduleItem(
            id = "6",
            discipline = "Информационная безопасность",
            dayOfWeek = DayOfWeek.FRIDAY,
            time = "14:35 - 16:10",
            weekNumber = "11",
            type = "4 лекция",
            subgroupNumber = 0,
            lector = "Филиппов Владимир Николаевич",
            location = "1-446"
        ),

        ScheduleItem(
            id = "7",
            discipline = "Анализ больших данных",
            dayOfWeek = DayOfWeek.SATURDAY,
            time = "08:45 - 10:20",
            weekNumber = "11",
            type = "1 конференция",
            subgroupNumber = 0,
            lector = "Вакансия 6",
            location = "On-line-on-line"
        ),
    )
)
