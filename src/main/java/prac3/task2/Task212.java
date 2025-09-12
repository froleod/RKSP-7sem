package prac3.task2;

import io.reactivex.rxjava3.core.Observable;

import java.util.Random;

public class Task212 {

    public static void main(String[] args) {
        Random random = new Random();

        Observable.range(1, 1000)
                .map(i -> random.nextInt(1001)) // случайные числа 0..1000
                .filter(n -> n > 500)           // только > 500
                .subscribe(System.out::println);
    }
}
