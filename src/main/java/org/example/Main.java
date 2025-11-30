package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final String INPUT_DIR = "input_docs";
    private static final String OUTPUT_DIR = "output_csv";
    private static final int THREAD_COUNT = 4;

    public static void main(String[] args) {
        try {
            // генерация тестовіх данніх
            prepareTestData();

            System.out.println("Запуск процесса конвертации...");
            long startTime = System.currentTimeMillis();

            TxtToCsvConverter converter = new TxtToCsvConverter(THREAD_COUNT);
            converter.processDirectory(INPUT_DIR, OUTPUT_DIR);

            long endTime = System.currentTimeMillis();
            System.out.println("Конвертация завершена. Время выполнения: " + (endTime - startTime) + " мс.");
            System.out.println("Результаты находятся в папке: " + OUTPUT_DIR);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Метод создаст директорию и текстовые файлы если их нету
     */
    private static void prepareTestData() throws IOException {
        Path path = Path.of(INPUT_DIR);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }

        // создание примеров файла если в папке ничего нету
        if (Files.list(path).findAny().isEmpty()) {
            Files.write(path.resolve("dataset_1.txt"), List.of("ID Name Age", "101 Alex 25", "102 Maria 30"));
            Files.write(path.resolve("dataset_2.txt"), List.of("Product Price Stock", "Laptop 1200 50", "Mouse 20 500"));
            Files.write(path.resolve("dataset_3.txt"), List.of("City Country", "Berlin Germany", "Paris France"));
        }
    }
}