package ru.edu.pr11;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SelfCheck {
    private static int passed;
    private static int failed;
    private static final BonusCalculator calc = new BonusCalculator();

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }

    private static boolean close(double a, double b) { return Math.abs(a - b) < 0.01; }

    private static void rejects(EmployeePerformance p) {
        try { calc.calculate(p); }
        catch (IllegalArgumentException ex) { return; }
        throw new AssertionError("Expected IllegalArgumentException");
    }

    public static void main(String[] args) throws Exception {
        // 18 базовых проверок
        check("01 record accessors", new EmployeePerformance(1,2,3,4).salary() == 1);
        check("02 basic calculation", close(calc.calculate(new EmployeePerformance(100000,70,4,2)),5000));
        check("03 KPI 79.99", close(calc.calculate(new EmployeePerformance(100000,79.99,4,2)),5000));
        check("04 KPI 80.00", close(calc.calculate(new EmployeePerformance(100000,80,4,2)),15000));
        check("05 KPI 100", close(calc.calculate(new EmployeePerformance(100000,100,4,2)),15000));
        check("06 rating bonus", close(calc.calculate(new EmployeePerformance(100000,70,5,2)),10000));
        check("07 seniority bonus", close(calc.calculate(new EmployeePerformance(100000,70,4,6)),7000));
        check("08 all base additions", close(calc.calculate(new EmployeePerformance(100000,80,5,6)),22000));
        check("09 zero salary", close(calc.calculate(new EmployeePerformance(0,80,5,6)),0));
        check("10 negative salary rejected", rejectsSafely(new EmployeePerformance(-1,80,4,2)));
        check("11 negative KPI rejected", rejectsSafely(new EmployeePerformance(1,-1,4,2)));
        check("12 KPI above 100 rejected", rejectsSafely(new EmployeePerformance(1,100.01,4,2)));
        check("13 rating zero rejected", rejectsSafely(new EmployeePerformance(1,80,0,2)));
        check("14 rating six rejected", rejectsSafely(new EmployeePerformance(1,80,6,2)));
        check("15 negative years rejected", rejectsSafely(new EmployeePerformance(1,80,4,-1)));
        check("16 years boundary 5", close(calc.calculate(new EmployeePerformance(100000,70,4,5)),5000));
        check("17 years boundary 6", close(calc.calculate(new EmployeePerformance(100000,70,4,6)),7000));
        check("18 cap boundary base", close(calc.calculate(new EmployeePerformance(100000,80,5,6)),22000));

        // Вариант 16, часть А: ограничение максимальной премии 50 000 (2 проверки)
        check("19 variant cap applies", close(calc.calculate(new EmployeePerformance(1_000_000,80,5,6)),50000));
        check("20 variant below cap unchanged", close(calc.calculate(new EmployeePerformance(100000,80,5,6)),22000));

        // Вариант 16, часть Б: композиция коэффициентов (2 проверки)
        check("21 composition method check", compositionIsCorrect());
        check("22 composition combined coefficients", close(calc.calculate(new EmployeePerformance(100000,80,5,6)),22000));

        System.out.printf("ИТОГО: %d PASS, %d FAIL%n", passed, failed);
        if (failed > 0) System.exit(1);

        if (args.length > 0 && !args[0].equals("--interactive")) {
            runCsv(Path.of(args[0]));
        } else if (args.length > 0) {
            System.out.print("Введите путь к CSV: ");
            try (var in = new java.util.Scanner(System.in)) { runCsv(Path.of(in.nextLine())); }
        } else {
            Path defaultCsv = Path.of("data/sample.csv");
            if (Files.exists(defaultCsv)) runCsv(defaultCsv);
        }
    }


    private static boolean compositionIsCorrect() {
        return close(calc.calculate(new EmployeePerformance(100_000,79.99,4,2)),5_000)
                && close(calc.calculate(new EmployeePerformance(100_000,80,4,2)),15_000)
                && close(calc.calculate(new EmployeePerformance(100_000,79.99,5,2)),10_000)
                && close(calc.calculate(new EmployeePerformance(100_000,79.99,4,6)),7_000)
                && close(calc.calculate(new EmployeePerformance(100_000,80,5,6)),22_000);
    }

    private static boolean rejectsSafely(EmployeePerformance p) {
        try { calc.calculate(p); return false; }
        catch (IllegalArgumentException ex) { return true; }
    }

    private static void runCsv(Path path) throws IOException {
        System.out.println("CSV: " + path);
        List<String> lines = Files.readAllLines(path);
        for (int i=1; i<lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] f = line.split(";", -1);
            try {
                if (f.length != 4) throw new IllegalArgumentException("Ожидается 4 поля");
                var p = new EmployeePerformance(Double.parseDouble(f[0]), Double.parseDouble(f[1]),
                        Integer.parseInt(f[2]), Integer.parseInt(f[3]));
                System.out.printf("строка %d: премия %.2f%n", i+1, calc.calculate(p));
            } catch (RuntimeException ex) {
                System.out.printf("строка %d: отклонена (%s)%n", i+1, ex.getMessage());
            }
        }
    }
}
