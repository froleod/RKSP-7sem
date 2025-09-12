package prac3.task1;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;

import java.util.Random;
import java.util.concurrent.TimeUnit;

public class Task1 {

    private static final Random random = new Random();

    public static void main(String[] args) {
        // Создаём датчики
        Observable<Integer> tempSensor = createTemperatureSensor();
        Observable<Integer> co2Sensor = createCO2Sensor();

        // Комбинируем данные и подписываем наблюдателя
        Observable.combineLatest(
                tempSensor,
                co2Sensor,
                (temp, co2) -> new SensorData(temp, co2)
        ).subscribe(new AlarmObserver());

        // Чтобы программа не завершилась сразу
        try {
            Thread.sleep(20000); // работает 20 секунд
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // ===== ФУНКЦИИ =====

    private static Observable<Integer> createTemperatureSensor() {
        return Observable.interval(1, TimeUnit.SECONDS)
                .map(t -> 15 + random.nextInt(16)); // 15–30
    }

    private static Observable<Integer> createCO2Sensor() {
        return Observable.interval(1, TimeUnit.SECONDS)
                .map(t -> 30 + random.nextInt(71)); // 30–100
    }


    // DTO для значений датчиков
    private static class SensorData {
        final int temperature;
        final int co2;

        SensorData(int temperature, int co2) {
            this.temperature = temperature;
            this.co2 = co2;
        }
    }

    // Наблюдатель для сигнализации
    private static class AlarmObserver implements Observer<SensorData> {
        @Override
        public void onSubscribe(Disposable d) {
            System.out.println("Сигнализация запущена...");
        }

        @Override
        public void onNext(SensorData data) {
            System.out.printf("Температура: %d°C, CO2: %d ppm%n",
                    data.temperature, data.co2);

            boolean tempHigh = data.temperature > 25;
            boolean co2High = data.co2 > 70;

            if (tempHigh && co2High) {
                System.out.println("ALARM!!!");
            } else if (tempHigh) {
                System.out.println("Предупреждение: температура выше нормы!");
            } else if (co2High) {
                System.out.println("Предупреждение: уровень CO2 выше нормы!");
            }
        }

        @Override
        public void onError(Throwable e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        @Override
        public void onComplete() {
            System.out.println("Наблюдение завершено.");
        }
    }
}
