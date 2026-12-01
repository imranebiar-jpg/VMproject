package VMproject;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LabelScannerTest {

    static final List<String> COUNTDOWN = List.of(
            "PUSH 3",
            "STORE 0",
            "loop: LOAD 0",
            "PRINT",
            "LOAD 0",
            "PUSH 1",
            "SUB",
            "DUP",
            "STORE 0",
            "JNZ loop",
            "HALT");

    @Test
    void countdown() {
        LabelScanner.Result r = LabelScanner.scan(COUNTDOWN);
        assertEquals(4, r.labels.get("loop"));
        assertEquals(11, r.instructions.size());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11), r.lineNumbers);
        assertEquals("LOAD 0", r.instructions.get(2));
    }

    @Test
    void commentsBlankLinesAndLabelAlone() {
        List<String> lines = List.of(
                "; my program",
                "",
                "start:",
                "PUSH 1 ; push one",
                "PRINT",
                "HALT");
        LabelScanner.Result r = LabelScanner.scan(lines);
        assertEquals(0, r.labels.get("start"));
        assertEquals(List.of("PUSH 1", "PRINT", "HALT"), r.instructions);
        assertEquals(List.of(4, 5, 6), r.lineNumbers);
    }

    @Test
    void duplicateLabel() {
        var e = assertThrows(IllegalArgumentException.class,
                () -> LabelScanner.scan(List.of("a:", "PUSH 1", "a:", "HALT")));
        assertEquals("Line 3: duplicate label a", e.getMessage());
    }
}