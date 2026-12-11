package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom generic Circular Queue implementation (FIFO) using a fixed-size ring buffer.
 * Exposes front, rear, and raw slots so the visualizer can display wrap-around behavior.
 */
public class CustomQueue<T> {
    private final Object[] slots;
    private int front = 0;
    private int rear = -1;
    private int size = 0;

    public CustomQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.slots = new Object[capacity];
    }

    public boolean enqueue(T value) {
        if (isFull()) {
            return false;
        }
        rear = (rear + 1) % slots.length;
        slots[rear] = value;
        size++;
        return true;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            return null;
        }
        T val = (T) slots[front];
        slots[front] = null;
        front = (front + 1) % slots.length;
        size--;
        if (size == 0) {
            front = 0;
            rear = -1;
        }
        return val;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return (T) slots[front];
    }

    public void clear() {
        for (int i = 0; i < slots.length; i++) {
            slots[i] = null;
        }
        front = 0;
        rear = -1;
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == slots.length;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return slots.length;
    }

    public int getFrontIndex() {
        return isEmpty() ? -1 : front;
    }

    public int getRearIndex() {
        return isEmpty() ? -1 : rear;
    }

    @SuppressWarnings("unchecked")
    public T getSlot(int index) {
        return (T) slots[index];
    }

    @SuppressWarnings("unchecked")
    public List<T> toLogicalList() {
        List<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            result.add((T) slots[(front + i) % slots.length]);
        }
        return result;
    }
}
