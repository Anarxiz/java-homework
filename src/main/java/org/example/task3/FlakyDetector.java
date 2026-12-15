package org.example.task3;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class FlakyDetector {
    public static void main(String[] args){
        Path run1Path = Path.of("run1.log");
        Path run2Path = Path.of("run2.log");
        List<String> run1, run2;

        try (BufferedReader reader1 = Files.newBufferedReader(run1Path);
             BufferedReader reader2 = Files.newBufferedReader(run2Path)) {
            run1 = reader1.lines().toList();
            run2 = reader2.lines().toList();
        }
        catch (IOException e){
            System.err.println("Не удалось прочитать файл логов: " + e.getMessage());
            return;
        }

        FlakyDetector detector = new FlakyDetector();

        List<String> flakyCandidates = detector.flaky(run1, run2);

        System.out.println("Flaky-кандидаты: " + (flakyCandidates.isEmpty() ? "нет кандидатов" : flakyCandidates));
        System.out.println("Прогон 1, сводка: " + detector.statusSummary(run1));
        System.out.println("Прогон 2, сводка: " + detector.statusSummary(run2));
    }

    public Set<String> failed(List<String> run){
       return collectByStatus(run, TestStatus.FAILED);
    }

    public Set<String> passed(List<String> run){
        return collectByStatus(run, TestStatus.PASSED);
    }

    public List<String> flaky(List<String> run1, List<String> run2){
        Set<String> failedInRun1 = failed(run1);
        Set<String> passedInRun2 = passed(run2);

        failedInRun1.retainAll(passedInRun2);
        return new ArrayList<>(failedInRun1);
    }

    public Map<String, Long> statusSummary(List<String> run){
        Map<String, Long> summary = new HashMap<>();
        if (run == null) {
            return summary;
        }

        for (String line : run){
            checkLine(line)
                    .map(record -> record.status().name())
                    .ifPresent(statusName -> summary.merge(statusName, 1L, Long::sum));
        }

        return summary;
    }

    private Set<String> collectByStatus(List<String> run, TestStatus expectedStatus){
        Set<String> testNames = new LinkedHashSet<>();
        if (run == null || run.isEmpty() || expectedStatus == null) {
            return testNames;
        }

        for (String line : run) {
            checkLine(line)
                    .filter(testRecord -> testRecord.status().equals(expectedStatus))
                    .map(TestRecord::name)
                    .ifPresent(testNames::add);
        }

        return testNames;
    }

    private Optional<TestRecord> checkLine(String line){
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }

        String[] params = line.split("\\|", -1);
        if (params.length != 2){
            return Optional.empty();
        }

        String name = params[0].trim();
        if (name.isEmpty()){
            return Optional.empty();
        }

        try {
            TestStatus status = TestStatus.valueOf(params[1].trim());
            return Optional.of(new TestRecord(name, status));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

    }
}
