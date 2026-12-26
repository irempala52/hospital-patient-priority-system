package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Patient;

public class PatientCsvLoader {
    public static List<Patient> loadFromCsv(String filePath) throws IOException {
        List<Patient> patients = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine();
            int lineNumber = 0;
            while (line != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || (lineNumber == 1 && trimmed.toLowerCase().startsWith("id,"))) {
                    line = reader.readLine();
                    continue;
                }
                String[] parts = trimmed.split(",");
                if (parts.length != 4) {
                    throw new IllegalArgumentException("Invalid CSV format at line " + lineNumber);
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                int urgency = Integer.parseInt(parts[2].trim());
                long arrivalTime = Long.parseLong(parts[3].trim());
                patients.add(new Patient(id, name, urgency, arrivalTime));
                line = reader.readLine();
            }
        }
        return patients;
    }
}
