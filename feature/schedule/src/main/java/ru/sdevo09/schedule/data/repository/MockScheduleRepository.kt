package ru.sdevo09.schedule.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import ru.sdevo09.schedule.domain.model.Schedule
import ru.sdevo09.schedule.domain.model.ScheduleItem
import ru.sdevo09.schedule.domain.model.mockSchedule
import ru.sdevo09.schedule.domain.model.mockScheduleItem
import ru.sdevo09.schedule.domain.repository.ScheduleRepository

class MockScheduleRepository : ScheduleRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getSchedule(userId: String): Schedule {
        return mockSchedule
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getScheduleItem(scheduleItemId: String): ScheduleItem {
        return mockScheduleItem
    }

}