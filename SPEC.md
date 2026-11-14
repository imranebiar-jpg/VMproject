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