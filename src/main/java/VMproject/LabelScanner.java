package VMproject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LabelScanner {
    public static Result scan(List<String> lines) {
        Result result = new Result();
        int address = 0;

        for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
            int lineNumber = lineIndex + 1;
            String line = lines.get(lineIndex).trim();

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
                    throw new IllegalArgumentException("Line " + lineNumber + ": label name cannot be empty");
                }
                if (result.labels.containsKey(label)) {
                    throw new IllegalArgumentException("Line " + lineNumber + ": duplicate label " + label);
                }
                result.labels.put(label, address);

                line = line.substring(colonIndex + 1).trim();
                if (line.isEmpty()) {
                    continue;
                }
            }

            result.instructions.add(line);
            result.lineNumbers.add(lineNumber);
            address += 2;
        }

        return result;
    }

    public static class Result {
        public final List<String> instructions = new ArrayList<>();
        public final List<Integer> lineNumbers = new ArrayList<>();
        public final Map<String, Integer> labels = new LinkedHashMap<>();
    }
}
