package prac3.task2;

import io.reactivex.rxjava3.core.Observable;

import java.util.Random;

public class Task232 {
    public static void main(String[] args) {
        Random random = new Random();

        Observable.range(1,10)
                .map(i-> random.nextInt(100))
                .take(5)
                .subscribe(System.out::println);
    }
}
