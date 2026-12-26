package io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class DatasetGenerator {
    private static final String[] FIRST_NAMES = {
            "Emma", "Liam", "Olivia", "Noah", "Ava", "Ethan", "Sophia", "Lucas",
            "Mia", "Mason", "Isabella", "Logan", "Amelia", "Elijah", "Harper", "Oliver"
    };

    private static final String[] LAST_NAMES = {
            "Smith", "Johnson", "Brown", "Taylor", "Anderson", "Thomas", "Moore", "Martin",
            "Clark", "Lewis", "Walker", "Hall", "Allen", "Young", "King", "Wright"
    };

    public static void generateCsv(String filePath, int count, long seed) throws IOException {
        if (count <= 0) {
            throw new IllegalArgumentException("Dataset size must be positive.");
        }
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        Random random = new Random(seed);
        long currentArrival = 0L;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("id,name,urgency,arrivalTime");
            writer.newLine();
            for (int i = 1; i <= count; i++) {
                String id = String.format("P%05d", i);
                String name = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)] + " "
                        + LAST_NAMES[random.nextInt(LAST_NAMES.length)];
                int urgency = sampleUrgency(random);
                currentArrival += random.nextInt(6);
                writer.write(id + "," + name + "," + urgency + "," + currentArrival);
                writer.newLine();
            }
        }
    }

    private static int sampleUrgency(Random random) {
        double r = random.nextDouble();
        if (r < 0.12) {
            return 1;
        }
        if (r < 0.30) {
            return 2;
        }
        if (r < 0.60) {
            return 3;
        }
        if (r < 0.85) {
            return 4;
        }
        return 5;
    }
}
