package ru.edu.pr08;

public class ClientValidator {
    public void validate(ClientRecord r, int lineNumber) {
        if (r.inn() == null || !r.inn().matches("\\d{10}|\\d{12}")) {
            throw new IllegalArgumentException("ИНН должен содержать 10 или 12 цифр");
        }
        if (r.name() == null || r.name().isEmpty()) {
            throw new IllegalArgumentException("наименование не должно быть пустым");
        }
        if (r.email() == null) {
            throw new IllegalArgumentException("email должен содержать один @");
        }
        int at = r.email().indexOf('@');
        if (at <= 0 || at != r.email().lastIndexOf('@') || at == r.email().length() - 1) {
            throw new IllegalArgumentException("email должен содержать один @ и непустые части");
        }
        if (r.manager() == null || r.manager().isEmpty()) {
            throw new IllegalArgumentException("ФИО менеджера не должно быть пустым");
        }
    }
}
