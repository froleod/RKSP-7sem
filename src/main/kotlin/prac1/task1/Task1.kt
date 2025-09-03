package org.example.prac1.task1

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.RecursiveTask
import kotlin.random.Random
import kotlin.system.measureTimeMillis

// Последовательная реализация
fun sumSequential(array: IntArray): Long {
    var sum = 0L
    for (element in array) {
        sum += element
        Thread.sleep(1)
    }
    return sum
}


//fun sumCoroutines(array: IntArray) = runBlocking {
//    // Использование flow для асинхронного создания потока чисел
//    val sumFlow = flow {
//        for (number in array) {
//            emit(number) // "Выпускаем" каждое число в поток
//            Thread.sleep(1)
////            delay(    1) // Имитируем какую-то асинхронную работу
//
//        }
//    }
//
//    // Собираем сумму чисел из потока
//    val totalSum = sumFlow.reduce { accumulator, value ->
//        accumulator + value
//    }
//
//    println("Сумма массива: $totalSum")
//}

suspend fun sumCoroutines(array: IntArray, numCoroutines: Int): Long = withContext(Dispatchers.Default) {
    val partSize = array.size / numCoroutines
    val results = MutableList(numCoroutines) { 0L }

    val jobs = List(numCoroutines) { i ->
        launch {
            val startIndex = i * partSize
            val endIndex = if (i == numCoroutines - 1) array.size else (i + 1) * partSize
            var sum = 0L
            for (j in startIndex until endIndex) {
                sum += array[j]
                delay(1)
            }
            results[i] = sum
        }
    }

    jobs.forEach { it.join() }
    results.sum()
}

// ForkJoin реализация
class SumTask(private val array: IntArray, private val start: Int, private val end: Int) : RecursiveTask<Long>() {
    override fun compute(): Long {
        if (end - start < 1000) {
            var sum = 0L
            for (i in start until end) {
                sum += array[i]
                Thread.sleep(1)
            }
            return sum
        } else {
            val mid = (start + end) / 2
            val leftTask = SumTask(array, start, mid)
            val rightTask = SumTask(array, mid, end)
            leftTask.fork()
            val rightResult = rightTask.compute()
            val leftResult = leftTask.join()
            return leftResult + rightResult
        }
    }
}


suspend fun main() {
    val size = 10000
    val array = IntArray(size) { Random.nextInt(100) }

    val sequentialTime = measureTimeMillis {
        val sum = sumSequential(array)
        println("Sequential Sum: $sum")
    }

    println("Sequential Time: $sequentialTime ms")


    val coroutinesTime = measureTimeMillis {
        val sum = sumCoroutines(array, 5)
        println("Coroutines Sum: $sum")
    }
    println("Coroutines Time: $coroutinesTime ms")

    val forkJoinPool = ForkJoinPool()
    val forkJoinTime = measureTimeMillis {
        val task = SumTask(array, 0, array.size)
        val sum = forkJoinPool.invoke(task)
        println("ForkJoin Sum: $sum")
    }
    println("ForkJoin Time: $forkJoinTime ms")

}