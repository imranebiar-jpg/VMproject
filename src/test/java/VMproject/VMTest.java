package VMproject;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class VMTest {

    @Test
    void stepRunsOneInstructionAtATime() {
        // PUSH 2, PUSH 3, ADD, PRINT, HALT
        VM vm = new VM(new int[]{1, 2, 1, 3, 3, 0, 7, 0, 8, 0});
        List<String> out = new ArrayList<>();
        vm.setOutput(out::add);

        assertTrue(vm.step());                                   // PUSH 2
        assertArrayEquals(new int[]{2}, vm.getOperandStack().toArray());
        assertEquals(2, vm.getPc());

        assertTrue(vm.step());                                   // PUSH 3
        assertTrue(vm.step());                                   // ADD
        assertArrayEquals(new int[]{5}, vm.getOperandStack().toArray());

        assertTrue(vm.step());                                   // PRINT
        assertEquals(List.of("5"), out);

        assertFalse(vm.step());                                  // HALT -> finished
        assertFalse(vm.step());                                  // stays finished
    }

    @Test
    void subOrderIsCorrect() {
        VM vm = new VM(new int[]{1, 10, 1, 3, 4, 0, 8, 0});
        vm.run();
        assertArrayEquals(new int[]{7}, vm.getOperandStack().toArray());
    }
}