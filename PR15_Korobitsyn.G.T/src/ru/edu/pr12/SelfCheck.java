package ru.edu.pr12;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 18 базовых проверок и 4 проверки варианта 16.
 * Метод addMatrixCount(NotificationResult) анализирует один результат;
 * для набора результатов его значения суммируются.
 */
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

    /** Вариант 16, часть Б: 1 для успешной MATRIX-отправки, иначе 0. */
    public static int addMatrixCount(NotificationResult r) {
        return r != null && r.success() && r.details() != null
                && r.details().startsWith("MATRIX:") ? 1 : 0;
    }

    /** Подсчёт Matrix-результатов подготовленного набора. */
    public static int countMatrixResults(List<NotificationResult> results) {
        if (results == null) return 0;
        return results.stream().mapToInt(SelfCheck::addMatrixCount).sum();
    }

    private static boolean same(boolean a, boolean b) { return a == b; }

    public static void main(String[] args) throws Exception {
        ChannelFactory factory = new ChannelFactory();
        NotificationService service = new NotificationService(factory);

        // 18 базовых проверок
        NotificationRequest basic = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "Hello");
        check("01 request record/accessors", basic.type() == ChannelType.EMAIL
                && basic.recipient().equals("user@example.com") && basic.message().equals("Hello"));
        check("02 email supports valid address",
                new EmailChannel().supports(basic));
        check("03 email rejects address without @",
                !new EmailChannel().supports(new NotificationRequest(ChannelType.EMAIL, "user", "Hello")));
        check("04 email send succeeds",
                new EmailChannel().send(basic).success());
        check("05 SMS supports valid phone",
                new SmsChannel().supports(new NotificationRequest(ChannelType.SMS, "+79990000000", "Hello")));
        check("06 SMS rejects phone without plus",
                !new SmsChannel().supports(new NotificationRequest(ChannelType.SMS, "89990000000", "Hello")));
        check("07 SMS send succeeds",
                new SmsChannel().send(new NotificationRequest(ChannelType.SMS, "+79990000000", "Hello")).success());
        check("08 INTERNAL supports non-empty id",
                new InternalChannel().supports(new NotificationRequest(ChannelType.INTERNAL, "u-100", "Hello")));
        check("09 INTERNAL rejects empty id",
                !new InternalChannel().supports(new NotificationRequest(ChannelType.INTERNAL, "", "Hello")));
        check("10 factory creates EmailChannel",
                factory.get(ChannelType.EMAIL) instanceof EmailChannel);
        check("11 factory creates SmsChannel",
                factory.get(ChannelType.SMS) instanceof SmsChannel);
        check("12 factory creates InternalChannel",
                factory.get(ChannelType.INTERNAL) instanceof InternalChannel);
        check("13 service sends valid EMAIL",
                service.notify(basic).success());
        NotificationResult invalidSms = service.notify(
                new NotificationRequest(ChannelType.SMS, "89990000000", "Hello"));
        check("14 service rejects invalid SMS recipient",
                !invalidSms.success() && invalidSms.details().contains("invalid recipient"));
        check("15 service rejects empty INTERNAL recipient",
                !service.notify(new NotificationRequest(ChannelType.INTERNAL, "", "Hello")).success());
        check("16 service handles null type",
                !service.notify(new NotificationRequest(null, "user@example.com", "Hello")).success());
        check("17 service handles empty message",
                !service.notify(new NotificationRequest(ChannelType.EMAIL, "user@example.com", " ")).success());
        check("18 dependency injection uses provided factory",
                dependencyInjectionCheck());

        // Вариант 16, часть А: канал MATRIX и проверка префикса room ID.
        NotificationRequest matrixBang = new NotificationRequest(ChannelType.MATRIX, "!room:server.org", "Matrix hello");
        NotificationRequest matrixHash = new NotificationRequest(ChannelType.MATRIX, "#room:server.org", "Matrix hello");
        check("19 factory registers MATRIX and service sends !/# room IDs",
                factory.get(ChannelType.MATRIX) instanceof MatrixChannel
                        && service.notify(matrixBang).success()
                        && service.notify(matrixHash).success());
        check("20 MATRIX rejects empty or unprefixed room ID",
                !new MatrixChannel().supports(new NotificationRequest(ChannelType.MATRIX, "", "Hello"))
                        && !new MatrixChannel().supports(new NotificationRequest(ChannelType.MATRIX, "room", "Hello")));

        // Вариант 16, часть Б: подсчёт результатов MATRIX.
        NotificationResult matrixResult = service.notify(matrixBang);
        NotificationResult emailResult = service.notify(basic);
        check("21 addMatrixCount counts MATRIX result only",
                addMatrixCount(matrixResult) == 1 && addMatrixCount(emailResult) == 0);
        List<NotificationResult> prepared = List.of(
                matrixResult, emailResult,
                service.notify(matrixHash),
                new NotificationResult(false, "MATRIX: invalid room id"));
        check("22 prepared result set counts successful MATRIX sends",
                countMatrixResults(prepared) == 2);

        System.out.printf("ИТОГО: %d PASS, %d FAIL%n", passed, failed);
        if (failed > 0) System.exit(1);

        if (args.length > 0) {
            runCsv(Path.of(args[0]));
        } else {
            Path defaultCsv = Path.of("data/sample.csv");
            if (Files.exists(defaultCsv)) runCsv(defaultCsv);
        }
    }

    private static boolean dependencyInjectionCheck() {
        NotificationChannel fake = new NotificationChannel() {
            @Override public boolean supports(NotificationRequest r) { return true; }
            @Override public NotificationResult send(NotificationRequest r) {
                return new NotificationResult(true, "FAKE: injected channel");
            }
        };
        ChannelFactory fakeFactory = new ChannelFactory() {
            @Override public NotificationChannel get(ChannelType t) { return fake; }
        };
        NotificationService injectedService = new NotificationService(fakeFactory);
        NotificationResult result = injectedService.notify(
                new NotificationRequest(ChannelType.EMAIL, "anything", "Message"));
        return result.success() && result.details().contains("injected channel");
    }

    private static void runCsv(Path path) throws IOException {
        System.out.println("CSV: " + path);
        List<String> lines = Files.readAllLines(path);
        int success = 0, rejected = 0;
        NotificationService service = new NotificationService(new ChannelFactory());
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] fields = line.split(";", -1);
            try {
                if (fields.length != 3) throw new IllegalArgumentException("expected 3 fields");
                ChannelType type = ChannelType.valueOf(fields[0]);
                NotificationResult result = service.notify(
                        new NotificationRequest(type, fields[1], fields[2]));
                System.out.printf("строка %d: %s (%s)%n", i + 1,
                        result.success() ? "SUCCESS" : "REJECTED", result.details());
                if (result.success()) success++; else rejected++;
            } catch (RuntimeException ex) {
                System.out.printf("строка %d: REJECTED (%s)%n", i + 1, ex.getMessage());
                rejected++;
            }
        }
        System.out.printf("CSV итог: %d успешно, %d отклонено%n", success, rejected);
    }
}
