package ru.sdevo09.chats.di

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.sdevo09.chats.data.api.ChannelApi
import ru.sdevo09.chats.data.api.MessageApi
import ru.sdevo09.chats.data.api.*
import ru.sdevo09.chats.data.repository.OnlineChatRepository
import ru.sdevo09.chats.domain.repository.ChatRepository
import ru.sdevo09.chats.presentation.viewmodel.ChatViewModel

import ru.sdevo09.chats.data.api.ChatTopicApi

val chatsModule = module {
    single { get<retrofit2.Retrofit>().create(OnlineChatApi::class.java) }
    single<ChatTopicApi> { get<retrofit2.Retrofit>().create(OnlineChatTopicApi::class.java) }
    single<ChannelApi> { OnlineChannelDataSource(get()) }
    single<MessageApi> { OnlineMessageDataSource(get(), get<retrofit2.Retrofit>().baseUrl()) }
    single<ChatRepository> { OnlineChatRepository(get(), get(), get()) }
    viewModel { ChatViewModel(get(), messageEvents(get())) }
}
