package ru.sdevo09.schedule.data.datasource

import ru.sdevo09.schedule.data.api.OnlineScheduleApi

internal class OnlineScheduleDataSource(private val api: OnlineScheduleApi) {
    suspend fun searchGroups(query: String) = api.searchGroups(query)
    suspend fun weeks(group: String?, from: String, to: String) = api.weeks(group, from, to)
}
