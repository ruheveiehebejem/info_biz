package ru.edu.pr13;

/** Результат обработки одного документа. */
public record ProcessingResult(String documentId, long checksum) { }
