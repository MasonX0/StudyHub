package ru.sdevo09.schedule.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.schedule.data.api.ScheduleApi
import ru.sdevo09.schedule.data.api.OnlineScheduleDataSource
import ru.sdevo09.schedule.data.api.OnlineScheduleApi
import ru.sdevo09.schedule.data.repository.OnlineScheduleRepository
import ru.sdevo09.schedule.domain.repository.ScheduleRepository
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleViewModel

val scheduleModule = module {
    single<ScheduleApi> { OnlineScheduleDataSource(get<retrofit2.Retrofit>().create(OnlineScheduleApi::class.java)) }
    single<ScheduleRepository> { OnlineScheduleRepository(get()) }
    viewModel { (userId: String) -> ScheduleViewModel(get(), userId, get()) }
}
