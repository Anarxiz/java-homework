package org.example.MainTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class ParallelRunner {
    public static void main(String[] args){
        List<Callable<TestResult>> tests = List.of(
                fakeTest("LoginTest", 300, Status.PASSED),
                fakeTest("CreateTaskTest", 400, Status.PASSED),
                fakeTest("UpdateStatusTest", 500, Status.FAILED),
                fakeTest("CommentTest", 350, Status.PASSED),
                fakeTest("DeleteTaskTest", 450, Status.FAILED),
                fakeTest("StatsTest", 300, Status.PASSED),
                fakeTest("ProfileTest", 400, Status.PASSED),
                fakeTest("LogoutTest", 500, Status.PASSED)
        );

        long totalTime;
        List<TestResult> results = new ArrayList<>();
        try (ExecutorService service = Executors.newFixedThreadPool(4)) {
            long startTime = System.nanoTime();
            List<Future<TestResult>> futures = service.invokeAll(tests);

            for (Future<TestResult> future : futures){
                results.add(future.get());
            }

            totalTime = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
        }
        catch (InterruptedException e){
            Thread.currentThread().interrupt();
            System.err.println("Прогон прерван");
            return;
        }
        catch (ExecutionException e){
            System.err.println("Ошибка выполнения задачи: " + e.getCause());
            return;
        }

        Map<Status, Long> countByStatus = results.stream()
                .collect(Collectors.groupingBy(
                        TestResult::status,
                        Collectors.counting()
                        ));

        long summaryTime = results.stream()
                .mapToLong(TestResult::durationMs)
                .sum();

        System.out.printf("Прошло: %d, упало: %d%n",
                countByStatus.getOrDefault(Status.PASSED, 0L),
                countByStatus.getOrDefault(Status.FAILED, 0L));
        System.out.printf("Суммарное время тестов: %d ms%n", summaryTime);
        System.out.printf("Реальное время прогона: %d ms%n", totalTime);
        System.out.printf("Параллельность сэкономила: %d ms%n", summaryTime - totalTime);
    }

    static Callable<TestResult> fakeTest(String name, long durationMs, Status status) {
        return () -> {
            Thread.sleep(durationMs);
            return new TestResult(name, status, durationMs);
        };
    }

}
