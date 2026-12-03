package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class ClientImporter {
    private final ClientParser parser = new ClientParser();
    private final ClientValidator validator = new ClientValidator();
    private final Set<String> importedInns = new HashSet<>();

    public ImportResult importFromFile(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("Файл не найден: " + path);
        }
        ImportResult result = new ImportResult();
        importedInns.clear();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String header = reader.readLine(); // R1: пропускаем заголовок
            if (header == null || !header.equals("inn;name;email;manager")) {
                throw new IOException("Некорректный заголовок CSV");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    ClientRecord client = parser.parse(line, lineNumber);
                    validator.validate(client, lineNumber);

                    // R8: дубликат ИНН отклоняется (базовое поведение).
                    if (importedInns.contains(client.inn())) {
                        throw new IllegalArgumentException("дубликат ИНН " + client.inn());
                    }
                    importedInns.add(client.inn());
                    result.addAccepted(client);
                } catch (IllegalArgumentException ex) {
                    result.addRejected(lineNumber, ex.getMessage());
                }
            }
        }
        return result;
    }
}
