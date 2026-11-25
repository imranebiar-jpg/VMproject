package VMproject;

public class VM {
    private  int[] code;
    private int pc;
    private int[] memory;
    private Stack CallStack;
    private boolean running=true;
    public void run(){
        while(running){
            int instruction = code[pc];
            Opcode op = Opcode.fromCode(instruction);
            switch(op) {
                case PUSH:
                    int value = code[pc+1];
                    CallStack.push(value);
                    pc+=2;
                    break;
                case POP:
                    CallStack.pop();
                    break;
                case ADD:
                    int a = CallStack.pop();
                    int b = CallStack.pop();
                    CallStack.push(a + b);
                    pc+=2;
                    break;
                case SUB:
                    int c = CallStack.pop();
                    int d = CallStack.pop();
                    CallStack.push(d - c);
                    pc+=2;
                    break;
                case MUL:
                    int e = CallStack.pop();
                    int f = CallStack.pop();
                    CallStack.push(e * f);
                    break;
                case DUP:
                    int g = CallStack.peek();
                    CallStack.push(g);
                    break;
                case PRINT:
                    System.out.println(CallStack.peek());
                    break;
                case HALT:
                    return;
                case JMP:
                    int target = code[pc+1];
                    pc = target;
                    break;
                case JZ:
                    int address  = code[pc+1];
                    if (CallStack.pop() == 0) {
                        pc = address;
                    } else {
                        pc += 2;
                    }
                    break;
                case JNZ:
                    int addr = code[pc+1];
                    if (CallStack.pop() != 0) {
                        pc = addr;
                    } else {
                        pc += 2;
                    }
                    break;
                case CALL:
                    int callAddress = code[pc+1];
                    CallStack.push(pc + 2);
                    pc = callAddress;
                    break;
                case RET:
                    pc = CallStack.pop();
                    break;
                case LOAD:
                    int loadAddress = code[pc+1];
                    CallStack.push(memory[loadAddress]);
                    pc += 2;
                    break;
                case STORE:
                    int storeAddress = code[pc+1];
                    memory[storeAddress] = CallStack.pop();
                    pc += 2;
                    break;
                
                default:
                    throw new IllegalArgumentException("Unknown opcode: " + op);

            }
        }
    }
}
