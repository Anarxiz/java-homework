package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TestLogParser {
    private final List<String> errors = new ArrayList<>();
    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    // Сделал main внутри этого класса, по T4 в задании
    public static void main(String[] args) {
        Path path = Path.of("run.log");
        List<String> lines;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            lines = reader.lines().toList();
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла run.log: " + e.getMessage());
            return;
        }

        TestLogParser parser = new TestLogParser();
        List<TestResult> results = parser.parse(lines);

        System.out.println("Результаты:");
        for (TestResult result : results) {
            System.out.println("\t" + result.name() + " — " + result.status() + " (" + result.durationMs() + " ms)");
        }

        List<String> errors = parser.getErrors();
        if (errors.isEmpty()) {
            System.out.println("Битые строки: битых строк нет");
        } else {
            System.out.println("Битые строки:");
            for (String error : errors) {
                System.out.println("\t" + error);
            }
        }

        Optional<TestResult> failed = parser.firstFailed(results);
        String firstFailedText = failed
                .map(result -> result.name() + " — " + result.status()
                        + " (" + result.durationMs() + " ms)")
                .orElse("Падений нет");

        System.out.println("Первый упавший: " + firstFailedText);
    }

    public List<TestResult> parse(List<String> lines){
        // Record автоматически создаёт equals/hashCode по всем компонентам.
        // Поэтому результаты одного теста с разными статусами или длительностью
        // не равны, и Set<TestResult> не удалит повторы по имени.
        // LinkedHashMap использует имя теста как ключ, put заменяет предыдущую
        // запись последней, сохраняя порядок первого появления имён.
        Map<String, TestResult> results = new LinkedHashMap<>();
        errors.clear();

        for (int i = 0; i < lines.size(); i++){
            String line = lines.get(i);
            int lineNumber = i + 1;

            if (line == null || line.isBlank()){
                errors.add("Строка " + lineNumber + ": пустая строка");
                continue;
            }

            try {
                TestResult result = parseLine(line);
                results.put(result.name(), result);
            } catch (NumberFormatException e){
                errors.add("Строка " + lineNumber + " ('" + line + "'): " + "Не удалось преобразовать время выполнения");
            } catch (IllegalArgumentException e){
                errors.add("Строка " + lineNumber + " ('" + line + "'): " + "Не удалось преобразовать статус");
            } catch (IllegalStateException e){
                errors.add("Строка " + lineNumber + " ('" + line + "'): " + e.getMessage());
            }
        }

        return new ArrayList<>(results.values());
    }

    public Optional<TestResult> firstFailed(List<TestResult> results){
        if (results == null) {
            return Optional.empty();
        }

        for (TestResult result : results) {
            if (result != null && result.status() == Status.FAILED) {
                return Optional.of(result);
            }
        }

        return Optional.empty();
    }

    private TestResult parseLine(String line){
        String[] params = line.split("\\|", -1);
        if (params.length != 3){
            throw new IllegalStateException("Ожидалось 3 поля, получено " + params.length);
        }

        // Имя
        String name = params[0].trim();
        if (name.isEmpty()){
            throw new IllegalStateException("Имя теста не может быть пустым");
        }

        // Статус
        Status status = Status.valueOf(params[1].trim().toUpperCase());

        // Время выполнения
        long durationMs = Long.parseLong(params[2].trim());
        if (durationMs < 0) {
            throw new IllegalStateException("Время выполнения < 0");
        }

        return new TestResult(name, status, durationMs);
    }
}
