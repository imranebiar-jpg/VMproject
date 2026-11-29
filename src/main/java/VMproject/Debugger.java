package VMproject;

public class Debugger {

    public static void trace(int pc, Opcode op, int operand, Stack stack) {
        System.out.println("pc=" + pc + " " + op + " " + operand + " stack=" + stack);
    }
}