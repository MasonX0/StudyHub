
package ru.sdevo09.chats.presentation.viewmodel.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

public object GlobalScope : CoroutineScope {
    /**
     * Returns [EmptyCoroutineContext].
     */

    override val coroutineContext: CoroutineContext
        get() = EmptyCoroutineContext
}
fun main() = runBlocking {
    // Создаем контекст с использованием Job и Dispatchers.IO
    val scope = CoroutineScope(Job() + Dispatchers.IO)

    // Запускаем корутину в заданном контексте
    val job = scope.launch {
        // Выполняем блокирующий код в корутине
        println("Запущен в ${Thread.currentThread().name}")
        delay(1000)
        println("Закончен в ${Thread.currentThread().name}")
    }

    // Ожидаем завершения job
    job.join()
    println("Все корутины завершены.")
}
fun main(args: Array<String>) = runBlocking {
    println("Начало выполнения программы")

    // Создание пользовательского CoroutineScope
    val scope = CoroutineScope(Job() + Dispatchers.Default)

    // Создание и запуск корутины
    val job = scope.launch {
    }

    println("Продолжение выполнения программы")
    job.join() // Дожидаеся выполнения корутины
}
