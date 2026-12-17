package ru.edu.pr13;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/** 18 базовых проверок и 4 проверки индивидуального варианта 16. */
public class SelfCheck {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }
    private static Document doc(String id, int size, String type) { return new Document(id, size, type); }

    public static void main(String[] args) throws Exception {
        DocumentProcessor processor = new DocumentProcessor();
        BatchProcessor batch = new BatchProcessor(processor);

        Document d = doc("D1", 120, "PDF");
        check("01 record accessors", d.id().equals("D1") && d.sizeKb() == 120 && d.type().equals("PDF"));
        check("02 checksum", processor.process(d).checksum() == (long) "D1".hashCode() * 31 + 120);
        boolean negative = false;
        try { processor.process(doc("NEG", -1, "TXT")); } catch (IllegalArgumentException e) { negative = true; }
        check("03 negative size rejected", negative);

        BatchResult aggregate = new BatchResult();
        aggregate.registerSuccess(); aggregate.registerSuccess(); aggregate.registerSuccess();
        check("04 register success", aggregate.successCount() == 3);
        aggregate.registerError("E1", "one"); aggregate.registerError("E2", "two");
        check("05 register errors", aggregate.errors().size() == 2);

        BatchResult concurrent = new BatchResult();
        int workers = 4, each = 250;
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < workers; i++) {
            Thread t = new Thread(() -> { try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                for (int j = 0; j < each; j++) concurrent.registerSuccess(); });
            threads.add(t); t.start();
        }
        start.countDown(); for (Thread t : threads) t.join();
        check("06 atomic success counter", concurrent.successCount() == workers * each);

        BatchResult lowPool = batch.processAll(List.of(doc("P0", 10, "TXT")), 0);
        check("07 pool size lower clamp", lowPool.successCount() == 1);
        BatchResult highPool = batch.processAll(List.of(doc("P8", 10, "TXT")), 20);
        check("08 pool size upper clamp", highPool.successCount() == 1);
        check("09 empty batch", batch.processAll(List.of(), 3).successCount() == 0);
        check("10 one document", batch.processAll(List.of(d), 2).successCount() == 1);
        check("11 four documents", batch.processAll(List.of(doc("A",1,"TXT"),doc("B",2,"TXT"),doc("C",3,"TXT"),doc("D",4,"TXT")), 2).successCount() == 4);
        BatchResult mixed = batch.processAll(List.of(doc("BAD",-1,"TXT"),doc("GOOD",4,"TXT")), 2);
        check("12 one task error isolated", mixed.errors().containsKey("BAD") && mixed.successCount() == 1);
        BatchResult lifecycle = batch.processAll(List.of(doc("SHUT",1,"TXT")), 2);
        check("13 executor lifecycle", lifecycle.successCount() == 1 && batch.executorsShutdown());
        BatchResult nullId = batch.processAll(java.util.Arrays.asList(doc(null, 1, "TXT")), 2);
        check("14 null id controlled error", nullId.errors().containsKey("<null>"));
        List<Document> hundred = new ArrayList<>(); for (int i=0;i<100;i++) hundred.add(doc("N"+i, i, "TXT"));
        check("15 one hundred concurrent documents", batch.processAll(hundred, 8).successCount() == 100);
        check("16 PDF type accepted", batch.processAll(List.of(doc("PDF",10,"PDF")), 1).successCount() == 1);
        check("17 UNKNOWN type accepted by base rule", batch.processAll(List.of(doc("UNK",10,"UNKNOWN")), 1).successCount() == 1);
        check("18 processor reusable", batch.processAll(List.of(doc("R1",1,"TXT")),2).successCount() == 1
                && batch.processAll(List.of(doc("R2",1,"TXT")),2).successCount() == 1);

        // Вариант 16, часть А: отдельный пул для документов строго больше 1000 КБ.
        BatchResult split = batch.processAll(List.of(doc("EDGE1000",1000,"PDF"), doc("BIG1001",1001,"PDF")), 2);
        check("V16-A1 boundary 1000/1001", split.successCount() == 2 && split.addBigFileCount(split) == 1);
        BatchResult emptyBig = batch.processAll(List.of(doc("SMALL",800,"DOCX")), 2);
        check("V16-A2 empty big channel", emptyBig.successCount() == 1 && emptyBig.addBigFileCount(emptyBig) == 0);
        // Вариант 16, часть Б: анализ агрегата возвращает количество успешных документов большого канала.
        BatchResult twoBig = batch.processAll(List.of(doc("S",800,"TXT"), doc("L1",1200,"PDF"), doc("L2",1500,"DOCX")), 3);
        check("V16-B1 big channel count", twoBig.addBigFileCount(twoBig) == 2);
        BatchResult failedBig = batch.processAll(List.of(doc(null,1201,"PDF"), doc("OKBIG",1300,"PDF")), 2);
        check("V16-B2 only successful big documents counted", failedBig.addBigFileCount(failedBig) == 1
                && failedBig.errors().containsKey("<null>"));

        System.out.println("RESULT: " + passed + " PASS, " + failed + " FAIL (" + (passed + failed) + " checks)");
        if (failed > 0) System.exit(1);
    }
}
