package socialnetwork.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Creates the simulated dataset: three communities and two users without friends. */
public final class DatasetGenerator {
    private static final String[][] GROUPS = {
        {"Aylin", "Bora", "Cem", "Deniz", "Ece", "Furkan", "Gizem", "Harun", "Ipek", "Kerem",
         "Lale", "Mert", "Naz", "Onur", "Pelin", "Rana"},
        {"Sarp", "Tuna", "Umut", "Vera", "Yigit", "Zeynep", "Alp", "Berna", "Cenk", "Derya"},
        {"Emir", "Filiz", "Gokhan", "Hale"},
        {"Selin"},
        {"Kaan"}
    };
    private static final int[] EDGES = {38, 20, 5, 0, 0};

    private DatasetGenerator() { }

    public static List<String> generate(long seed) {
        Random random = new Random(seed);
        List<String> rows = new ArrayList<>();
        rows.add("# Simulated data, seed " + seed + ". Row: user,friend  or  user (no friends)");
        for (int g = 0; g < GROUPS.length; g++) {
            String[] group = GROUPS[g];
            if (group.length == 1) {
                rows.add(group[0]);
                continue;
            }
            List<String> edges = new ArrayList<>();
            for (int i = 1; i < group.length; i++) { // chain keeps the community connected
                edges.add(group[i - 1] + "," + group[i]);
            }
            while (edges.size() < EDGES[g]) {
                int i = random.nextInt(group.length);
                int j = random.nextInt(group.length);
                String edge = group[Math.min(i, j)] + "," + group[Math.max(i, j)];
                if (i != j && !edges.contains(edge)) {
                    edges.add(edge);
                }
            }
            rows.addAll(edges);
        }
        return rows;
    }

    public static void main(String[] args) throws IOException {
        Path file = Path.of("data", "network.csv");
        Files.write(file, generate(2026));
        System.out.println("Wrote " + file);
    }
}
