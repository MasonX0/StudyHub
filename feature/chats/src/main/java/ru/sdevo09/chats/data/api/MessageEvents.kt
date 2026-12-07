package ru.sdevo09.chats.data.api

import java.io.IOException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.*
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import retrofit2.Retrofit
import ru.sdevo09.chats.domain.model.MessageEvent

internal fun messageEvents(retrofit: Retrofit): Flow<MessageEvent> = callbackFlow<MessageEvent> {
    val request = Request.Builder().url(requireNotNull(retrofit.baseUrl().resolve("channels/sse"))).build()
    val client = (retrofit.callFactory() as OkHttpClient).newBuilder()
        .readTimeout(0, java.util.concurrent.TimeUnit.MILLISECONDS).build()
    val source = EventSources.createFactory(client).newEventSource(request, object : EventSourceListener() {
        override fun onOpen(eventSource: EventSource, response: Response) { trySend(MessageEvent.Connected) }
        override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
            if (type == "messageReceived") {
                val channel = runCatching { Json.parseToJsonElement(data).jsonObject["chatId"]?.jsonPrimitive?.content }.getOrNull()
                if (channel != null) trySend(MessageEvent.Received(channel))
            }
        }
        override fun onClosed(eventSource: EventSource) { close(IOException("Stream closed")) }
        override fun onFailure(eventSource: EventSource, t: Throwable?, response: Response?) { close(t ?: IOException("Stream failed")) }
    })
    awaitClose { source.cancel() }
}.retryWhen { _, attempt -> delay(1000L * (attempt + 1).coerceAtMost(10)); true }
