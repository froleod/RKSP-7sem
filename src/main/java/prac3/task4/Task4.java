package prac3.task4;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.util.List;
import java.util.Random;

public class Task4 {

    // ====== Класс File ======
    static class FileData {
        String type; // XML, JSON, XLS
        int size;    // 10..100

        FileData(String type, int size) {
            this.type = type;
            this.size = size;
        }

        @Override
        public String toString() {
            return "File{" + type + ", size=" + size + "}";
        }
    }

    // ====== Генератор файлов ======
    static @NonNull Flowable<Object> generateFiles() {
        List<String> types = List.of("XML", "JSON", "XLS");
        Random random = new Random();

        return Flowable.generate(emitter -> {
            String type = types.get(random.nextInt(types.size()));
            int size = 10 + random.nextInt(91); // 10..100
            FileData file = new FileData(type, size);

            emitter.onNext(file);

            // задержка 100..1000 мс
            int delay = 100 + random.nextInt(901);
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                emitter.onError(e);
            }
        }).subscribeOn(Schedulers.io());
    }

    // ====== Обработчик файлов ======
    static void processFile(FileData file, String handlerType) {
        if (file.type.equals(handlerType)) {
            try {
                long time = file.size * 7L;
                System.out.printf("[%s] Обрабатываю %s (%d мс)%n",
                        handlerType, file, time);
                Thread.sleep(time);
                System.out.printf("[%s] Обработан %s%n", handlerType, file);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Очередь с вместимостью 5 файлов
        generateFiles()
                .onBackpressureBuffer(5)
                .observeOn(Schedulers.computation())
                .subscribe(file -> {
                    Flowable.just(file).subscribe(f -> processFile((FileData) f, "XML"));
                    Flowable.just(file).subscribe(f -> processFile((FileData) f, "JSON"));
                    Flowable.just(file).subscribe(f -> processFile((FileData) f, "XLS"));
                });

        Thread.sleep(20000);
    }
}
