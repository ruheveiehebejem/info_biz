package ru.edu.pr09;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class SelfCheck {
    private static final SalesAnalyticsService SERVICE = new SalesAnalyticsService();
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static List<Sale> baseSales() {
        return List.of(
                new Sale("S1", "Ivanov", "Moscow", 150000),
                new Sale("S2", "Petrova", "SPb", 92000),
                new Sale("S3", "Ivanov", "Moscow", 240000),
                new Sale("S4", "Lee", "Kazan", 45000));
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--interactive".equals(args[0])) {
            interactive();
            return;
        }
        runUnitChecks();
        runDataDriven(Path.of("data", "sample.csv"));
        System.out.println("RESULT: " + passed + " PASS, " + failed + " FAIL");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runUnitChecks() {
        List<Sale> sales = baseSales();

        // 1–5: topSales
        List<Sale> top = SERVICE.topSales(sales, 50000, 3);
        check("01 topSales filters and sorts descending",
                top.size() == 3 && top.get(0).id().equals("S3")
                        && top.get(1).id().equals("S1") && top.get(2).id().equals("S2"));
        check("02 topSales empty source returns empty list",
                SERVICE.topSales(List.of(), 50000, 3).isEmpty());
        check("03 topSales no sale reaches threshold",
                SERVICE.topSales(sales, 300000, 3).isEmpty());
        check("04 topSales respects limit",
                SERVICE.topSales(sales, 0, 2).size() == 2);
        check("05 topSales does not modify source (R1)",
                sales.size() == 4 && sales.get(0).id().equals("S1"));

        // 6–8: maxSale
        Optional<Sale> maximum = SERVICE.maxSale(sales);
        check("06 maxSale returns S3",
                maximum.isPresent() && maximum.get().id().equals("S3")
                        && maximum.get().amount() == 240000);
        check("07 maxSale empty source returns Optional.empty",
                SERVICE.maxSale(List.of()).isEmpty());
        check("08 maxSale one item returns that item",
                SERVICE.maxSale(List.of(sales.get(0))).orElseThrow().equals(sales.get(0)));

        // 9–11: totalsByManager
        Map<String, Double> totals = SERVICE.totalsByManager(sales);
        check("09 totalsByManager groups and sums",
                totals.size() == 3 && Math.abs(totals.get("Ivanov") - 390000.0) < 0.001);
        check("10 totalsByManager empty source returns empty map",
                SERVICE.totalsByManager(List.of()).isEmpty());
        check("11 totalsByManager one manager returns one key",
                SERVICE.totalsByManager(List.of(
                        new Sale("A", "Same", "R", 10),
                        new Sale("B", "Same", "R", 20))).size() == 1);

        // 12–14: averageByRegion
        check("12 averageByRegion calculates Moscow average",
                Math.abs(SERVICE.averageByRegion(sales, "Moscow") - 195000.0) < 0.001);
        check("13 averageByRegion unknown region returns 0.0",
                SERVICE.averageByRegion(sales, "NoRegion") == 0.0);
        check("14 averageByRegion empty source returns 0.0",
                SERVICE.averageByRegion(List.of(), "Moscow") == 0.0);

        // 15–18: Comparator, no side effects, Stream pipeline
        List<Sale> sorted = SERVICE.topSales(sales, 0, 4);
        check("15 Comparator sorts amount descending",
                sorted.get(0).amount() >= sorted.get(1).amount()
                        && sorted.get(1).amount() >= sorted.get(2).amount());
        List<Sale> tied = List.of(
                new Sale("T1", "Petrova", "Moscow", 70000),
                new Sale("T2", "Ivanov", "Moscow", 70000));
        List<Sale> tieResult = SERVICE.topSales(tied, 0, 2);
        check("16 thenComparing sorts equal amounts by manager",
                tieResult.get(0).manager().equals("Ivanov"));
        check("17 topSales has no external side effects",
                sales.size() == 4 && sales.get(0).amount() == 150000);
        check("18 Stream filter-sorted-limit-collect returns new list",
                !top.isEmpty() && top != sales && top.size() == 3);

        // Variant 16A: baseline threshold 50,000; both edge and exclusion.
        check("19 Variant 16A includes amount exactly 50,000",
                SERVICE.topSales(List.of(
                        new Sale("B", "Boundary", "R", 50000)), 50000, 5).size() == 1);
        check("20 Variant 16A excludes amount below 50,000",
                SERVICE.topSales(List.of(
                        new Sale("B", "Below", "R", 49999)), 50000, 5).isEmpty());

        // Variant 16B: regional top-N.
        List<Sale> regional = List.of(
                new Sale("R1", "A", "North", 100),
                new Sale("R2", "B", "North", 300),
                new Sale("R3", "C", "North", 200),
                new Sale("R4", "D", "South", 900));
        List<Sale> northTop = SERVICE.topSalesByRegion(regional, "North", 2);
        check("21 Variant 16B returns regional top-N descending",
                northTop.size() == 2 && northTop.get(0).id().equals("R2")
                        && northTop.get(1).id().equals("R3"));
        check("22 Variant 16B missing region returns empty list",
                SERVICE.topSalesByRegion(regional, "West", 3).isEmpty());
    }

    private static void runDataDriven(Path path) {
        System.out.println("--- DATA-DRIVEN: " + path + " ---");
        try {
            List<Sale> sales = new ArrayList<>();
            List<String[]> rows = new ArrayList<>();
            try (BufferedReader reader = Files.newBufferedReader(path)) {
                String header = reader.readLine();
                if (!"id;manager;region;amount;expected".equals(header)) {
                    throw new IOException("Ожидается заголовок id;manager;region;amount;expected");
                }
                String line;
                int lineNumber = 1;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    if (line.isBlank() || line.startsWith("#")) {
                        continue;
                    }
                    String[] fields = line.split(";", -1);
                    if (fields.length != 5) {
                        throw new IOException("Неверное число полей в строке " + lineNumber);
                    }
                    for (String field : fields) {
                        if (!field.equals(field.trim())) {
                            throw new IOException("Окружающие пробелы в строке " + lineNumber);
                        }
                    }
                    Sale sale = new Sale(fields[0], fields[1], fields[2],
                            Double.parseDouble(fields[3]));
                    if (sale.amount() <= 0) {
                        throw new IOException("Сумма должна быть > 0, строка " + lineNumber);
                    }
                    sales.add(sale);
                    rows.add(new String[]{sale.id(), sale.region(), fields[4]});
                }
            }

            for (String[] row : rows) {
                Set<String> actualTopIds = SERVICE.topSalesByRegion(sales, row[1], 2)
                        .stream().map(Sale::id).collect(Collectors.toSet());
                boolean actualTop = actualTopIds.contains(row[0]);
                boolean expectedTop;
                if ("TOP2".equals(row[2])) {
                    expectedTop = true;
                } else if ("OUT".equals(row[2])) {
                    expectedTop = false;
                } else {
                    System.out.println("FAIL data/" + row[0] + ": unknown expected=" + row[2]);
                    failed++;
                    continue;
                }
                check("data/" + row[0] + " region=" + row[1] + " expected=" + row[2],
                        actualTop == expectedTop);
            }
            System.out.println("DATA loaded sales: " + sales.size());
            System.out.println("DATA top-2 Moscow: "
                    + SERVICE.topSalesByRegion(sales, "Moscow", 2));
            System.out.println("DATA totals by manager: " + SERVICE.totalsByManager(sales));
        } catch (IOException | NumberFormatException ex) {
            check("data/sample.csv readable and valid: " + ex.getMessage(), false);
        }
    }

    private static void interactive() {
        Scanner scanner = new Scanner(System.in);
        List<Sale> entered = new ArrayList<>();
        System.out.println("Введите продажи по одной строке: id;manager;region;amount");
        System.out.println("Для завершения введите exit или пустую строку.");
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine();
            if (line.isBlank() || line.equalsIgnoreCase("exit")) {
                break;
            }
            String[] fields = line.split(";", -1);
            if (fields.length != 4) {
                System.out.println("Ошибка: нужно 4 поля через ;");
                continue;
            }
            try {
                Sale sale = new Sale(fields[0], fields[1], fields[2],
                        Double.parseDouble(fields[3]));
                if (sale.id().isBlank() || sale.manager().isBlank()
                        || sale.region().isBlank() || sale.amount() <= 0) {
                    System.out.println("Ошибка: поля должны быть заполнены, amount > 0");
                    continue;
                }
                entered.add(sale);
                System.out.println("Продажа добавлена: " + sale);
            } catch (NumberFormatException ex) {
                System.out.println("Ошибка: amount должен быть числом");
            }
        }
        System.out.println("Всего введено продаж: " + entered.size());
        System.out.println("Топ продаж от 50000: " + SERVICE.topSales(entered, 50000, 5));
        System.out.println("Максимальная продажа: " + SERVICE.maxSale(entered));
        System.out.println("Суммы по менеджерам: " + SERVICE.totalsByManager(entered));
        System.out.print("Регион для среднего и топа: ");
        String region = scanner.nextLine();
        System.out.println("Средняя сумма региона: "
                + SERVICE.averageByRegion(entered, region));
        System.out.println("Топ-3 региона: "
                + SERVICE.topSalesByRegion(entered, region, 3));
    }
}
