package ru.sdevo09.schedule.domain.model

import android.os.Build
import androidx.annotation.RequiresApi
import ru.sdevo09.domain.model.Note
import java.time.DayOfWeek

data class ScheduleItem (
    val id:String,
    val discipline:String,
    val dayOfWeek: DayOfWeek,
    val time:String,
    val weekNumber: String,
    val type:String, //CКорее енум
    val subgroupNumber:Int, //тоже позже в енум
    val lector:String,
    val location:String,
    val checkedIn: CheckedIn? = null,
    val noteType: NoteType? = null
)
@RequiresApi(Build.VERSION_CODES.O)
val mockScheduleItem: ScheduleItem = ScheduleItem(
    id = "1",
    discipline = "Базы данных",
    dayOfWeek = DayOfWeek.FRIDAY,
    time = "08:45 - 10:20",
    weekNumber = "11",
    type = "1 практика",
    subgroupNumber = 0, // Группа целиком
    lector = "Мулуюкова Ксения Владимировна",
    location = "1-333"
)