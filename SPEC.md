# SPEC: the team contract (stack machine)

This file is the single source of truth. If a rule changes, tell the whole team and change it here first.
The opcode numbers come from `Opcode.java`; the table below must always match it.

## The machine

- **Data stack** (`operandStack`): where all calculations happen. The top is the last value pushed.
- **Call stack**: stores return positions for `CALL` / `RET`.
- **Memory**: an `int[]` of 1024 cells by default. Valid addresses are 0 to 1023.
- **Stacks**: 1024 values each by default.
- No registers and no flags.
- **An instruction is 2 ints: `[opcode, operand]`.** An instruction without an operand uses `0`.
- **`pc` is a position in the program array**, not an instruction number. It moves by 2 after each instruction.
- **An address** (the operand of `JMP`, `JZ`, `JNZ`, `CALL`) is a position in the array. It must be **even** and inside the program. Instruction number `i` starts at position `2 * i`.
- `CALL` pushes `pc + 2`, the position of the next instruction.
- For `SUB`, `b` is on top: `PUSH 10`, `PUSH 3`, `SUB` gives `7`.
- When `pc` reaches exactly the end of the array, the VM stops normally. Any other position outside the array is an error. End every program with `HALT` anyway, and put a `HALT` after any label that is jumped to.
- **Step limit:** 100,000 instructions by default. Beyond it, the VM throws an `IllegalStateException`.

## Instructions

| Code | Name | Operand | Effect |
| :--- | :--- | :--- | :--- |
| 1 | `PUSH n` | value | push `n` |
| 2 | `POP` | none | remove the top value |
| 3 | `ADD` | none | pop `b`, pop `a`, push `a + b` |
| 4 | `SUB` | none | pop `b`, pop `a`, push `a - b` |
| 5 | `MUL` | none | pop `b`, pop `a`, push `a * b` |
| 6 | `DUP` | none | copy the top value and push it again |
| 7 | `PRINT` | none | pop the top value and print it |
| 8 | `HALT` | none | stop the program |
| 9 | `JMP addr` | address | set `pc = addr` |
| 10 | `JZ addr` | address | pop a value; if it is `0`, set `pc = addr` |
| 11 | `JNZ addr` | address | pop a value; if it is not `0`, set `pc = addr` |
| 12 | `CALL addr` | address | push the return address on the call stack, set `pc = addr` |
| 13 | `RET` | none | pop the return address from the call stack, set `pc` to it |
| 14 | `LOAD i` | index | push `memory[i]` |
| 15 | `STORE i` | index | pop a value, store it in `memory[i]` |

`JZ` and `JNZ` consume the value they test. If you still need it, `DUP` it first.

## Assembly syntax

- One instruction per line.
- A comment starts with `;` and goes to the end of the line.
- Blank lines are ignored.
- A **label** is a name followed by `:` (example: `loop:`). It can be alone on its line or in front of an instruction. A label alone points to the next instruction.
- Instruction names are not case sensitive (`add` is `ADD`). Label names are case sensitive.
- An operand is a number (negative is allowed) or, for jumps, a label name.

## Connection points

```java
// Main.java
List<String> lines = Files.readAllLines(Path.of(args[0]));
int[] program = Assembler.assemble(lines);
new VM(program).run();
```

```java
// Assembler.java
public static int[] assemble(List<String> lines)

// VM.java
public VM(int[] code)
public void run()
```

## Pass 1 to pass 2: LabelScanner

```java
public static LabelScanner.Result scan(List<String> lines)

public static class Result {
    public final List<String> instructions = new ArrayList<>();    // cleaned: no comment, no label, no blank line
    public final List<Integer> lineNumbers = new ArrayList<>();    // original line (starting at 1) of each instruction
    public final Map<String, Integer> labels = new HashMap<>();    // label name -> position in the array
}
```

Rules for the scanner:

1. Remove the comment (`;` to the end of the line) **before** looking for `:`.
2. `trim()` the line and skip it if it is empty.
3. The label position is `2 *` the number of instructions before it.
4. Each real instruction adds 2 to the position counter.

Example: in the countdown, `loop:` is in front of the third instruction, so `labels` is `{loop = 4}`.

## Errors

- Scanner and assembler errors name the line in the original file: `Line 9: bad operand loopp`, `Line 5: duplicate label loop`.
- VM errors are exceptions with a clear message: `IllegalStateException` for stack overflow or underflow, a bad address, or the step limit; `IllegalArgumentException` for an unknown opcode.

## Files and owners

| File | Owner |
| :--- | :--- |
| `Assembler.java` | Person 1 |
| `Main.java`, `LabelScannerTest.java`, `AssemblerTest.java` | Person 2 |
| `programs/`, `ProgramsTest.java` | Person 3 |
| `Debugger.java`, small additions to `VM.java` and `Stack.java` | Person 4 |
| `BinaryFile.java`, `VMErrorTest.java`, `README.md`, `SPEC.md` | Person 5 |
| `LabelScanner.java` | the friend who wrote it |

## Team rules

- Nobody pushes directly to `main`. Work on your own branch, open a pull request, and a teammate who did not write the code reviews it (`mvn compile` and `mvn test`) before merging.
- Edit only your own files. `Main.java` and `VM.java` changes are reviewed by their owners.
- Never change an opcode number or a signature without telling everyone and changing this file first.
- If you are stuck for more than 30 minutes, ask.
