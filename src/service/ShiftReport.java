package service;

import java.util.List;
import model.Patient;

public class ShiftReport {
    public final String policyName;
    public final int totalTreated;
    public final double[] averageWaitByUrgency;
    public final long[] maxWaitByUrgency;
    public final List<Patient> longestWaits;
    public final long elapsedNanos;

    public ShiftReport(
            String policyName,
            int totalTreated,
            double[] averageWaitByUrgency,
            long[] maxWaitByUrgency,
            List<Patient> longestWaits,
            long elapsedNanos) {
        this.policyName = policyName;
        this.totalTreated = totalTreated;
        this.averageWaitByUrgency = averageWaitByUrgency;
        this.maxWaitByUrgency = maxWaitByUrgency;
        this.longestWaits = longestWaits;
        this.elapsedNanos = elapsedNanos;
    }
}
