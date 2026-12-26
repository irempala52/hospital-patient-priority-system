package model;

public class Patient {
    private final String id;
    private String name;
    private int urgency;
    private final long arrivalTime;
    private TriageStatus status;
    private Long treatmentTime;

    public Patient(String id, String name, int urgency, long arrivalTime) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Patient ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        if (urgency < 1 || urgency > 5) {
            throw new IllegalArgumentException("Urgency must be between 1 and 5.");
        }
        if (arrivalTime < 0) {
            throw new IllegalArgumentException("Arrival time cannot be negative.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.urgency = urgency;
        this.arrivalTime = arrivalTime;
        this.status = TriageStatus.WAITING;
        this.treatmentTime = null;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Patient name cannot be empty.");
        }
        this.name = name.trim();
    }

    public int getUrgency() {
        return urgency;
    }

    public void setUrgency(int urgency) {
        if (urgency < 1 || urgency > 5) {
            throw new IllegalArgumentException("Urgency must be between 1 and 5.");
        }
        this.urgency = urgency;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    public TriageStatus getStatus() {
        return status;
    }

    public Long getTreatmentTime() {
        return treatmentTime;
    }

    public void markTreated(long treatmentTime) {
        if (treatmentTime < arrivalTime) {
            throw new IllegalArgumentException("Treatment time cannot be earlier than arrival time.");
        }
        this.status = TriageStatus.TREATED;
        this.treatmentTime = treatmentTime;
    }

    public long getWaitingTime(long currentOrTreatmentTime) {
        return Math.max(0L, currentOrTreatmentTime - arrivalTime);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Urgency: %d | Arrival: %d | Status: %s",
                id, name, urgency, arrivalTime, status);
    }
}
