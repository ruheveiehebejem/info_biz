package ru.edu.pr08;

public class ClientParser {
    public ClientRecord parse(String line, int lineNumber) {
        if (line == null || line.isEmpty()) {
            throw new IllegalArgumentException("строка " + lineNumber + ": пустая строка");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("ожидается 4 поля, получено " + parts.length);
        }
        for (int i = 0; i < parts.length; i++) {
            if (!parts[i].equals(parts[i].trim())) {
                throw new IllegalArgumentException("поле содержит окружающие пробелы");
            }
        }
        return new ClientRecord(parts[0], parts[1], parts[2], parts[3]);
    }
}
