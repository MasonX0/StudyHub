package ru.sdevo09.notes.di

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.notes.data.api.NoteApi
import ru.sdevo09.notes.data.api.NoteBlockApi
import ru.sdevo09.notes.data.api.NoteTopicApi
import ru.sdevo09.notes.data.mock.MockNotebook
import ru.sdevo09.notes.data.repository.ApiNotesRepository
import ru.sdevo09.notes.domain.repository.NotesRepository
import ru.sdevo09.notes.presentation.viewmodel.NotesViewModel

val notesModule = module {
    single { MockNotebook() }
    single<NoteApi> { get<MockNotebook>().noteApi }
    single<NoteBlockApi> { get<MockNotebook>().blockApi }
    single<NoteTopicApi> { get<MockNotebook>().topicApi }
    single<NotesRepository> { ApiNotesRepository(get(), get(), get()) }
    viewModel { (lessonId: String, noteId: String, userId: String, lessonTitle: String) ->
        NotesViewModel(get(), lessonId.ifEmpty { null }, noteId.ifEmpty { null }, get(), userId, lessonTitle.ifEmpty { null }) }
}
