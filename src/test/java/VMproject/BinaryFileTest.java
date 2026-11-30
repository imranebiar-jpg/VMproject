package VMproject;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BinaryFileTest {

    @TempDir
    Path tempDir;

    @Test
    void saveAndLoadReturnsSameValues() throws IOException {
        int[] original = {1, 0, 8, 0, 7, 0};
        Path file = tempDir.resolve("program.bin");

        BinaryFile.saveBinary(file.toString(), original);
        int[] loaded = BinaryFile.loadBinary(file.toString());

        assertArrayEquals(original, loaded);
    }

    @Test
    void saveAndLoadEmptyArray() throws IOException {
        int[] original = {};
        Path file = tempDir.resolve("empty.bin");

        BinaryFile.saveBinary(file.toString(), original);
        int[] loaded = BinaryFile.loadBinary(file.toString());

        assertArrayEquals(original, loaded);
    }

    @Test
    void saveAndLoadNegativeAndPositiveNumbers() throws IOException {
        int[] original = {-10, -1, 0, 1, 42, Integer.MIN_VALUE, Integer.MAX_VALUE};
        Path file = tempDir.resolve("numbers.bin");

        BinaryFile.saveBinary(file.toString(), original);
        int[] loaded = BinaryFile.loadBinary(file.toString());

        assertArrayEquals(original, loaded);
    }

    @Test
    void loadMissingFileThrowsIOException() {
        Path file = tempDir.resolve("missing.bin");

        assertThrows(IOException.class, () -> BinaryFile.loadBinary(file.toString()));
    }

    @Test
    void saveNullProgramThrowsIllegalArgumentException() {
        Path file = tempDir.resolve("null.bin");

        assertThrows(IllegalArgumentException.class,
                () -> BinaryFile.saveBinary(file.toString(), null));
    }

    @Test
    void loadsTruncatedFileAsIOException() throws IOException {
        Path file = tempDir.resolve("truncated.bin");

        try (java.io.DataOutputStream out =
                     new java.io.DataOutputStream(new java.io.FileOutputStream(file.toString()))) {
            out.writeInt(3);
            out.writeInt(10);
        }

        assertThrows(IOException.class, () -> BinaryFile.loadBinary(file.toString()));
    }

    @Test
    void savedFileStartsWithLength() throws IOException {
        int[] original = {5, 6, 7};
        Path file = tempDir.resolve("length.bin");

        BinaryFile.saveBinary(file.toString(), original);

        try (java.io.DataInputStream in =
                     new java.io.DataInputStream(new java.io.FileInputStream(file.toString()))) {
            assertTrue(in.readInt() == original.length);
        }
    }
}
