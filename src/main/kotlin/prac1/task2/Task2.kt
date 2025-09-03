package org.example.prac1.task2

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.random.Random

suspend fun processRequest(number: Int): Int {
    val delay = Random.nextLong(1000L, 5000L)
    delay(delay)
    return number * number
}

//fun main() = runBlocking {
//    while (true) {
//        print("Введите число (или 'exit' для выхода): ")
//        val input = readLine()
//        if (input == "exit") {
//            break
//        }
//        val number = input?.toIntOrNull()
//        if (number != null) {
//            val job = async {
//                val startTime = System.currentTimeMillis()
//                val result = processRequest(number)
//                val endTime = System.currentTimeMillis()
//                val requestTime = endTime - startTime
//                println("Результат: $result (время обработки: $requestTime мс)")
//            }
//            job.await()
//        }
//    }
//}

fun main() = runBlocking {
    val channel = Channel<Int>()

    launch {
        while (true) {
            print("Введите число (или 'exit' для выхода): ")
            val input = readLine()
            if (input == "exit") {
                channel.close()
                break
            }
            val number = input?.toIntOrNull()
            if (number != null) {
                channel.send(number)
            }
        }
    }

    while (true) {
        val number = channel.receiveCatching().getOrNull()
        if (number == null) {
            break
        }
        launch {
            val startTime = System.currentTimeMillis()
            val result = processRequest(number)
            val endTime = System.currentTimeMillis()
            val requestTime = endTime - startTime
            println("Результат: $result (время обработки: $requestTime мс)")
        }
    }
}