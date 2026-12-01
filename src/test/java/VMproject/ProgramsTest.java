package VMproject;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ProgramsTest {

    private void assertProgramOutput(String programName) throws IOException {
        List<String> asmLines = Files.readAllLines(
                Path.of("programs", programName + ".asm"), StandardCharsets.UTF_8);
        List<String> expectedLines = Files.readAllLines(
                Path.of("programs", programName + ".expected"), StandardCharsets.UTF_8);

        int[] bytecode = Assembler.assemble(asmLines);

        PrintStream originalOut = System.out;
        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(outputBuffer, true, StandardCharsets.UTF_8));
            VM vm = new VM(bytecode);
            vm.run();
        } finally {
            System.setOut(originalOut);
        }

        String rawOutput = outputBuffer.toString(StandardCharsets.UTF_8).trim();
        List<String> actualLines = rawOutput.isEmpty()
                ? Collections.emptyList()
                : Arrays.asList(rawOutput.split("\\R"));

        assertEquals(expectedLines, actualLines, "Output mismatch for " + programName + ".asm");
    }

    @Test
    public void testCountdown() throws IOException {
        assertProgramOutput("countdown");
    }

    @Test
    public void testSum() throws IOException {
        assertProgramOutput("sum");
    }

    @Test
    public void testFactorial() throws IOException {
        assertProgramOutput("factorial");
    }

    @Test
    public void testFibonacci() throws IOException {
        assertProgramOutput("fibonacci");
    }

    @Test
    public void testFunctionCall() throws IOException {
        assertProgramOutput("function_call");
    }
}
