package ru.sdevo09.learning.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.learning.data.api.LearningApi
import ru.sdevo09.learning.data.mock.MockLearningApi
import ru.sdevo09.learning.data.repository.ApiLearningRepository
import ru.sdevo09.learning.domain.repository.LearningRepository
import ru.sdevo09.learning.presentation.viewmodel.LearningViewModel

val learningModule = module {
    single<LearningApi> { MockLearningApi() }
    single<LearningRepository> { ApiLearningRepository(get()) }
    viewModel { LearningViewModel(get()) }
}
