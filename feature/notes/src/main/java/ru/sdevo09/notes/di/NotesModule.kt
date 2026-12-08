// Назначение: Связывает репозиторий блокнота с четырьмя моделями отдельных маршрутов.
package ru.sdevo09.notes.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.notes.data.api.*
import ru.sdevo09.notes.data.datasource.*
import ru.sdevo09.notes.data.repository.OnlineNotesRepository
import ru.sdevo09.notes.domain.repository.NotesRepository
import ru.sdevo09.notes.presentation.screen.noteslist.NotesListViewModel
import ru.sdevo09.notes.presentation.screen.noteviewer.NoteViewerViewModel
import ru.sdevo09.notes.presentation.screen.noteeditor.NoteEditorViewModel
import ru.sdevo09.notes.presentation.screen.topiceditor.TopicEditorViewModel

val notesModule = module {
    single { get<retrofit2.Retrofit>().create(OnlineNotebookApi::class.java) }
    single { OnlineNoteDataSource(get()) }
    single { OnlineNoteBlockDataSource(get()) }
    single { OnlineNoteTopicDataSource(get()) }
    single { OnlineNotePinDataSource(get()) }
    single<NotesRepository> { OnlineNotesRepository(get(), get(), get(), get()) }
    viewModel { NotesListViewModel(get()) }
    viewModel { NoteViewerViewModel(get(), get()) }
    viewModel { params ->
        NoteEditorViewModel(get(), get(), userId = params.get(), get())
    }
    viewModel { TopicEditorViewModel(get(), get()) }
}