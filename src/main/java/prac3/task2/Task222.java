package prac3.task2;

import io.reactivex.rxjava3.core.Observable;

import java.util.Random;

public class Task222 {

    public static void main(String[] args) {
        Random random = new Random();

        // Первый поток (1000 случайных цифр 0–9)
        Observable<Integer> stream1 = Observable.range(1, 1000)
                .map(i -> random.nextInt(10));

        // Второй поток (1000 случайных цифр 0–9)
        Observable<Integer> stream2 = Observable.range(1, 1000)
                .map(i -> random.nextInt(10));

        // Последовательно объединяем
        Observable.concat(stream1, stream2)
                .subscribe(n -> System.out.print(n + " "));
    }
}
