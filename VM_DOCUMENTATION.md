# Virtual Machine Documentation

## Overview

The `VMproject.VM` class executes an integer array called bytecode. Each instruction in bytecode occupies exactly two array positions:

```text
[index]     Opcode
[index + 1] Operand, or 0 when unused
```

For example:

```text
PUSH 5  -> [1, 5]
ADD     -> [3, 0]
PRINT   -> [7, 0]
HALT    -> [8, 0]
```

This fixed-size format makes `pc` (program counter) simple: normal instructions advance by two positions.

## VM State

| Field | Purpose |
|---|---|
| `code` | Array containing opcodes and operands |
| `pc` | Index of the next opcode to execute |
| `memory` | Array used by `LOAD` and `STORE` |
| `operandStack` | Holds values used by arithmetic and stack instructions |
| `callStack` | Holds return addresses used by `CALL` and `RET` |
| `running` | Indicates whether the execution loop is active |
| `maxSteps` | Maximum number of instructions per run |

The operand stack and call stack are intentionally separate. Normal values do not interfere with function return addresses.

## Constructors

### `VM(int[] code)`

Creates a VM with:

- Memory size: `1024`
- Stack size: `1024`
- Maximum instruction count: `100000`

```java
VM vm = new VM(bytecode);
vm.run();
```

### `VM(int[] code, int memorySize, int stackSize)`

Creates a VM with custom memory and stack sizes.

```java
VM vm = new VM(bytecode, 256, 128);
vm.run();
```

The default maximum instruction count is `100000`.

### `VM(int[] code, int memorySize, int stackSize, int maxSteps)`

Creates a fully configurable VM.

```java
VM vm = new VM(bytecode, 256, 128, 10000);
vm.run();
```

`memorySize`, `stackSize`, and `maxSteps` must be valid:

- Memory size cannot be negative.
- Stack size cannot be negative.
- Maximum steps must be greater than zero.
- Bytecode cannot be `null`.

### `VM(int[] code, int[] memory, Stack operandStack)`

Creates a VM using an existing memory array and operand stack. This constructor is useful for testing or when the caller wants to inspect or provide VM state.

It creates a separate call stack with 1024 positions and uses the default maximum instruction count.

## Public Methods

### `reset()`

Restores the VM to its initial state:

- Sets `pc` to `0`.
- Sets `running` to `true`.
- Clears the operand stack.
- Clears the call stack.
- Changes every memory value to `0`.

```java
vm.reset();
vm.run();
```

Call `reset()` before rerunning a program if previous memory or stack state must not continue into the next run.

### `getPc()`

Returns the current program counter:

```java
int position = vm.getPc();
```

The program counter points to the opcode currently being or next to be executed.

### `isRunning()`

Returns whether the VM execution loop is active:

```java
boolean active = vm.isRunning();
```

It becomes `false` after `HALT` or after the PC reaches the end of the bytecode.

### `getMemory()`

Returns a copy of the VM memory array:

```java
int[] memory = vm.getMemory();
```

Returning a copy prevents callers from modifying the VM's private memory accidentally.

### `getOperandStack()`

Returns the VM operand stack:

```java
Stack operandStack = vm.getOperandStack();
```

This stack contains values used by arithmetic, comparison, `PRINT`, `LOAD`, and `STORE` operations.

### `getCallStack()`

Returns the VM call stack:

```java
Stack callStack = vm.getCallStack();
```

This stack contains only return addresses from `CALL` instructions.

### `run()`

Starts or resumes execution until:

- `HALT` stops the VM.
- The PC reaches the end of the bytecode.
- The maximum instruction count is exceeded.
- Invalid VM state or an invalid opcode is encountered.

Execution begins with `running = true` and counts every executed instruction. Reaching `maxSteps` throws:

```text
Maximum instruction count exceeded: <limit>
```

This prevents infinite loops from locking the program.

## Private Validation Methods

### `requireOperandSlot()`

Checks that an instruction with an operand has a value immediately after it in the bytecode:

```text
[PUSH] [operand]
[JMP]  [address]
```

It throws an `IllegalStateException` if the operand position is missing.

### `validateCodeAddress(int address, String operation)`

Validates jump and call targets:

- The target cannot be negative.
- The target cannot be outside the bytecode array.
- The target must be at an even index because instructions use two positions.

Invalid targets throw an `IllegalStateException` describing the operation and address.

### `validateMemoryAddress(int address)`

Checks that a `LOAD` or `STORE` index exists in memory. Negative or out-of-range indexes throw an `IllegalStateException`.

## Instruction Reference

In this VM, every instruction occupies two array entries. The `0` after an instruction without an operand is padding and is ignored.

### `PUSH n`

Opcode: `1`

- Reads `n` from `code[pc + 1]`.
- Pushes `n` onto the operand stack.
- Advances `pc` by `2`.

```text
Before: PUSH 5
Stack:  []
After:  [5]
```

### `POP`

Opcode: `2`

- Removes the top operand.
- Advances `pc` by `2`.

```text
Before: [5, 7]
After:  [5]
```

An empty stack produces a stack-underflow error.

### `ADD`

Opcode: `3`

- Pops `b` and `a` from the operand stack.
- Pushes `a + b`.
- Advances `pc` by `2`.

```text
Before: [5, 7]
After:  [12]
```

### `SUB`

Opcode: `4`

- Pops `b` and `a`.
- Pushes `a - b`.
- Advances `pc` by `2`.

```text
Before: [5, 7]
After:  [-2]
```

### `MUL`

Opcode: `5`

- Pops `b` and `a`.
- Pushes `a * b`.
- Advances `pc` by `2`.

```text
Before: [5, 7]
After:  [35]
```

### `DUP`

Opcode: `6`

- Reads the top operand without removing it.
- Pushes another copy onto the stack.
- Advances `pc` by `2`.

```text
Before: [5]
After:  [5, 5]
```

### `PRINT`

Opcode: `7`

- Pops the top operand.
- Prints it with `System.out.println()`.
- Advances `pc` by `2`.

The printed value is removed from the stack.

### `HALT`

Opcode: `8`

- Sets `running` to `false`.
- Advances `pc` by `2`.
- Ends execution.

### `JMP address`

Opcode: `9`

- Reads `address` from `code[pc + 1]`.
- Validates the address.
- Sets `pc` to `address`.

A jump does not modify the operand stack.

### `JZ address`

Opcode: `10`

- Pops one operand.
- If it equals `0`, sets `pc` to `address`.
- Otherwise, advances `pc` by `2`.

The condition value is consumed by the instruction.

### `JNZ address`

Opcode: `11`

- Pops one operand.
- If it is not `0`, sets `pc` to `address`.
- Otherwise, advances `pc` by `2`.

The condition value is consumed by the instruction.

### `CALL address`

Opcode: `12`

- Reads the target address.
- Pushes `pc + 2` onto the call stack.
- Sets `pc` to the target address.

`pc + 2` is the address of the instruction after `CALL`; it is used as the return position.

### `RET`

Opcode: `13`

- Pops a return address from the call stack.
- Validates it.
- Sets `pc` to that address.

Calling `RET` without a matching `CALL` causes a stack-underflow error.

### `LOAD index`

Opcode: `14`

- Reads `index` from `code[pc + 1]`.
- Validates that the index exists in memory.
- Pushes `memory[index]` onto the operand stack.
- Advances `pc` by `2`.

### `STORE index`

Opcode: `15`

- Reads `index` from `code[pc + 1]`.
- Validates that the index exists in memory.
- Pops one operand.
- Stores the operand in `memory[index]`.
- Advances `pc` by `2`.

## Bytecode Layout Example

```text
Index  Value  Meaning
0      1      PUSH
1      5      operand: 5
2      1      PUSH
3      7      operand: 7
4      3      ADD
5      0      unused padding
6      7      PRINT
7      0      unused padding
8      8      HALT
9      0      unused padding
```

This program calculates `5 + 7` and prints `12`.

## Stack Method Behavior

The VM uses the `VMproject.Stack` class for both operand and call stacks.

| Method | Behavior |
|---|---|
| `push(value)` | Adds a value or throws stack overflow |
| `pop()` | Removes and returns the top value or throws stack underflow |
| `peek()` | Returns the top value without removing it |
| `isEmpty()` | Returns whether the stack is empty |
| `size()` | Returns the number of values in the stack |
| `clear()` | Removes every value by resetting the top index |

## Error Conditions

The VM can report clear errors for:

- A missing operand.
- A jump, call, or return address outside bytecode.
- A jump target that is not an instruction index.
- A memory index outside memory bounds.
- Operand stack overflow or underflow.
- Call stack overflow or underflow.
- Unknown opcodes.
- Infinite or excessively long execution through `maxSteps`.
- A program counter outside the bytecode array.
