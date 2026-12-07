package ru.sdevo09.chats.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import ru.sdevo09.chats.data.api.RamazanApi
import ru.sdevo09.chats.data.api.messageEvents
import ru.sdevo09.chats.data.datasource.*
import ru.sdevo09.chats.data.repository.ChatRepositoryImpl
import ru.sdevo09.chats.domain.repository.ChatRepository
import ru.sdevo09.chats.presentation.screen.chatdetail.ChatDetailViewModel
import ru.sdevo09.chats.presentation.screen.chatlist.ChatListViewModel

val chatsModule = module {
    single { get<Retrofit>().create(RamazanApi::class.java) }
    single { OnlineChannelDataSource(get()) }
    single { OnlineTopicDataSource(get()) }
    single { OnlineMessageDataSource(get()) }
    single { OnlineMessageEventsDataSource(messageEvents(get())) }
    single<ReactionDataSource> { OnlineReactionDataSource(get()) }
    single<ChatRepository> {
        ChatRepositoryImpl(
            channelSource = get(),
            topicSource = get(),
            messageSource = get(),
            eventsSource = get(),
            reactions = get(),
            origin = get<Retrofit>().baseUrl(),
        )
    }
    viewModel { ChatListViewModel(get(), get()) }
    viewModel { ChatDetailViewModel(get(), get()) }
}
