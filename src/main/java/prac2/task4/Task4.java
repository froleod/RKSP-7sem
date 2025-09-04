package prac2.task4;

import prac2.task3.Task3;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import static java.nio.file.StandardWatchEventKinds.*;

public class Task4 {
    // Кэш: путь - информация о файле
    private static final Map<Path, FileInfo> fileCache = new HashMap<>();

    public static void main(String[] args) {
        Path dir = Paths.get("watched"); // каталог для наблюдения

        try {
            if (!Files.exists(dir)) {
                Files.createDirectory(dir);
            }

            WatchService watchService = FileSystems.getDefault().newWatchService();
            dir.register(watchService, ENTRY_CREATE, ENTRY_MODIFY, ENTRY_DELETE);

            System.out.println("Наблюдение за каталогом: " + dir.toAbsolutePath());

            while (true) {
                WatchKey key = watchService.take(); // ждём событие
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();
                    Path filename = (Path) event.context();
                    Path fullPath = dir.resolve(filename);

                    if (kind == ENTRY_CREATE) {
                        System.out.println("Создан файл: " + filename);
                        updateFileInfo(fullPath);

                    } else if (kind == ENTRY_MODIFY) {
                        System.out.println("Изменён файл: " + filename);
                        showFileChanges(fullPath);
                        updateFileInfo(fullPath);

                    } else if (kind == ENTRY_DELETE) {
                        System.out.println("Удалён файл: " + filename);
                        FileInfo info = fileCache.remove(fullPath);
                        if (info != null) {
                            System.out.printf("Размер: %d байт, Checksum: 0x%04X%n",
                                    info.size, info.checksum);
                        } else {
                            System.out.println("Нет сохранённых данных для файла.");
                        }
                    }
                }
                key.reset();
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // Обновляем информацию о файле: содержимое, размер, checksum
    private static void updateFileInfo(Path path) {
        try {
            List<String> lines = Files.readAllLines(path);
            long size = Files.size(path);
            int checksum = Task3.calculateChecksum(path); // используем задание 3
            fileCache.put(path, new FileInfo(lines, size, checksum));
        } catch (IOException e) {
            // файл может быть бинарным или недоступен
        }
    }

    // Сравниваем старое и новое содержимое файла
    private static void showFileChanges(Path path) {
        try {
            FileInfo oldInfo = fileCache.getOrDefault(path, new FileInfo(new ArrayList<>(), 0, 0));
            List<String> newLines = Files.readAllLines(path);

            for (String line : newLines) {
                if (!oldInfo.lines.contains(line)) {
                    System.out.println(" + Добавлено: " + line);
                }
            }
            for (String line : oldInfo.lines) {
                if (!newLines.contains(line)) {
                    System.out.println(" - Удалено: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + path);
        }
    }

    // Вспомогательный класс для хранения информации
    private static class FileInfo {
        List<String> lines;
        long size;
        int checksum;

        FileInfo(List<String> lines, long size, int checksum) {
            this.lines = lines;
            this.size = size;
            this.checksum = checksum;
        }
    }
}
