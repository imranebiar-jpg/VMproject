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
    @Override
    public String toString() {
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i <= top; i++) {
        if (i > 0) sb.append(", ");
        sb.append(stack[i]);
    }
    return sb.append("]").toString();
}
    // Returns a copy of the contents, bottom first, top last (same order as toString) for ui
    public int[] toArray() {
        return java.util.Arrays.copyOf(stack, top + 1);
    }
    public void clear() {
        top = -1;
    }
}