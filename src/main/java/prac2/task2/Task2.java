package prac2.task2;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;

public class Task2 {

    public static void main(String[] args) throws Exception {
        File source = new File("src/main/java/prac2/task2/bigfile.dat");

        testCopy("IO Streams", source, new File("copy_io.dat"), Task2::copyByIO);
        testCopy("NIO FileChannel", source, new File("copy_channel.dat"), Task2::copyByChannel);
        testCopy("Apache Commons IO", source, new File("copy_commons.dat"), Task2::copyByCommons);
        testCopy("Files.copy()", source, new File("copy_files.dat"), Task2::copyByFiles);
    }


    // обычные потоки IO
    private static void copyByIO(File src, File dst) throws IOException {
        try(InputStream in = new FileInputStream(src); OutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[8192];
            int length;
            while((length = in.read(buf)) > 0) {
                out.write(buf, 0, length);
            }
        }
    }

    // FileChannel
    private static void copyByChannel(File src, File dst) throws IOException {
        try(FileChannel inChannel = new FileInputStream(src).getChannel();
            FileChannel outChannel = new FileOutputStream(dst).getChannel()) {
            long size = inChannel.size();
            long transferred = 0;
            while(transferred < size) {
                transferred += inChannel.transferTo(transferred, size, outChannel);
            }
        }
    }

    // Apache Commons IO
    private static void copyByCommons(File src, File dst) throws IOException {
        FileUtils.copyFile(src, dst);
    }

    // Files.copy()
    private static void copyByFiles(File src, File dst) throws IOException {
        Files.copy(src.toPath(), dst.toPath());
    }

    private static void testCopy(String methodName, File src, File dst, CopyMethod method) throws Exception {
        long startTime = System.nanoTime();
        long startMemory = getUsedMemory();

        method.copy(src, dst);

        long elapsedTime = System.nanoTime() - startTime;
        long usedMemory = getUsedMemory() - startMemory;

        System.out.printf("%s: %d ms, %d KB%n",
                methodName,
                TimeUnit.NANOSECONDS.toMillis(elapsedTime),
                usedMemory / 1024);
    }

    private static long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    @FunctionalInterface
    interface CopyMethod {
        void copy(File src, File dst) throws Exception;
    }
}
