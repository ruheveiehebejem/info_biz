package ru.edu.pr07;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SelfCheck {
    private static int passed;
    private static int failed;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    private static boolean close(double actual, double expected) {
        return Math.abs(actual - expected) < 0.000001;
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--interactive".equals(args[0])) {
            interactive();
            return;
        }

        runUnitChecks();
        runDataChecks(Path.of("data", "sample.csv"));
        System.out.println("RESULT: " + passed + " PASS, " + failed + " FAIL");
    }

    private static void runUnitChecks() {
        DeliveryPolicyFactory factory = new DeliveryPolicyFactory();
        DeliveryService service = new DeliveryService(factory);

        // 1–3. record и интерфейсный контракт
        DeliveryRequest valid = new DeliveryRequest(DeliveryType.STANDARD, 12, 4.5, 12000);
        check("01 DeliveryRequest record creation",
                valid.type() == DeliveryType.STANDARD
                        && close(valid.distanceKm(), 12)
                        && close(valid.weightKg(), 4.5)
                        && close(valid.orderAmount(), 12000));
        DeliveryRequest negativeDistance = new DeliveryRequest(DeliveryType.STANDARD, -1, 1, 0);
        check("02 record stores supplied negative distance",
                close(negativeDistance.distanceKm(), -1));
        check("03 three base policies implement DeliveryPolicy",
                new StandardCourierPolicy() instanceof DeliveryPolicy
                        && new ExpressPolicy() instanceof DeliveryPolicy
                        && new PickupPolicy() instanceof DeliveryPolicy);

        // 4–6. Standard
        StandardCourierPolicy standard = new StandardCourierPolicy();
        check("04 Standard supports weight 15",
                standard.supports(new DeliveryRequest(DeliveryType.STANDARD, 12, 15, 1000)));
        check("05 Standard rejects weight 25",
                !standard.supports(new DeliveryRequest(DeliveryType.STANDARD, 12, 25, 1000)));
        check("06 Standard cost formula and minimum",
                close(standard.calculateCost(new DeliveryRequest(DeliveryType.STANDARD, 12, 4, 0)), 600)
                        && close(standard.calculateCost(new DeliveryRequest(DeliveryType.STANDARD, 5, 4, 0)), 500));

        // 7–9. Express
        ExpressPolicy express = new ExpressPolicy();
        check("07 Express supports weight 5",
                express.supports(new DeliveryRequest(DeliveryType.EXPRESS, 5, 5, 4000)));
        check("08 Express rejects weight 15",
                !express.supports(new DeliveryRequest(DeliveryType.EXPRESS, 5, 15, 4000)));
        check("09 Express cost formula",
                close(express.calculateCost(new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000)), 1040));

        // 10–11. Pickup
        PickupPolicy pickup = new PickupPolicy();
        check("10 Pickup supports request",
                pickup.supports(new DeliveryRequest(DeliveryType.PICKUP, 50, 30, 50000)));
        check("11 Pickup is free",
                close(pickup.calculateCost(new DeliveryRequest(DeliveryType.PICKUP, 50, 30, 50000)), 0));

        // 12–14. Factory
        check("12 Factory returns StandardCourierPolicy",
                factory.get(DeliveryType.STANDARD) instanceof StandardCourierPolicy);
        check("13 Factory returns ExpressPolicy",
                factory.get(DeliveryType.EXPRESS) instanceof ExpressPolicy);
        check("14 Factory returns PickupPolicy",
                factory.get(DeliveryType.PICKUP) instanceof PickupPolicy);

        // 15–18. Service / polymorphism / unsupported
        check("15 Service calculates STANDARD polymorphically",
                close(service.calculate(valid), 600));
        check("16 Service calculates EXPRESS polymorphically",
                close(service.calculate(new DeliveryRequest(DeliveryType.EXPRESS, 5, 1.2, 4000)), 1040));
        check("17 Service calculates PICKUP polymorphically",
                close(service.calculate(new DeliveryRequest(DeliveryType.PICKUP, 0, 10, 8000)), 0));
        boolean rejected = false;
        try {
            service.calculate(new DeliveryRequest(DeliveryType.STANDARD, 10, 25, 5000));
        } catch (IllegalArgumentException ex) {
            rejected = true;
        }
        check("18 Unsupported request throws IllegalArgumentException", rejected);

        // Variant 16, Part A: POSTAL type/policy
        PostalPolicy postal = new PostalPolicy();
        check("19 Variant 16A POSTAL supports weight 2",
                postal.supports(new DeliveryRequest(DeliveryType.POSTAL, 10, 2, 1000)));
        check("20 Variant 16A POSTAL rejects weight above 2",
                !postal.supports(new DeliveryRequest(DeliveryType.POSTAL, 10, 2.1, 1000)));

        // Variant 16, Part B: service helper
        check("21 Variant 16B addPostalCost calculates POSTAL",
                close(DeliveryService.addPostalCost(service,
                        new DeliveryRequest(DeliveryType.STANDARD, 10, 1.5, 1000)), 300));
        check("22 Variant 16B addPostalCost preserves distance formula",
                close(DeliveryService.addPostalCost(service,
                        new DeliveryRequest(DeliveryType.STANDARD, 20, 1.5, 1000)), 400));
    }

    private static void runDataChecks(Path file) {
        if (!Files.exists(file)) {
            System.out.println("FAIL data file not found: " + file);
            failed++;
            return;
        }
        try {
            List<String> lines = Files.readAllLines(file);
            int row = 0;
            for (String line : lines) {
                if (line.isBlank() || line.startsWith("#") || line.startsWith("type;")) {
                    continue;
                }
                row++;
                String[] parts = line.split(";", -1);
                try {
                    if (parts.length != 5) {
                        throw new IllegalArgumentException("expected 5 columns");
                    }
                    DeliveryType type = DeliveryType.valueOf(parts[0]);
                    double distance = Double.parseDouble(parts[1]);
                    double weight = Double.parseDouble(parts[2]);
                    double amount = Double.parseDouble(parts[3]);
                    String expected = parts[4];
                    DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
                    try {
                        double actual = service.calculate(
                                new DeliveryRequest(type, distance, weight, amount));
                        if (!expected.startsWith("OK:cost=")) {
                            throw new AssertionError("expected SKIP but calculation succeeded");
                        }
                        double expectedCost = Double.parseDouble(expected.substring("OK:cost=".length()));
                        check("data/" + row, close(actual, expectedCost));
                    } catch (IllegalArgumentException ex) {
                        if (expected.startsWith("SKIP:")) {
                            check("data/" + row, true);
                        } else {
                            check("data/" + row, false);
                        }
                    }
                } catch (Exception ex) {
                    check("data/" + row, false);
                }
            }
        } catch (IOException ex) {
            System.out.println("FAIL cannot read " + file + ": " + ex.getMessage());
            failed++;
        }
    }

    private static void interactive() {
        System.out.println("Введите: TYPE distanceKm weightKg orderAmount");
        System.out.println("Например: STANDARD 12 4.5 12000");
        System.out.println("Для завершения введите exit или пустую строку.");
        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            while (true) {
                System.out.print("> ");
                String line = reader.readLine();
                if (line == null || line.isBlank() || line.equalsIgnoreCase("exit")) {
                    break;
                }
                try {
                    String[] p = line.trim().split("\\s+");
                    if (p.length != 4) {
                        throw new IllegalArgumentException("Нужно 4 значения: TYPE distance weight order");
                    }
                    DeliveryRequest request = new DeliveryRequest(
                            DeliveryType.valueOf(p[0].toUpperCase()),
                            Double.parseDouble(p[1]),
                            Double.parseDouble(p[2]),
                            Double.parseDouble(p[3]));
                    System.out.println("Стоимость: " + service.calculate(request) + " руб.");
                } catch (Exception ex) {
                    System.out.println("Ошибка: " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.out.println("Ошибка ввода: " + ex.getMessage());
        }
    }
}
