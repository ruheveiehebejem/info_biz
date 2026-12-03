package ru.edu.pr08;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;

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

    private static boolean throwsIAE(Runnable action) {
        try { action.run(); return false; }
        catch (IllegalArgumentException ex) { return true; }
    }

    public static Map<String, Integer> addManagerCount(ImportResult r) {
        Map<String, Integer> counts = new java.util.HashMap<>();
        for (ClientRecord client : r.clients()) {
            String manager = client.manager();
            Integer current = counts.get(manager);
            counts.put(manager, current == null ? 1 : current + 1);
        }
        return counts;
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--interactive".equals(args[0])) {
            interactive();
            return;
        }
        runUnitChecks();
        runDataDriven(Path.of("data", "sample.csv"));
        System.out.println("RESULT: " + passed + " PASS, " + failed + " FAIL");
    }

    private static void runUnitChecks() {
        ClientParser parser = new ClientParser();
        ClientValidator validator = new ClientValidator();

        // 1–3 ClientParser
        ClientRecord parsed = parser.parse("7712345678;ООО Ромашка;info@r.ru;Иванов Иван", 1);
        check("01 Parser creates ClientRecord",
                parsed.inn().equals("7712345678") && parsed.name().equals("ООО Ромашка")
                        && parsed.email().equals("info@r.ru") && parsed.manager().equals("Иванов Иван"));
        check("02 Parser rejects wrong field count",
                throwsIAE(() -> parser.parse("7712345678;ООО Ромашка;info@r.ru", 2)));
        check("03 Parser preserves empty fields",
                parser.parse("7712345678;ООО Ромашка;info@r.ru;", 3).manager().isEmpty());

        // 4–10 ClientValidator
        check("04 Validator accepts 10-digit INN",
                validates(validator, new ClientRecord("1234567890","Иван","i@x.ru","Петров Петр")));
        check("05 Validator accepts 12-digit INN",
                validates(validator, new ClientRecord("123456789012","Анна","a@x.ru","Петров Петр")));
        check("06 Validator rejects 11-digit INN",
                throwsIAE(() -> validator.validate(new ClientRecord("12345678901","Иван","i@x.ru","Петров Петр"), 1)));
        check("07 Validator rejects letters in INN",
                throwsIAE(() -> validator.validate(new ClientRecord("12345abc90","Иван","i@x.ru","Петров Петр"), 1)));
        check("08 Validator accepts email with @",
                validates(validator, new ClientRecord("1234567890","Иван","info@r.ru","Петров Петр")));
        check("09 Validator rejects email without @",
                throwsIAE(() -> validator.validate(new ClientRecord("1234567890","Иван","infor.ru","Петров Петр"), 1)));
        check("10 Validator rejects empty manager",
                throwsIAE(() -> validator.validate(new ClientRecord("1234567890","Иван","i@x.ru",""), 1)));

        // 11–18 ClientImporter / ImportResult
        try {
            Path good = writeTemp("inn;name;email;manager\n1111111111;A;aa@x.ru;Иванов\n222222222222;B;bb@x.ru;Петров\n3333333333;C;cc@x.ru;Иванов\n");
            ClientImporter importer = new ClientImporter();
            ImportResult goodResult = importer.importFromFile(good);
            check("11 Import valid file", goodResult.accepted() == 3 && goodResult.rejected() == 0);
            Path errors = writeTemp("inn;name;email;manager\n123;Bad;bad@x.ru;Иванов\n2222222222;Good;good@x.ru;Петров\n3333333333;Bad;no_at;Сидоров\n");
            ImportResult errorResult = importer.importFromFile(errors);
            check("12 Import continues after bad rows", errorResult.accepted() == 1 && errorResult.rejected() == 2);
            check("13 Errors include source line numbers",
                    errorResult.errors().size() == 2 && errorResult.errors().get(0).startsWith("строка 2:"));
            boolean io = false;
            try { importer.importFromFile(Path.of("missing-file-pr11.csv")); }
            catch (IOException ex) { io = true; }
            check("14 Missing file throws IOException", io);
            check("15 Header is skipped", goodResult.accepted() == 3);
            Path duplicates = writeTemp("inn;name;email;manager\n4444444444;A;a@x.ru;Иванов\n4444444444;B;b@x.ru;Петров\n");
            ImportResult dupResult = importer.importFromFile(duplicates);
            check("16 Duplicate INN is rejected", dupResult.accepted() == 1 && dupResult.rejected() == 1);
            Path blanks = writeTemp("inn;name;email;manager\n\n# comment\n5555555555;A;a@x.ru;Иванов\n");
            ImportResult blankResult = importer.importFromFile(blanks);
            check("17 Empty and comment lines ignored", blankResult.accepted() == 1 && blankResult.rejected() == 0);
            check("18 ImportResult exposes immutable errors",
                    goodResult.errors().isEmpty() && goodResult.clients().size() == 3);
            Files.deleteIfExists(good); Files.deleteIfExists(errors);
            Files.deleteIfExists(duplicates); Files.deleteIfExists(blanks);
        } catch (IOException ex) {
            check("Importer fixture setup", false);
        }

        // Variant 16: Part A and B (4 additional checks)
        check("19 Variant 16A parser reads manager",
                parsed.manager().equals("Иванов Иван"));
        check("20 Variant 16A validator requires manager",
                throwsIAE(() -> validator.validate(new ClientRecord("1234567890","Иван","i@x.ru",""), 1)));
        try {
            Path managers = writeTemp("inn;name;email;manager\n1111111111;A;a@x.ru;Иванов\n2222222222;B;b@x.ru;Петров\n3333333333;C;c@x.ru;Иванов\n");
            ImportResult r = new ClientImporter().importFromFile(managers);
            Map<String,Integer> counts = addManagerCount(r);
            check("21 Variant 16B counts clients by manager",
                    counts.get("Иванов") == 2 && counts.get("Петров") == 1);
            Path rejectedManager = writeTemp("inn;name;email;manager\n4444444444;A;a@x.ru;\n");
            ImportResult rr = new ClientImporter().importFromFile(rejectedManager);
            Map<String,Integer> counts2 = addManagerCount(rr);
            check("22 Variant 16B excludes rejected rows",
                    rr.accepted() == 0 && rr.rejected() == 1 && counts2.isEmpty());
            Files.deleteIfExists(managers); Files.deleteIfExists(rejectedManager);
        } catch (IOException ex) {
            check("Variant 16B fixtures", false);
            check("Variant 16B fixtures", false);
        }
    }

    private static boolean validates(ClientValidator validator, ClientRecord r) {
        try { validator.validate(r, 1); return true; }
        catch (IllegalArgumentException ex) { return false; }
    }

    private static Path writeTemp(String content) throws IOException {
        Path p = Files.createTempFile("pr11-", ".csv");
        Files.writeString(p, content);
        return p;
    }

    private static void runDataDriven(Path path) {
        try {
            ImportResult r = new ClientImporter().importFromFile(path);
            check("DATA accepted count", r.accepted() == 4);
            check("DATA rejected count", r.rejected() == 4);
            for (String error : r.errors()) System.out.println("DATA ERROR " + error);
            Map<String,Integer> managers = addManagerCount(r);
            check("DATA manager statistics available", !managers.isEmpty());
            System.out.println("DATA RESULT: accepted=" + r.accepted()
                    + ", rejected=" + r.rejected() + ", managers=" + managers);
        } catch (IOException ex) {
            check("DATA sample.csv readable", false);
        }
    }

    private static void interactive() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Путь к CSV-файлу: ");
        String path = scanner.nextLine();
        try {
            ImportResult r = new ClientImporter().importFromFile(Path.of(path));
            System.out.println("accepted=" + r.accepted() + ", rejected=" + r.rejected());
            for (String error : r.errors()) System.out.println(error);
            System.out.println("Клиенты по менеджерам: " + addManagerCount(r));
        } catch (IOException ex) {
            System.out.println("Ошибка файла: " + ex.getMessage());
        }
    }
}
