package prac2.task3;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Task3 {

    public static void main(String[] args) {
        Path path = Paths.get("src/main/java/prac2/task2/bigfile.dat");
        try {
            int checksum = calculateChecksum(path);
            System.out.printf("16-битная контрольная сумма файла %s = 0x%04X (%d)%n",
                    path.getFileName(), checksum, checksum);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static int calculateChecksum(Path path) throws IOException {
        try (FileChannel channel = new FileInputStream(path.toFile()).getChannel()) {
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int checksum = 0;

            while (channel.read(buffer) > 0) {
                buffer.flip();
                while (buffer.remaining() >= 2) {
                    // Читаем по 2 байта как short (16 бит)
                    short value = buffer.getShort();
                    checksum += (value & 0xFFFF); // учитываем беззнаковость

                    // «свёртка» переполнения (оставляем только 16 бит)
                    checksum = (checksum & 0xFFFF) + (checksum >> 16);
                }

                // если остался 1 байт — добавляем его
                if (buffer.remaining() > 0) {
                    byte b = buffer.get();
                    checksum += (b & 0xFF);
                    checksum = (checksum & 0xFFFF) + (checksum >> 16);
                }

                buffer.clear();
            }

            // ещё раз сворачиваем, если было переполнение
            while ((checksum >> 16) != 0) {
                checksum = (checksum & 0xFFFF) + (checksum >> 16);
            }

            // инверсия результата (как в алгоритме IP checksum)
            checksum = ~checksum & 0xFFFF;

            return checksum;
        }
    }
}
