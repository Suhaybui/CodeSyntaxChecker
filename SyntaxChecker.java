import java.util.EmptyStackException;

interface Stack<E> {
    void push(E e);
    E pop();
    E peek();
    boolean isEmpty();
    int size();
}

class ArrayStack<E> implements Stack<E> {
    private Object[] data;
    private int top;

    public ArrayStack(int capacity) {
        if (capacity < 1) capacity = 16;
        data = new Object[capacity];
        top = 0;
    }

    public void push(E e) {
        ensureCapacity(top + 1);
        data[top++] = e;
    }

    @SuppressWarnings("unchecked")
    public E pop() {
        if (isEmpty()) throw new EmptyStackException();
        E val = (E) data[--top];
        data[top] = null;
        return val;
    }

    @SuppressWarnings("unchecked")
    public E peek() {
        if (isEmpty()) throw new EmptyStackException();
        return (E) data[top - 1];
    }

    public boolean isEmpty() {
        return top == 0;
    }

    public int size() {
        return top;
    }

    private void ensureCapacity(int needed) {
        if (needed <= data.length) return;
        int newCap = Math.max(data.length * 2, needed);
        Object[] nd = new Object[newCap];
        System.arraycopy(data, 0, nd, 0, top);
        data = nd;
    }
}

public class SyntaxChecker {

    public static boolean isBalanced(String line) {
        if (line == null) return true;

        Stack<Character> buffer = new ArrayStack<>(Math.max(16, line.length()));

        boolean inString = false;
        boolean inChar = false;
        boolean escaping = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (inString) {
                if (escaping) { escaping = false; continue; }
                if (c == '\\') { escaping = true; continue; }
                if (c == '"')  { inString = false; }
                continue;
            }
            if (inChar) {
                if (escaping) { escaping = false; continue; }
                if (c == '\\') { escaping = true; continue; }
                if (c == '\'') { inChar = false; }
                continue;
            }
            if (c == '"')  { inString = true;  continue; }
            if (c == '\'') { inChar = true;    continue; }

            if (c == '(' || c == '{' || c == '[') {
                buffer.push(c);
            } else if (c == ')' || c == '}' || c == ']') {
                if (buffer.isEmpty()) return false;
                char open = buffer.pop();
                if (!isMatchingPair(open, c)) return false;
            }
        }

        return buffer.isEmpty();
    }

    private static boolean isMatchingPair(char open, char close) {
        return (open == '(' && close == ')') ||
               (open == '{' && close == '}') ||
               (open == '[' && close == ']');
    }

    public static void main(String[] args) {
        String line1 = "public static void main(String[] args) { ... }";
        String line2 = "int x = (5 + [a * 2]);";
        String line3 = "System.out.println('Hello');)";
        String line4 = "List list = new ArrayList<{String>();";
        String line5 = "if (x > 0) {";
        String line6 = "System.out.println(\"Hello {World}\");";
        String line7 = "char c = '{'; int[] a = new int[3];";

        System.out.println("Line 1 is balanced: " + isBalanced(line1));
        System.out.println("Line 2 is balanced: " + isBalanced(line2));
        System.out.println("Line 3 is balanced: " + isBalanced(line3));
        System.out.println("Line 4 is balanced: " + isBalanced(line4));
        System.out.println("Line 5 is balanced: " + isBalanced(line5));
        System.out.println("Line 6 is balanced: " + isBalanced(line6));
        System.out.println("Line 7 is balanced: " + isBalanced(line7));
    }
}
