package prac2.task1;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Task1 {

    public static void main(String[] args) {
        Path path = Paths.get("src/main/java/prac2/task1/file.txt");
        try {
            List<String> lines = Files.readAllLines(path);
            System.out.println("Содержимое файла:");
            for (String line : lines) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
    }
}
