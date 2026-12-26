package model;

import java.util.Comparator;

public class TriageComparator implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        if (a.getUrgency() != b.getUrgency()) {
            return Integer.compare(a.getUrgency(), b.getUrgency());
        }
        if (a.getArrivalTime() != b.getArrivalTime()) {
            return Long.compare(a.getArrivalTime(), b.getArrivalTime());
        }
        return a.getId().compareTo(b.getId());
    }
}
