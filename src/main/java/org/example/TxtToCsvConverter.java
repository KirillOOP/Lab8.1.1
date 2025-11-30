package org.example;

import java.io.*;
import java.nio.file.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

public class TxtToCsvConverter {
    private final ExecutorService executor;

    // потоки
    public TxtToCsvConverter(int threadCount) {
        this.executor = Executors.newFixedThreadPool(threadCount);
    }

    public void processDirectory(String inputDir, String outputDir) throws IOException, InterruptedException {
        // создание папки для для готовых айлов если она отсутсвует
        Files.createDirectories(Paths.get(outputDir));

        // поиск .txt файлов
        try (Stream<Path> paths = Files.walk(Paths.get(inputDir))) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".txt"))
                    .forEach(path -> {
                        executor.submit(() -> convertFile(path, outputDir));
                    });
        }

        // завершение работы executorservice
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
    }

    private void convertFile(Path inputFile, String outputDir) {
        // смена имени: было data.txt -> стало data.csv
        String newFileName = inputFile.getFileName().toString().replace(".txt", ".csv");
        Path outputFile = Paths.get(outputDir, newFileName);

        try (BufferedReader reader = Files.newBufferedReader(inputFile);
             BufferedWriter writer = Files.newBufferedWriter(outputFile)) {

            String line;
            while ((line = reader.readLine()) != null) {
                // замена пробелов на запятые
                String csvLine = line.replaceAll("\\s+", ",");

                writer.write(csvLine);
                writer.newLine();
            }
            System.out.println("Файл готов: " + newFileName + " (сделал поток: " + Thread.currentThread().getName() + ")");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}