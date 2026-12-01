package ru.sdevo09.schedule.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.schedule.data.api.ScheduleApi
import ru.sdevo09.schedule.data.api.ServerScheduleApi
import ru.sdevo09.schedule.data.api.ScheduleService
import ru.sdevo09.schedule.data.repository.ScheduleRepositoryImpl
import ru.sdevo09.schedule.domain.repository.ScheduleRepository
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleViewModel

val scheduleModule = module {
    single<ScheduleApi> { ServerScheduleApi(get<retrofit2.Retrofit>().create(ScheduleService::class.java)) }
    single<ScheduleRepository> { ScheduleRepositoryImpl(get()) }
    viewModel { (userId: String) -> ScheduleViewModel(get(), userId, get()) }
}
