package org.example.FirstTask;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataAggregator {

    public static void main(String[] args) {
        DataAggregator aggregator = new DataAggregator();

        for (int i = 1; i <= 3; i++) {
            System.out.println("Запуск " + i + ":");
            System.out.println(aggregator.aggregateProductInfo("Ноутбук"));
            System.out.println();
        }
    }

    public ProductInfo aggregateProductInfo(String productName){
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            CompletableFuture<Double> priceFuture =
                    CompletableFuture.supplyAsync(
                            () -> fetchPrice(productName),
                            pool
                    ).exceptionally(error -> 0.0);

            CompletableFuture<String> descriptionFuture =
                    CompletableFuture.supplyAsync(
                            () -> fetchDescription(productName),
                            pool
                    ).exceptionally(error -> "Нет данных");

            CompletableFuture<Double> ratingFuture =
                    CompletableFuture.supplyAsync(
                            () -> fetchRating(productName),
                            pool
                    ).exceptionally(error -> 0.0);

            CompletableFuture<ProductInfo> productFuture =
                    CompletableFuture.allOf(
                            priceFuture,
                            descriptionFuture,
                            ratingFuture
                    ).thenApply(ignored -> new ProductInfo(
                            productName,
                            priceFuture.join(),
                            descriptionFuture.join(),
                            ratingFuture.join()
                    ));

            return productFuture.join();
        }
    }


    public double fetchPrice(String productName) {
        try {
            Thread.sleep(1000);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Получение цены прервано", e);
        }

        if (Math.random() < 0.2) {
            throw new RuntimeException("Не удалось получить цену: " + productName);
        }

        return 899.99;
    }

    public String fetchDescription(String productName) {
        try {
            Thread.sleep(3000);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Получение описания прервано", e);
        }

        if (Math.random() < 0.2) {
            throw new RuntimeException("Не удалось получить описание: " + productName);
        }

        return "Ноутбук для работы и учёбы";
    }

    public double fetchRating(String productName) {
        try {
            Thread.sleep(2000);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Получение рейтинга прервано", e);
        }

        if (Math.random() < 0.2) {
            throw new RuntimeException("Не удалось получить рейтинг: " + productName);
        }

        return 4.7;
    }
}
