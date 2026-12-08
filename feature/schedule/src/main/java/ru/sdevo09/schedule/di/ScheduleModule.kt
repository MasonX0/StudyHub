// Назначение: Регистрация независимых моделей расписания и поиска.
package ru.sdevo09.schedule.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.schedule.data.datasource.OnlineScheduleDataSource
import ru.sdevo09.schedule.data.api.OnlineScheduleApi
import ru.sdevo09.schedule.data.repository.OnlineScheduleRepository
import ru.sdevo09.schedule.domain.repository.ScheduleRepository
import ru.sdevo09.schedule.presentation.screen.schedule.viewmodel.ScheduleViewModel

val scheduleModule = module {
    single { OnlineScheduleDataSource(get<retrofit2.Retrofit>().create(OnlineScheduleApi::class.java)) }
    single<ScheduleRepository> { OnlineScheduleRepository(get()) }
    viewModel { ru.sdevo09.schedule.presentation.screen.schedulesearch.ScheduleSearchViewModel(get(), get()) }
    viewModel { (userId: String) -> ScheduleViewModel(get(), userId, get(), get()) }
}
