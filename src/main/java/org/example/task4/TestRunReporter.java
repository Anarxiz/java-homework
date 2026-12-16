package org.example.task4;

import java.util.*;
import java.util.stream.Collectors;

public class TestRunReporter {
    public static void main(String[] args){
        List<TestResult> run = List.of(
                new TestResult("LoginTest",        Status.PASSED, 120),
                new TestResult("CreateTaskTest",   Status.PASSED, 940),
                new TestResult("UpdateStatusTest", Status.FAILED, 2100),
                new TestResult("CommentTest",      Status.PASSED, 380),
                new TestResult("DeleteTaskTest",   Status.FAILED, 760),
                new TestResult("StatsTest",        Status.SKIPPED, 0),
                new TestResult("LogoutTest",       Status.PASSED, 90)
        );

        TestRunReporter.printSummary(run);
    }

    public static void printSummary(List<TestResult> run){
        //T1
        Map<Status, List<String>> namesByStatus = run.stream()
                .collect(Collectors.groupingBy(
                        TestResult::status,
                        Collectors.mapping(
                                TestResult::name,
                                Collectors.toList())
                ));

        // T2
        List<String> longestTests = run.stream()
                .sorted(Comparator.comparingLong(TestResult::durationMs).reversed())
                .limit(3)
                .map(TestResult::name)
                .toList();


        // T3
        double averageTime = run.stream()
                .filter(s -> s.status() == Status.PASSED)
                .mapToLong(TestResult::durationMs)
                .average()
                .orElse(0.0);
        // Для точного совпадения по требованию
        double averageTime2 = run.stream()
                .filter(s -> s.status() == Status.PASSED)
                .collect(Collectors.averagingDouble(TestResult::durationMs));


        System.out.println("=== Сводка прогона ===");
        namesByStatus.forEach(((status, tests) ->
                System.out.printf("%s (%d): %s%n", status.toString(), tests.size(), String.join(", ", tests))
        ));

        System.out.printf("Топ-3 долгих: %s%n", String.join(", ", longestTests));

        System.out.printf("Среднее время прошедших: %.1f ms%n", averageTime);

    }
}
