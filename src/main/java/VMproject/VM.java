package VMproject;

import java.util.function.Consumer;

public class VM {
    private int[] code;
    private int pc;
    private int[] memory;
    private Stack operandStack;
    private Stack callStack;
    private boolean running;
    private int maxSteps;
    private int steps;
    private boolean debug;
    // Where PRINT sends its text. Written as a lambda so it always uses the
    // current System.out (tests replace System.out with System.setOut).
    private Consumer<String> output = s -> System.out.println(s);

    public VM(int[] code) {
        this(code, 1024, 1024, 100000);
    }

    public VM(int[] code, int memorySize, int stackSize) {
        this(code, memorySize, stackSize, 100000);
    }

    public VM(int[] code, int memorySize, int stackSize, int maxSteps) {
        if (code == null) {
            throw new IllegalArgumentException("Code cannot be null");
        }
        if (memorySize < 0) {
            throw new IllegalArgumentException("Memory size cannot be negative");
        }
        if (stackSize < 0) {
            throw new IllegalArgumentException("Stack size cannot be negative");
        }
        if (maxSteps <= 0) {
            throw new IllegalArgumentException("Maximum step count must be positive");
        }

        this.code = code;
        this.memory = new int[memorySize];
        this.operandStack = new Stack(stackSize);
        this.callStack = new Stack(stackSize);
        this.maxSteps = maxSteps;
        reset();
    }

    public VM(int[] code, int[] memory, Stack operandStack) {
        if (code == null) {
            throw new IllegalArgumentException("Code cannot be null");
        }
        if (memory == null) {
            throw new IllegalArgumentException("Memory cannot be null");
        }
        if (operandStack == null) {
            throw new IllegalArgumentException("Operand stack cannot be null");
        }

        this.code = code;
        this.memory = memory;
        this.operandStack = operandStack;
        this.callStack = new Stack(1024);
        this.maxSteps = 100000;
        reset();
    }

    public void reset() {
        pc = 0;
        steps = 0;
        running = true;
        operandStack.clear();
        callStack.clear();

        for (int i = 0; i < memory.length; i++) {
            memory[i] = 0;
        }
    }

    public int getPc() {
        return pc;
    }

    public boolean isRunning() {
        return running;
    }

    // When true, prints one trace line per instruction. Meant to be enabled by a "--debug" option in Main
    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    // Changes where PRINT writes (the window uses this to show the output)
    public void setOutput(Consumer<String> output) {
        this.output = output;
    }

    public int[] getMemory() {
        return memory.clone();
    }

    public Stack getOperandStack() {
        return operandStack;
    }

    public Stack getCallStack() {
        return callStack;
    }

    private void requireOperandSlot() {
        if (pc + 1 >= code.length) {
            throw new IllegalStateException("Missing operand at pc=" + pc);
        }
    }

    private void validateCodeAddress(int address, String operation) {
        if (address < 0 || address >= code.length) {
            throw new IllegalStateException(operation + " target outside code: " + address);
        }
        if (address % 2 != 0) {
            throw new IllegalStateException(operation + " target must point to an instruction: " + address);
        }
    }

    private void validateMemoryAddress(int address) {
        if (address < 0 || address >= memory.length) {
            throw new IllegalStateException("Memory address outside bounds: " + address);
        }
    }

    // Runs ONE instruction. Returns true if the program can continue,
    // false if it is finished (HALT, end of code, or already stopped).
    public boolean step() {
        if (!running) {
            return false;
        }
        if (pc < 0 || pc > code.length) {
            throw new IllegalStateException("Program counter outside code: " + pc);
        }
        if (pc == code.length) {
            running = false;
            return false;
        }

        if (steps >= maxSteps) {
            throw new IllegalStateException("Too many steps");
        }
        steps++;

        int instruction = code[pc];
        Opcode op = Opcode.fromCode(instruction);
        if (debug) {
            int operand = (pc + 1 < code.length) ? code[pc + 1] : 0;
            Debugger.trace(pc, op, operand, operandStack);
        }

        switch (op) {
            case PUSH:
                requireOperandSlot();
                operandStack.push(code[pc + 1]);
                pc += 2;
                break;
            case POP:
                operandStack.pop();
                pc += 2;
                break;
            case ADD:
                int a = operandStack.pop();
                int b = operandStack.pop();
                operandStack.push(a + b);
                pc += 2;
                break;
            case SUB:
                int c = operandStack.pop();
                int d = operandStack.pop();
                operandStack.push(d - c);
                pc += 2;
                break;
            case MUL:
                int e = operandStack.pop();
                int f = operandStack.pop();
                operandStack.push(e * f);
                pc += 2;
                break;
            case DUP:
                operandStack.push(operandStack.peek());
                pc += 2;
                break;
            case PRINT:
                output.accept(String.valueOf(operandStack.pop()));
                pc += 2;
                break;
            case HALT:
                running = false;
                pc += 2;
                break;
            case JMP:
                requireOperandSlot();
                int target = code[pc + 1];
                validateCodeAddress(target, "Jump");
                pc = target;
                break;
            case JZ:
                requireOperandSlot();
                int address = code[pc + 1];
                validateCodeAddress(address, "JZ");
                if (operandStack.pop() == 0) {
                    pc = address;
                } else {
                    pc += 2;
                }
                break;
            case JNZ:
                requireOperandSlot();
                int addr = code[pc + 1];
                validateCodeAddress(addr, "JNZ");
                if (operandStack.pop() != 0) {
                    pc = addr;
                } else {
                    pc += 2;
                }
                break;
            case CALL:
                requireOperandSlot();
                int callAddress = code[pc + 1];
                validateCodeAddress(callAddress, "Call");
                callStack.push(pc + 2);
                pc = callAddress;
                break;
            case RET:
                pc = callStack.pop();
                validateCodeAddress(pc, "Return");
                break;
            case LOAD:
                requireOperandSlot();
                int loadAddress = code[pc + 1];
                validateMemoryAddress(loadAddress);
                operandStack.push(memory[loadAddress]);
                pc += 2;
                break;
            case STORE:
                requireOperandSlot();
                int storeAddress = code[pc + 1];
                validateMemoryAddress(storeAddress);
                memory[storeAddress] = operandStack.pop();
                pc += 2;
                break;
            default:
                throw new IllegalArgumentException("Unknown opcode: " + op);
        }

        // Stop right after the last instruction, so a Step button can grey out immediately
        if (pc == code.length) {
            running = false;
        }
        return running;
    }

    public void run() {
        running = true;
        steps = 0;
        while (step()) {
            // step() does all the work
        }
    }
}