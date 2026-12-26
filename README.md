# Hospital Patient Priority Management System

Individual Term Project for **Data Structures (2026/2027)** — **Project 5: Hospital Patient Priority Management System**.

- **Student Name:** `Irem Pala`
- **Student ID:** `1010121`
- **Language:** Java
- **Required Library:** Princeton Algorithms, 4th Edition (`algs4`)
- **GitHub Repository:** [https://github.com/irempala52/hospital-patient-priority-system](https://github.com/irempala52/hospital-patient-priority-system)

## Project Structure (12 Classes)

- `ds`
  - `CustomTriageMinHeap.java` — Independent 1-indexed binary min-heap implementation with dynamic resizing and shrinking.
  - `HashST.java` — Symbol table wrapper backed by `java.util.HashMap` for fast lookup by patient ID.
- `io`
  - `DatasetGenerator.java` — Deterministic CSV generator for simulated patient datasets.
  - `PatientCsvLoader.java` — CSV parser and validator loading `Patient` records.
- `model`
  - `Patient.java` — Patient entity (`id`, `name`, `urgency` 1–5, `arrivalTime`, `status`, `treatmentTime`).
  - `TriageComparator.java` — `Comparator<Patient>` ordering by urgency (1 = most critical), arrival time, then ID.
  - `TriageStatus.java` — Enum (`WAITING`, `TREATED`).
- `service`
  - `ShiftReport.java` — Immutable report container for treated counts, per-urgency average/max wait times, longest waits, and elapsed time.
  - `TriageEngine.java` — Core triage engine using `algs4` `MinPQ`, `MaxPQ`, `Queue`, and `HashST`.
- `test`
  - `TriageSystemTest.java` — Automated test suite verifying heap ordering/resize, CSV generation/loading, urgency updates, empty-heap exceptions, tie-breaking, and shift simulations.
- `ui`
  - `ConsoleMenu.java` — Interactive CLI menu (options `1`–`7` and `0`).
  - `Main.java` — Application entry point.

## Datasets

- Simulated CSV datasets are generated in `data/` (for example `data/patients_1000.csv`, exceeding the minimum requirement of 100 patient records).
- Running `TriageSystemTest` also generates `data/test_patients_120.csv`.

## Build & Run (IntelliJ IDEA)

1. Open the project in IntelliJ IDEA and ensure `algs4.jar` is attached to the module classpath.
2. Run `test.TriageSystemTest` to verify automated checks (`ALL TESTS PASSED.`).
3. Run `ui.Main` for the interactive menu:
   - `6` — Generate & load CSV dataset
   - `7` — Compare `MinPQ` vs. FIFO `Queue`
   - `2` — Call next highest-priority patient
   - `3` — Update patient urgency
   - `5` — Show waiting queue
   - `0` — Exit

## Notes on Implementation Scope

- `CustomTriageMinHeap` is the independent from-scratch data structure implementation.
- `TriageEngine` uses `algs4` `MinPQ`, `MaxPQ`, and `Queue`, paired with `ds.HashST` (a `HashMap`-backed wrapper) for patient ID lookups.