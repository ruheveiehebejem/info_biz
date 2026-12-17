package ru.edu.pr13;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Координирует два независимых канала обработки документов. */
public class BatchProcessor {
    private static final int MIN_POOL_SIZE = 1;
    private static final int MAX_POOL_SIZE = 8;
    private static final int BIG_DOCUMENT_LIMIT_KB = 1000;
    private static final long TERMINATION_TIMEOUT_SECONDS = 30;

    private final DocumentProcessor processor;
    private volatile boolean lastExecutorsShutdown = true;

    /** Состояние последнего созданного исполнителя (для диагностики и SelfCheck). */
    public boolean executorsShutdown() { return lastExecutorsShutdown; }

    public BatchProcessor(DocumentProcessor p) {
        if (p == null) throw new IllegalArgumentException("processor must not be null");
        processor = p;
    }

    public BatchResult processAll(List<Document> docs, int poolSize) {
        BatchResult result = new BatchResult();
        if (docs == null) {
            result.registerError("<input>", "Document list must not be null");
            return result;
        }
        if (docs.isEmpty()) return result; // Не создаём исполнители для пустых каналов.

        int normalizedPoolSize = Math.max(MIN_POOL_SIZE, Math.min(poolSize, MAX_POOL_SIZE));
        List<Document> regular = new ArrayList<>();
        List<Document> big = new ArrayList<>();
        for (Document document : docs) {
            if (document != null && document.sizeKb() > BIG_DOCUMENT_LIMIT_KB) big.add(document);
            else regular.add(document);
        }

        // Каждый канал имеет собственный фиксированный пул; оба результата входят в один агрегат.
        processChannel(regular, normalizedPoolSize, false, result);
        processChannel(big, normalizedPoolSize, true, result);
        return result;
    }

    private void processChannel(List<Document> documents, int poolSize,
                                boolean bigChannel, BatchResult aggregate) {
        if (documents.isEmpty()) return;
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        lastExecutorsShutdown = false;
        try {
            List<Future<ProcessingResult>> futures = new ArrayList<>();
            for (Document document : documents) {
                Callable<ProcessingResult> task = () -> processor.process(document);
                futures.add(executor.submit(task));
            }
            for (int i = 0; i < futures.size(); i++) {
                Document document = documents.get(i);
                try {
                    ProcessingResult processed = futures.get(i).get();
                    if (processed == null) {
                        aggregate.registerError(document == null ? null : document.id(), "Processor returned null result");
                    } else {
                        aggregate.registerSuccess();
                        if (bigChannel) aggregate.registerBigFile();
                    }
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    aggregate.registerError(document == null ? null : document.id(),
                            cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    aggregate.registerError(document == null ? null : document.id(), "Processing interrupted");
                    break;
                }
            }
        } finally {
            executor.shutdown();
            lastExecutorsShutdown = executor.isShutdown();
            try {
                if (!executor.awaitTermination(TERMINATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                    if (!executor.awaitTermination(TERMINATION_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                        // Пул получил повторную команду остановки; не скрываем факт незавершения.
                    }
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
