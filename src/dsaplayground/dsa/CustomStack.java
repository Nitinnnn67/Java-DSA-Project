package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom generic array-backed Stack implementation (LIFO).
 * Supports fixed capacity for clear visual overflow demonstration.
 */
public class CustomStack<T> {
    private final Object[] data;
    private int top = -1;

    public CustomStack(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.data = new Object[capacity];
    }

    public boolean push(T value) {
        if (isFull()) {
            return false;
        }
        data[++top] = value;
        return true;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) {
            return null;
        }
        T val = (T) data[top];
        data[top--] = null;
        return val;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return (T) data[top];
    }

    public void clear() {
        for (int i = 0; i <= top; i++) {
            data[i] = null;
        }
        top = -1;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == data.length - 1;
    }

    public int size() {
        return top + 1;
    }

    public int capacity() {
        return data.length;
    }

    @SuppressWarnings("unchecked")
    public List<T> toList() {
        List<T> list = new ArrayList<>(size());
        for (int i = 0; i <= top; i++) {
            list.add((T) data[i]);
        }
        return list;
    }
}
