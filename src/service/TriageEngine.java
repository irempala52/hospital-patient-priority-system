package service;

import ds.HashST;
import edu.princeton.cs.algs4.MaxPQ;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Patient;
import model.TriageComparator;
import model.TriageStatus;

public class TriageEngine {
    private final Comparator<Patient> comparator = new TriageComparator();
    private final MinPQ<Patient> libraryMinPQ = new MinPQ<>(comparator);
    private final Queue<Patient> fifoQueue = new Queue<>();
    private final HashST<String, Patient> patientsById = new HashST<>();
    private final List<Patient> treatedHistory = new ArrayList<>();
    private long currentTime = 0L;

    public void admit(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        if (patientsById.contains(patient.getId())) {
            throw new IllegalArgumentException("Duplicate patient ID: " + patient.getId());
        }
        patientsById.put(patient.getId(), patient);
        libraryMinPQ.insert(patient);
        fifoQueue.enqueue(patient);
        currentTime = Math.max(currentTime, patient.getArrivalTime());
    }

    public int waitingCount() {
        return libraryMinPQ.size();
    }

    public Patient peekNext() {
        if (libraryMinPQ.isEmpty()) {
            return null;
        }
        return libraryMinPQ.min();
    }

    public Patient callNext(long serviceDuration) {
        if (libraryMinPQ.isEmpty()) {
            return null;
        }
        Patient next = libraryMinPQ.delMin();
        currentTime = Math.max(currentTime, next.getArrivalTime());
        next.markTreated(currentTime);
        treatedHistory.add(next);
        currentTime += Math.max(1L, serviceDuration);
        return next;
    }

    public boolean updateUrgency(String patientId, int newUrgency) {
        Patient target = patientsById.get(patientId);
        if (target == null || target.getStatus() == TriageStatus.TREATED) {
            return false;
        }
        target.setUrgency(newUrgency);
        rebuildMinPQ();
        return true;
    }

    public Patient findById(String patientId) {
        return patientsById.get(patientId);
    }

    public List<Patient> getWaitingSnapshot() {
        List<Patient> copy = new ArrayList<>();
        for (Patient p : libraryMinPQ) {
            copy.add(p);
        }
        copy.sort(comparator);
        return copy;
    }

    public List<Patient> getTreatedHistory() {
        return new ArrayList<>(treatedHistory);
    }

    public ShiftReport simulateShift(List<Patient> dataset, boolean usePriority, long serviceDuration) {
        long start = System.nanoTime();
        List<Patient> treated = new ArrayList<>();
        long simTime = 0L;

        if (usePriority) {
            MinPQ<Patient> pq = new MinPQ<>(comparator);
            for (Patient p : dataset) {
                Patient clone = clonePatient(p);
                pq.insert(clone);
            }
            while (!pq.isEmpty()) {
                Patient p = pq.delMin();
                simTime = Math.max(simTime, p.getArrivalTime());
                p.markTreated(simTime);
                treated.add(p);
                simTime += serviceDuration;
            }
        } else {
            Queue<Patient> q = new Queue<>();
            for (Patient p : dataset) {
                q.enqueue(clonePatient(p));
            }
            while (!q.isEmpty()) {
                Patient p = q.dequeue();
                simTime = Math.max(simTime, p.getArrivalTime());
                p.markTreated(simTime);
                treated.add(p);
                simTime += serviceDuration;
            }
        }

        long elapsed = System.nanoTime() - start;
        return buildReport(usePriority ? "MinPQ (Priority)" : "FIFO Queue", treated, elapsed);
    }

    private ShiftReport buildReport(String policyName, List<Patient> treated, long elapsedNanos) {
        double[] sumWait = new double[6];
        int[] counts = new int[6];
        long[] maxWait = new long[6];
        MaxPQ<Patient> waitHeap = new MaxPQ<>((a, b) -> Long.compare(
                a.getWaitingTime(a.getTreatmentTime()),
                b.getWaitingTime(b.getTreatmentTime())));

        for (Patient p : treated) {
            int u = p.getUrgency();
            long wait = p.getWaitingTime(p.getTreatmentTime());
            sumWait[u] += wait;
            counts[u]++;
            if (wait > maxWait[u]) {
                maxWait[u] = wait;
            }
            waitHeap.insert(p);
        }

        double[] avgWait = new double[6];
        for (int u = 1; u <= 5; u++) {
            avgWait[u] = counts[u] == 0 ? 0.0 : sumWait[u] / counts[u];
        }

        List<Patient> topWaits = new ArrayList<>();
        int limit = Math.min(5, waitHeap.size());
        for (int i = 0; i < limit; i++) {
            topWaits.add(waitHeap.delMax());
        }

        return new ShiftReport(policyName, treated.size(), avgWait, maxWait, topWaits, elapsedNanos);
    }

    private void rebuildMinPQ() {
        List<Patient> remaining = new ArrayList<>();
        while (!libraryMinPQ.isEmpty()) {
            remaining.add(libraryMinPQ.delMin());
        }
        for (Patient p : remaining) {
            libraryMinPQ.insert(p);
        }
    }

    private Patient clonePatient(Patient src) {
        return new Patient(src.getId(), src.getName(), src.getUrgency(), src.getArrivalTime());
    }
}