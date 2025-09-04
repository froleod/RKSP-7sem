package prac2.task2;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Random;

public class GenerateFile {
    public static void main(String[] args) {
        String fileName = "bigfile.dat"; // имя файла
        int sizeInMB = 100;              // размер в мегабайтах
        int bufferSize = 1024 * 1024;    // 1 MB буфер
        byte[] buffer = new byte[bufferSize];
        Random random = new Random();

        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            for (int i = 0; i < sizeInMB; i++) {
                random.nextBytes(buffer); // заполняем случайными байтами
                fos.write(buffer);
            }
            System.out.println("Файл " + fileName + " размером " + sizeInMB + " MB создан успешно.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
