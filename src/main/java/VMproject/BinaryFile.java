package VMproject;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class BinaryFile {

    public static void saveBinary(String fileName, int[] program) throws IOException {
        if (program == null) {
            throw new IllegalArgumentException("Program cannot be null");
        }

        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(fileName))) {
            out.writeInt(program.length);
            for (int value : program) {
                out.writeInt(value);
            }
        }
    }

    public static int[] loadBinary(String fileName) throws IOException {
        try (DataInputStream in = new DataInputStream(new FileInputStream(fileName))) {
            int length = in.readInt();
            if (length < 0) {
                throw new IOException("Invalid program length: " + length);
            }

            int[] program = new int[length];
            for (int i = 0; i < length; i++) {
                try {
                    program[i] = in.readInt();
                } catch (EOFException e) {
                    throw new IOException("File ended before all values were read", e);
                }
            }
            return program;
        }
    }
}
