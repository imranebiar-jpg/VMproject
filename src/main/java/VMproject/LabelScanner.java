package VMproject;
import java.io.*;
import java.util.*;
public class LabelScanner {
    private BufferedReader Hcode;
    private final List<String> labels = new ArrayList<>();
    private final List<Integer> labelAddresses = new ArrayList<>();
    private final List<String> instructions = new ArrayList<>();
    public LabelScanner(String fileName) throws IOException {
        String line;
        int adresse = 0;
        Hcode = new BufferedReader(new FileReader(fileName));
        while ((line = Hcode.readLine()) != null) {
            line = line.trim();
            // skip empty lines
            if (line.isEmpty()) {
                continue;
            }
            // remove all the comments from the lines
            int commentIndex = line.indexOf(';');
            if (commentIndex >= 0) {
                line = line.substring(0, commentIndex).trim();
            }
            if (line.isEmpty()) {
                continue;
            }
            int colonIndex = line.indexOf(':');
            if (colonIndex >= 0) {
                String label = line.substring(0, colonIndex).trim();
                if (label.isEmpty()) {
                    throw new IllegalArgumentException("Label name cannot be empty");
                }
                if (labels.contains(label)) {
                    throw new IllegalArgumentException("Duplicate label name: " + label);
                }
                labels.add(label);
                labelAddresses.add(adresse);
                // removing the label from the line
                line = line.substring(colonIndex + 1).trim();
                if (!line.isEmpty()) {
                    instructions.add(line);
                    adresse++;
                }
            } else {
                instructions.add(line);
                adresse++;
            }
        }
        Hcode.close();
    }
        public List<String> getLabels() {
        return List.copyOf(labels);
    }

    public List<Integer> getLabelAddresses() {
        return List.copyOf(labelAddresses);
    }

    public List<String> getInstructions() {
        return List.copyOf(instructions);
    }
}
