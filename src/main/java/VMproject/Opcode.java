package VMproject;
public enum Opcode {

    PUSH(1, 1), POP(2, 0), ADD(3, 0), SUB(4, 0), MUL(5, 0),
    DUP(6, 0), PRINT(7, 0), HALT(8, 0),
    JMP(9, 1), JZ(10, 1), JNZ(11, 1), CALL(12, 1), RET(13, 0),
    LOAD(14, 1), STORE(15, 1);

    public final int code;
    public final int operands;
    Opcode(int code, int operands) { this.code = code; this.operands = operands; }

    public static Opcode fromCode(int c) { /* loop over values(), throw if unknown */ 
    for (Opcode op : values()) 
        { if (op.code == c) return op;} 
        throw new IllegalArgumentException("Unknown opcode: " + c); }
    public static Opcode fromName(String n) {
        try {
            return valueOf(n.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown instruction: " + n);
        }
    }
}