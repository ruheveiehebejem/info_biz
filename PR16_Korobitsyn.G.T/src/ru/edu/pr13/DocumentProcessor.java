package ru.edu.pr13;

/** Вычисляет контрольную сумму; не управляет потоками и агрегатами. */
public class DocumentProcessor {
    public ProcessingResult process(Document d) {
        if (d == null) throw new IllegalArgumentException("document is null");
        if (d.id() == null || d.id().isBlank())
            throw new IllegalArgumentException("id must not be null or blank");
        if (d.sizeKb() < 0) throw new IllegalArgumentException("sizeKb must be non-negative");
        long checksum = (long) d.id().hashCode() * 31 + d.sizeKb();
        return new ProcessingResult(d.id(), checksum);
    }
}
