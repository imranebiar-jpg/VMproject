package VMproject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        boolean debug = false;
        String file = null;

        for (String a : args) {
            if (a.equals("--debug")) {
                debug = true;
            } else {
                file = a;
            }
        }

        if (file == null) {
            System.err.println("Usage: java VMproject.Main [--debug] <file.asm>");
            System.exit(1);
        }

        List<String> lines = Files.readAllLines(Path.of(file));
        try {
            int[] program = Assembler.assemble(lines);
            VM vm = new VM(program);
            vm.setDebug(debug);
            vm.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}