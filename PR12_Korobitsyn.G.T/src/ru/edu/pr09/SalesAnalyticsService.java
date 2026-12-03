package ru.edu.pr09;

import java.util.*;
import java.util.stream.Collectors;

public class SalesAnalyticsService {

    /**
     * Возвращает top-N продаж с суммой не ниже переданного порога.
     * Сортировка: сумма по убыванию, при равенстве — менеджер по возрастанию.
     * Исходный список не изменяется.
     */
    public List<Sale> topSales(List<Sale> sales, double min, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return sales.stream()
                .filter(sale -> sale.amount() >= min)
                .sorted(Comparator.comparingDouble(Sale::amount)
                        .reversed()
                        .thenComparing(Sale::manager))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Максимальная продажа; для пустого списка возвращает Optional.empty(). */
    public Optional<Sale> maxSale(List<Sale> sales) {
        return sales.stream()
                .max(Comparator.comparingDouble(Sale::amount));
    }

    /** Новая Map: менеджер -> суммарная выручка. */
    public Map<String, Double> totalsByManager(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::manager,
                        Collectors.summingDouble(Sale::amount)));
    }

    /** Средняя сумма продаж в регионе; если продаж нет, возвращает 0.0. */
    public double averageByRegion(List<Sale> sales, String region) {
        return sales.stream()
                .filter(sale -> sale.region().equals(region))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    /**
     * Вариант 16Б: топ-N продаж заданного региона по сумме по убыванию.
     * Для региона без продаж возвращается пустой список.
     */
    public List<Sale> topSalesByRegion(List<Sale> sales, String region, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return sales.stream()
                .filter(sale -> sale.region().equals(region))
                .sorted(Comparator.comparingDouble(Sale::amount).reversed()
                        .thenComparing(Sale::manager)
                        .thenComparing(Sale::id))
                .limit(limit)
                .collect(Collectors.toList());
    }
}
