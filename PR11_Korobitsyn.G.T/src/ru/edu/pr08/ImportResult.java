package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

public class ImportResult {
    private int accepted;
    private int rejected;
    private final List<String> errors = new ArrayList<>();
    private final List<ClientRecord> clients = new ArrayList<>();

    public void addAccepted(ClientRecord client) {
        accepted++;
        clients.add(client);
    }

    public void addRejected(int lineNumber, String message) {
        rejected++;
        errors.add("строка " + lineNumber + ": " + message);
    }

    public void addError(String error) {
        errors.add(error);
    }

    public int accepted() { return accepted; }
    public int rejected() { return rejected; }
    public List<String> errors() { return List.copyOf(errors); }
    public List<ClientRecord> clients() { return List.copyOf(clients); }
}
