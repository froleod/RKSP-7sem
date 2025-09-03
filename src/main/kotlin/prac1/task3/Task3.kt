package org.example.prac1.task3

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlin.random.Random

enum class FileType {
    XML, JSON, XLS
}

data class File(val type: FileType, val size: Int)

// Функция-генератор файлов, запускаемая в отдельной корутине
fun CoroutineScope.fileGenerator(channel: SendChannel<File>) = launch {
    while (true) {
        val fileType = FileType.values().random()
        val fileSize = Random.nextInt(10, 101)
        val file = File(fileType, fileSize)
        delay(Random.nextLong(100, 1001))
        // Отправка файла в канал
        channel.send(file)
    }
}

// Функция-обработчик файлов, запускаемая в отдельной корутине
fun CoroutineScope.fileProcessor(fileType: FileType, channel: ReceiveChannel<File>) = launch {
    for (file in channel) {
        if (file.type == fileType) {
            val processingTime = file.size * 7L
            println("Processing file: $file")
            delay(processingTime)
            println("File processed: $file")
        }
    }
}

fun main() = runBlocking {
    // Создание канала для очереди файлов с вместимостью 5
    val fileQueue = Channel<File>(capacity = 5)

    // Запуск корутины-генератора файлов
    launch { fileGenerator(fileQueue) }

    // Запуск корутин-обработчиков файлов для каждого типа
    val xmlProcessor = fileProcessor(FileType.XML, fileQueue)
    val jsonProcessor = fileProcessor(FileType.JSON, fileQueue)
    val xlsProcessor = fileProcessor(FileType.XLS, fileQueue)

    // Ожидание завершения всех обработчиков файлов
    joinAll(xmlProcessor, jsonProcessor, xlsProcessor)
}