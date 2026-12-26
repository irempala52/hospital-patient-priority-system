package test;

import ds.CustomTriageMinHeap;
import io.DatasetGenerator;
import io.PatientCsvLoader;
import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import model.Patient;
import model.TriageComparator;
import model.TriageStatus;
import service.ShiftReport;
import service.TriageEngine;

public class TriageSystemTest {
    public static void main(String[] args) throws IOException {
        testCustomHeapOrderingAndResize();
        testCsvGenerationAndLoad();
        testEngineUrgencyUpdateAndSimulation();
        testEmptyHeapExceptions();
        testEqualUrgencyTieBreaker();
        System.out.println("ALL TESTS PASSED.");
    }

    private static void testCustomHeapOrderingAndResize() {
        CustomTriageMinHeap heap = new CustomTriageMinHeap(new TriageComparator());
        for (int i = 1; i <= 40; i++) {
            int urgency = (i % 5) + 1;
            long arrival = 100 - i;
            heap.insert(new Patient(String.format("T%03d", i), "P" + i, urgency, arrival));
        }
        Patient prev = null;
        TriageComparator cmp = new TriageComparator();
        int count = 0;
        while (!heap.isEmpty()) {
            Patient cur = heap.extractMin();
            if (prev != null && cmp.compare(prev, cur) > 0) {
                throw new AssertionError("Heap order violated.");
            }
            prev = cur;
            count++;
        }
        if (count != 40) {
            throw new AssertionError("Expected 40 extracted patients, got " + count);
        }
    }

    private static void testCsvGenerationAndLoad() throws IOException {
        String path = "data/test_patients_120.csv";
        DatasetGenerator.generateCsv(path, 120, 99L);
        List<Patient> loaded = PatientCsvLoader.loadFromCsv(path);
        if (loaded.size() != 120) {
            throw new AssertionError("Expected 120 patients, got " + loaded.size());
        }
    }

    private static void testEngineUrgencyUpdateAndSimulation() throws IOException {
        TriageEngine engine = new TriageEngine();
        engine.admit(new Patient("A1", "Ali", 4, 10));
        engine.admit(new Patient("A2", "Ayse", 2, 12));
        boolean updated = engine.updateUrgency("A1", 1);
        if (!updated) {
            throw new AssertionError("Urgency update failed.");
        }
        Patient first = engine.callNext(5);
        if (first == null || !first.getId().equals("A1") || first.getStatus() != TriageStatus.TREATED) {
            throw new AssertionError("Expected A1 to be called first and marked TREATED.");
        }

        List<Patient> dataset = PatientCsvLoader.loadFromCsv("data/test_patients_120.csv");
        ShiftReport pq = engine.simulateShift(dataset, true, 5L);
        ShiftReport fifo = engine.simulateShift(dataset, false, 5L);
        if (pq.totalTreated != 120 || fifo.totalTreated != 120) {
            throw new AssertionError("Simulation treated count mismatch.");
        }
    }

    private static void testEmptyHeapExceptions() {
        CustomTriageMinHeap heap = new CustomTriageMinHeap(new TriageComparator());
        boolean peekThrew = false;
        try {
            heap.peekMin();
        } catch (NoSuchElementException e) {
            peekThrew = true;
        }
        if (!peekThrew) {
            throw new AssertionError("Expected NoSuchElementException on empty peekMin.");
        }

        boolean extractThrew = false;
        try {
            heap.extractMin();
        } catch (NoSuchElementException e) {
            extractThrew = true;
        }
        if (!extractThrew) {
            throw new AssertionError("Expected NoSuchElementException on empty extractMin.");
        }
    }

    private static void testEqualUrgencyTieBreaker() {
        CustomTriageMinHeap heap = new CustomTriageMinHeap(new TriageComparator());
        heap.insert(new Patient("L1", "Late", 2, 50));
        heap.insert(new Patient("E1", "Early", 2, 10));
        heap.insert(new Patient("M1", "Mid", 2, 30));

        if (!heap.extractMin().getId().equals("E1")) {
            throw new AssertionError("Expected earliest arrival E1 first.");
        }
        if (!heap.extractMin().getId().equals("M1")) {
            throw new AssertionError("Expected M1 second.");
        }
        if (!heap.extractMin().getId().equals("L1")) {
            throw new AssertionError("Expected L1 last.");
        }
    }
}