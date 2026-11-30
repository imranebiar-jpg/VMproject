package VMproject;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VMErrorTest {

    @Test
    void popOnEmptyStackThrowsIllegalStateException() {
        VM vm = new VM(new int[]{2, 0, 8, 0});

        IllegalStateException error = assertThrows(IllegalStateException.class, vm::run);
        assertTrue(error.getMessage().contains("underflow"));
    }

    @Test
    void unknownOpcodeThrowsIllegalArgumentException() {
        VM vm = new VM(new int[]{99, 0});

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, vm::run);
        assertTrue(error.getMessage().contains("Unknown opcode"));
    }

    @Test
    void invalidMemoryAddressThrowsIllegalStateException() {
        VM vm = new VM(new int[]{14, 2000, 8, 0});

        IllegalStateException error = assertThrows(IllegalStateException.class, vm::run);
        assertTrue(error.getMessage().contains("Memory address"));
    }

    @Test
    void programWithoutHaltStopsNormallyAtEnd() {
        VM vm = new VM(new int[]{1, 5, 1, 7});

        assertDoesNotThrow(vm::run);
        assertFalse(vm.isRunning());
    }
}
