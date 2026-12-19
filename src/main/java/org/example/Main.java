package org.example;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");

        DataAggregator aggregator = new DataAggregator();

        System.out.println("Запуск агрегации для товара 'Ноутбук'...");
        long start = System.currentTimeMillis();

        ProductInfo info = aggregator.aggregateProductInfo("Ноутбук");

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("Готово за " + elapsed + " ms");
        System.out.println(info);
    }
}