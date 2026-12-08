package ru.sdevo09.studyhub

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import ru.sdevo09.auth.di.authModule
import ru.sdevo09.chats.di.chatsModule
import ru.sdevo09.notes.di.notesModule
import ru.sdevo09.profile.di.profileModule
import ru.sdevo09.schedule.di.lessonNotesModule
import ru.sdevo09.schedule.di.scheduleModule

/** Создаёт контейнер зависимостей один раз для процесса приложения. */
class StudyHubApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@StudyHubApplication)
            modules(authModule, scheduleModule, notesModule, chatsModule, profileModule, lessonNotesModule)
        }
    }
}
