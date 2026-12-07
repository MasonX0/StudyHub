package ru.sdevo09.schedule.data.api

import java.time.*
import java.time.temporal.IsoFields
import kotlinx.serialization.Serializable
import retrofit2.http.*
import ru.sdevo09.schedule.data.dto.*

@Serializable
internal data class Entry(val id: Int, val subject: String, val start: String, val end: String,
    val date: String, val name: String? = null, val surname: String? = null, val middleName: String? = null,
    val lessonType: String, val room: String? = null, val subgroup: Int? = null)

/** Calendar interval returned in chronological order, including empty days. */
@Serializable internal data class ScheduleCalendar(val groupId: Int, val groupName: String, val weeks: List<ScheduleWeek>)
@Serializable internal data class ScheduleWeek(val number: Int, val days: List<ScheduleDay>)
@Serializable internal data class ScheduleDay(val date: String, val lessons: List<Entry>)

/** HTTP-контракт для доступа к данным через Retrofit. */
internal interface OnlineScheduleApi {
    /** Finds groups matching the entered name or ID. */
    @GET("directory/groups")
    suspend fun searchGroups(@Query("query") query: String): List<String>

    @GET("schedule/weeks")
    suspend fun weeks(@Query("query") group: String?, @Query("from") from: String, @Query("to") to: String): ScheduleCalendar
}
