package ru.edu.pr13;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Потокобезопасный агрегат результатов двух каналов. */
public class BatchResult {
    private final AtomicInteger success = new AtomicInteger();
    private final AtomicInteger bigFileCount = new AtomicInteger();
    private final ConcurrentMap<String, String> errors = new ConcurrentHashMap<>();

    public void registerSuccess() { success.incrementAndGet(); }
    public void registerError(String id, String msg) {
        errors.put(id == null ? "<null>" : id, msg == null ? "Unknown error" : msg);
    }
    public int successCount() { return success.get(); }
    public ConcurrentMap<String, String> errors() { return errors; }

    /** Вызывается координатором при сборе Future большого канала. */
    public void registerBigFile() { bigFileCount.incrementAndGet(); }
    public int bigFileCount() { return bigFileCount.get(); }

    /** Часть Б варианта 16: число документов, обработанных отдельным большим каналом. */
    public int addBigFileCount(BatchResult r) {
        if (r == null) throw new IllegalArgumentException("BatchResult must not be null");
        return r.bigFileCount();
    }
}
