package ru.edu.pr06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SelfCheck {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        if (args.length > 0 && "--interactive".equals(args[0])) {
            interactive();
            return;
        }
        runUnitChecks();
        runCsvChecks();
        System.out.println("RESULT: " + passed + " PASS, " + failed + " FAIL");
    }

    private static void check(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS " + name);
        } catch (Throwable e) {
            failed++;
            System.out.println("FAIL " + name + ": " + e.getMessage());
        }
    }

    private static void expectException(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable e) {
            if (type.isInstance(e)) return;
            throw new AssertionError("expected " + type.getSimpleName() + ", got " + e.getClass().getSimpleName());
        }
        throw new AssertionError("expected " + type.getSimpleName());
    }

    private static StockItem item(String code, Category category, int quantity) {
        return new StockItem(code, code, category, quantity);
    }

    private static Warehouse warehouseWithOneItem(int quantity) {
        Warehouse wh = new Warehouse();
        wh.addItem(item("NB-01", Category.COMPUTER, quantity));
        return wh;
    }

    private static void runUnitChecks() {
        check("01 StockItem constructor", () -> {
            StockItem x = item("NB-01", Category.COMPUTER, 12);
            if (x.getQuantity() != 12) throw new AssertionError();
        });
        check("02 StockItem quantity < 0", () -> expectException(IllegalArgumentException.class,
                () -> item("X", Category.COMPUTER, -1)));
        check("03 StockItem increase", () -> {
            StockItem x = item("X", Category.COMPUTER, 12); x.increase(5);
            if (x.getQuantity() != 17) throw new AssertionError();
        });
        check("04 StockItem increase q <= 0", () -> expectException(IllegalArgumentException.class,
                () -> item("X", Category.COMPUTER, 12).increase(0)));
        check("05 StockItem decrease", () -> {
            StockItem x = item("X", Category.COMPUTER, 12); x.decrease(5);
            if (x.getQuantity() != 7) throw new AssertionError();
        });
        check("06 StockItem decrease below zero", () -> expectException(IllegalArgumentException.class,
                () -> item("X", Category.COMPUTER, 12).decrease(13)));
        check("07 Warehouse addItem", () -> {
            Warehouse wh = warehouseWithOneItem(12);
            if (wh.itemsCount() != 1) throw new AssertionError();
        });
        check("08 Warehouse duplicate code", () -> expectException(IllegalArgumentException.class, () -> {
            Warehouse wh = warehouseWithOneItem(12); wh.addItem(item("NB-01", Category.DISPLAY, 1));
        }));
        check("09 Warehouse addItem null", () -> expectException(IllegalArgumentException.class,
                () -> new Warehouse().addItem(null)));
        check("10 Warehouse receive", () -> {
            Warehouse wh = warehouseWithOneItem(12); wh.receive("NB-01", 5);
            if (wh.findByCategory(Category.COMPUTER).get(0).getQuantity() != 17 || wh.movementsCount() != 1)
                throw new AssertionError();
        });
        check("11 Warehouse receive unknown code", () -> expectException(IllegalArgumentException.class,
                () -> new Warehouse().receive("XX-99", 5)));
        check("12 Warehouse issue", () -> {
            Warehouse wh = warehouseWithOneItem(12); wh.issue("NB-01", 3);
            if (wh.findByCategory(Category.COMPUTER).get(0).getQuantity() != 9 || wh.movementsCount() != 1)
                throw new AssertionError();
        });
        check("13 Warehouse issue exceeds stock", () -> expectException(IllegalArgumentException.class,
                () -> warehouseWithOneItem(12).issue("NB-01", 100)));
        check("14 Warehouse issue unknown code", () -> expectException(IllegalArgumentException.class,
                () -> new Warehouse().issue("XX-99", 3)));
        check("15 findByCategory matching", () -> {
            Warehouse wh = warehouseWithOneItem(12); wh.addItem(item("NB-02", Category.COMPUTER, 2));
            if (wh.findByCategory(Category.COMPUTER).size() != 2) throw new AssertionError();
        });
        check("16 findByCategory empty", () -> {
            if (!new Warehouse().findByCategory(Category.DISPLAY).isEmpty()) throw new AssertionError();
        });
        check("17 findByCategory returns copy", () -> {
            Warehouse wh = warehouseWithOneItem(12); List<StockItem> found = wh.findByCategory(Category.COMPUTER);
            found.clear(); if (wh.itemsCount() != 1) throw new AssertionError();
        });
        check("18 totalsByCategory", () -> {
            Warehouse wh = warehouseWithOneItem(12); wh.addItem(item("MN-01", Category.DISPLAY, 7));
            wh.addItem(item("KB-01", Category.PERIPHERAL, 20));
            Map<Category, Integer> totals = wh.totalsByCategory();
            if (totals.size() != 3 || totals.get(Category.COMPUTER) != 12 || totals.get(Category.DISPLAY) != 7
                    || totals.get(Category.PERIPHERAL) != 20) throw new AssertionError();
        });
        check("19 Variant A receive 500 is confirmed", () -> {
            Warehouse wh = warehouseWithOneItem(1); wh.receive("NB-01", 500);
            if (wh.findByCategory(Category.COMPUTER).get(0).getQuantity() != 501 || wh.movementsCount() != 1)
                throw new AssertionError();
        });
        check("20 Variant A receive > 500 is unconfirmed", () -> {
            Warehouse wh = warehouseWithOneItem(1); wh.receive("NB-01", 501);
            if (wh.findByCategory(Category.COMPUTER).get(0).getQuantity() != 1 || wh.movementsCount() != 1)
                throw new AssertionError();
        });
        check("21 Variant B finds unconfirmed movements", () -> {
            Warehouse wh = warehouseWithOneItem(1); wh.receive("NB-01", 500); wh.receive("NB-01", 501);
            List<StockMovement> result = wh.addUnconfirmedMovements(wh);
            if (result.size() != 1 || result.get(0).quantity() != 501 || result.get(0).confirmed())
                throw new AssertionError();
        });
        check("22 Variant B returns a copy", () -> {
            Warehouse wh = warehouseWithOneItem(1); wh.receive("NB-01", 501);
            List<StockMovement> result = wh.addUnconfirmedMovements(wh); result.clear();
            if (wh.addUnconfirmedMovements(wh).size() != 1) throw new AssertionError();
        });
    }

    private static void runCsvChecks() {
        Path csv = Path.of("data", "sample.csv");
        try {
            List<String> lines = Files.readAllLines(csv);
            Warehouse wh = new Warehouse();
            int row = 0;
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank() || line.startsWith("#")) continue;
                row++;
                String[] parts = line.split(";", -1);
                String expected = parts.length > 4 ? parts[4] : "";
                String actual;
                try {
                    if (parts.length < 4) throw new IllegalArgumentException("invalid row");
                    Category category;
                    try { category = Category.valueOf(parts[2]); }
                    catch (IllegalArgumentException e) { throw new IllegalArgumentException("category not found"); }
                    int quantity;
                    try { quantity = Integer.parseInt(parts[3]); }
                    catch (NumberFormatException e) { throw new IllegalArgumentException("quantity not a number"); }
                    StockItem stockItem = new StockItem(parts[0], parts[1], category, quantity);
                    wh.addItem(stockItem);
                    actual = "OK:qty=" + stockItem.getQuantity();
                } catch (IllegalArgumentException e) {
                    String reason = e.getMessage() == null ? "invalid data" : e.getMessage();
                    if (reason.contains("code already exists")) reason = "code already exists";
                    else if (reason.contains("quantity must be >= 0")) reason = "quantity < 0";
                    else if (reason.contains("category not found")) reason = "category not found";
                    actual = "SKIP:" + reason;
                }
                if (expected.equals(actual)) {
                    passed++;
                    System.out.println("PASS data/" + row);
                } else {
                    failed++;
                    System.out.println("FAIL data/" + row + ": expected " + expected + ", got " + actual);
                }
            }
        } catch (IOException e) {
            failed++;
            System.out.println("FAIL data: " + e.getMessage());
        }
    }

    private static void interactive() {
        Warehouse wh = new Warehouse();
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Commands: add <code> <name> <category> <qty>, receive <code> <qty>, issue <code> <qty>, find <category>, totals, exit");
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) break;
                String line = scanner.nextLine().trim();
                if (line.equals("exit")) break;
                String[] p = line.split("\\s+");
                try {
                    switch (p[0]) {
                        case "add" -> {
                            if (p.length != 5) throw new IllegalArgumentException("usage: add <code> <name> <category> <qty>");
                            wh.addItem(new StockItem(p[1], p[2], Category.valueOf(p[3]), Integer.parseInt(p[4])));
                            System.out.println("OK");
                        }
                        case "receive" -> { wh.receive(p[1], Integer.parseInt(p[2])); System.out.println("OK"); }
                        case "issue" -> { wh.issue(p[1], Integer.parseInt(p[2])); System.out.println("OK"); }
                        case "find" -> System.out.println(wh.findByCategory(Category.valueOf(p[1])));
                        case "totals" -> System.out.println(wh.totalsByCategory());
                        default -> System.out.println("Unknown command");
                    }
                } catch (RuntimeException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
            }
        }
    }
}
