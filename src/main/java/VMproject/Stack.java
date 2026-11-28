package VMproject;
public class Stack {
    private int[] stack;
    private int top;

    public Stack(int size) {
        stack = new int[size];
        top = -1;
    }

    public void push(int value) {
        if (top >= stack.length - 1) {
            throw new IllegalStateException("Stack overflow");
        }
        stack[++top] = value;
    }

    public int pop() {
        if (top < 0) {
            throw new IllegalStateException("Stack underflow");
        }
        return stack[top--];
    }

    public int peek() {
        if (top < 0) {
            throw new IllegalStateException("Stack underflow");
        }
        return stack[top];
    }

    public boolean isEmpty() {
        return top < 0;
    }

    public int size() {
        return top + 1;
    }

    public void clear() {
        top = -1;
    }
}