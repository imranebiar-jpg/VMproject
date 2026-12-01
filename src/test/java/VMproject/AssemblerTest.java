package VMproject;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AssemblerTest {

    @Test
    void simpleProgram() {
        int[] p = Assembler.assemble(List.of("PUSH 5", "PUSH 7", "ADD", "PRINT", "HALT"));
        assertArrayEquals(new int[]{1, 5, 1, 7, 3, 0, 7, 0, 8, 0}, p);
    }

    @Test
    void countdownArray() {
        int[] p = Assembler.assemble(LabelScannerTest.COUNTDOWN);
        assertArrayEquals(
                new int[]{1, 3, 15, 0, 14, 0, 7, 0, 14, 0, 1, 1, 4, 0, 6, 0, 15, 0, 11, 4, 8, 0}, p);
    }

    @Test
    void countdownRunsAndPrints321() {
        int[] p = Assembler.assemble(LabelScannerTest.COUNTDOWN);
        PrintStream old = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            new VM(p).run();
        } finally {
            System.setOut(old);
        }
        String nl = System.lineSeparator();
        assertEquals("3" + nl + "2" + nl + "1" + nl, out.toString());
    }

    private String errorOf(String... src) {
        var e = assertThrows(IllegalArgumentException.class,
                () -> Assembler.assemble(List.of(src)));
        return e.getMessage();
    }

    @Test
    void unknownInstruction() {
        assertTrue(errorOf("FOO").contains("FOO"));
    }

    @Test
    void operandOnNoOperandOp() {
        assertTrue(errorOf("PUSH 1", "ADD 3").contains("ADD"));
    }

    @Test
    void missingOperand() {
        assertTrue(errorOf("PUSH").contains("PUSH"));
    }

    @Test
    void unknownLabel() {
        String msg = errorOf("loop:", "JNZ loopp");
        assertTrue(msg.contains("loopp"));
        assertTrue(msg.contains("Line 2"));
    }

    @Test
    void tooManyTokens() {
        assertThrows(IllegalArgumentException.class,
                () -> Assembler.assemble(List.of("PUSH 1 2")));
    }

    @Test
    void duplicateLabel() {
        assertEquals("Line 3: duplicate label a",
                errorOf("a:", "PUSH 1", "a:", "HALT"));
    }
}