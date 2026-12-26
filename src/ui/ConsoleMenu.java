package ui;

import io.DatasetGenerator;
import io.PatientCsvLoader;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import model.Patient;
import service.ShiftReport;
import service.TriageEngine;

public class ConsoleMenu {
    private static final String DEFAULT_CSV = "data/patients_1000.csv";
    private final TriageEngine engine = new TriageEngine();
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> admitPatientInteractive();
                case "2" -> callNextPatientInteractive();
                case "3" -> updateUrgencyInteractive();
                case "4" -> searchPatientInteractive();
                case "5" -> showWaitingQueue();
                case "6" -> generateAndLoadCsvInteractive();
                case "7" -> runComparisonInteractive();
                case "0" -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Hospital Patient Priority Management System ===");
        System.out.println("1. Admit new patient");
        System.out.println("2. Call next highest-priority patient");
        System.out.println("3. Update patient urgency");
        System.out.println("4. Search patient by ID");
        System.out.println("5. Show waiting queue");
        System.out.println("6. Generate & load CSV dataset");
        System.out.println("7. Compare MinPQ vs FIFO Queue");
        System.out.println("0. Exit");
        System.out.print("Select: ");
    }

    private void admitPatientInteractive() {
        try {
            System.out.print("ID: ");
            String id = scanner.nextLine().trim();
            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Urgency (1-5, 1=Critical): ");
            int urgency = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Arrival time: ");
            long arrival = Long.parseLong(scanner.nextLine().trim());
            Patient p = new Patient(id, name, urgency, arrival);
            engine.admit(p);
            System.out.println("Admitted: " + p);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void callNextPatientInteractive() {
        System.out.print("Service duration (default 5): ");
        String raw = scanner.nextLine().trim();
        long duration = raw.isEmpty() ? 5L : Long.parseLong(raw);
        Patient next = engine.callNext(duration);
        if (next == null) {
            System.out.println("No waiting patients.");
        } else {
            System.out.println("Treating: " + next + " at t=" + next.getTreatmentTime());
        }
    }

    private void updateUrgencyInteractive() {
        System.out.print("Patient ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("New urgency (1-5): ");
        int urgency = Integer.parseInt(scanner.nextLine().trim());
        boolean ok = engine.updateUrgency(id, urgency);
        System.out.println(ok ? "Urgency updated." : "Patient not found or already treated.");
    }

    private void searchPatientInteractive() {
        System.out.print("Patient ID: ");
        String id = scanner.nextLine().trim();
        Patient p = engine.findById(id);
        System.out.println(p == null ? "Not found." : p);
    }

    private void showWaitingQueue() {
        List<Patient> list = engine.getWaitingSnapshot();
        if (list.isEmpty()) {
            System.out.println("Waiting queue is empty.");
            return;
        }
        for (Patient p : list) {
            System.out.println(p);
        }
    }

    private void generateAndLoadCsvInteractive() {
        try {
            System.out.print("File path (default " + DEFAULT_CSV + "): ");
            String path = scanner.nextLine().trim();
            if (path.isEmpty()) {
                path = DEFAULT_CSV;
            }
            System.out.print("Patient count (default 1000): ");
            String rawCount = scanner.nextLine().trim();
            int count = rawCount.isEmpty() ? 1000 : Integer.parseInt(rawCount);
            DatasetGenerator.generateCsv(path, count, 42L);
            List<Patient> patients = PatientCsvLoader.loadFromCsv(path);
            for (Patient p : patients) {
                engine.admit(p);
            }
            System.out.println("Loaded " + patients.size() + " patients from " + path);
        } catch (IOException | RuntimeException e) {
            System.out.println("IO/Data error: " + e.getMessage());
        }
    }

    private void runComparisonInteractive() {
        try {
            System.out.print("CSV path (default " + DEFAULT_CSV + "): ");
            String path = scanner.nextLine().trim();
            if (path.isEmpty()) {
                path = DEFAULT_CSV;
            }
            List<Patient> dataset = PatientCsvLoader.loadFromCsv(path);
            ShiftReport pqReport = engine.simulateShift(dataset, true, 5L);
            ShiftReport fifoReport = engine.simulateShift(dataset, false, 5L);
            printReport(pqReport);
            printReport(fifoReport);
        } catch (IOException | RuntimeException e) {
            System.out.println("Comparison failed: " + e.getMessage());
        }
    }

    private void printReport(ShiftReport report) {
        System.out.println("\n--- " + report.policyName + " ---");
        System.out.printf("Treated: %d | Elapsed: %.3f ms%n",
                report.totalTreated, report.elapsedNanos / 1_000_000.0);
        for (int u = 1; u <= 5; u++) {
            System.out.printf("Urgency %d -> Avg Wait: %.2f | Max Wait: %d%n",
                    u, report.averageWaitByUrgency[u], report.maxWaitByUrgency[u]);
        }
    }
}
