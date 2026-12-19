package org.example;

import java.util.AbstractMap;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class DataAggregator {

    private static final double DEFAULT_PRICE = 0.0;
    private static final String DEFAULT_DESCRIPTION = "Нет данных";
    private static final double DEFAULT_RATING = 0.0;

    private final Random random;
    private final long minDelayMs;
    private final long maxDelayMs;
    private final double failureProbability;

    // задержка 1–3 сек, вероятность ошибки 20%
    public DataAggregator() {
        this(new Random(), 1000, 3000, 0.2);
    }

    // для тестов
    public DataAggregator(Random random, long minDelayMs, long maxDelayMs, double failureProbability) {
        this.random = random;
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
        this.failureProbability = failureProbability;
    }

    // protected для тестов
    protected double fetchPrice(String productName) {
        simulateDelay();
        maybeFail("price");
        return 899.99;
    }

    protected String fetchDescription(String productName) {
        simulateDelay();
        maybeFail("description");
        return "Описание товара: " + productName;
    }

    protected double fetchRating(String productName) {
        simulateDelay();
        maybeFail("rating");
        return 4.7;
    }

    private void simulateDelay() {
        try {
            long delay = minDelayMs + (long) (random.nextDouble() * (maxDelayMs - minDelayMs));
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }

    private void maybeFail(String service) {
        if (random.nextDouble() < failureProbability) {
            throw new RuntimeException(service + " service failed");
        }
    }

    // три задачи запуск CompletableFuture<>
    public ProductInfo aggregateProductInfo(String productName) {
        CompletableFuture<Double> priceFuture = CompletableFuture
                .supplyAsync(() -> fetchPrice(productName))
                .exceptionally(ex -> {
                    logError("price", ex);
                    return DEFAULT_PRICE;
                });

        CompletableFuture<String> descriptionFuture = CompletableFuture
                .supplyAsync(() -> fetchDescription(productName))
                .exceptionally(ex -> {
                    logError("description", ex);
                    return DEFAULT_DESCRIPTION;
                });

        CompletableFuture<Double> ratingFuture = CompletableFuture
                .supplyAsync(() -> fetchRating(productName))
                .exceptionally(ex -> {
                    logError("rating", ex);
                    return DEFAULT_RATING;
                });

        // три CompletableFuture через thenCombine
        return priceFuture
                .thenCombine(descriptionFuture, AbstractMap.SimpleEntry::new)
                .thenCombine(ratingFuture, (entry, rating) -> new ProductInfo(
                        productName,
                        entry.getKey(),
                        entry.getValue(),
                        rating))
                .join(); // дожидаемся результата
    }

    private void logError(String service, Throwable ex) {
        Throwable cause = (ex instanceof CompletionException && ex.getCause() != null)
                ? ex.getCause() : ex;
        System.err.println("[WARN] Сервис '" + service + "' недоступен: " + cause.getMessage());
    }
}