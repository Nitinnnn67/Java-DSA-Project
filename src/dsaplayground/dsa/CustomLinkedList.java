package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Doubly Linked List implementation with head/tail pointers and index operations.
 */
public class CustomLinkedList<T> {
    public static final class Node<T> {
        public T value;
        public Node<T> prev;
        public Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size = 0;

    public void insertHead(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) {
            head = tail = node;
        } else {
            node.next = head;
            head.prev = node;
            head = node;
        }
        size++;
    }

    public void insertTail(T value) {
        Node<T> node = new Node<>(value);
        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }
        size++;
    }

    public boolean insertAt(int index, T value) {
        if (index < 0 || index > size) {
            return false;
        }
        if (index == 0) {
            insertHead(value);
            return true;
        }
        if (index == size) {
            insertTail(value);
            return true;
        }
        Node<T> curr = nodeAt(index);
        Node<T> node = new Node<>(value);
        Node<T> prev = curr.prev;
        prev.next = node;
        node.prev = prev;
        node.next = curr;
        curr.prev = node;
        size++;
        return true;
    }

    public T deleteHead() {
        if (head == null) {
            return null;
        }
        T val = head.value;
        head = head.next;
        if (head != null) {
            head.prev = null;
        } else {
            tail = null;
        }
        size--;
        return val;
    }

    public T deleteTail() {
        if (tail == null) {
            return null;
        }
        T val = tail.value;
        tail = tail.prev;
        if (tail != null) {
            tail.next = null;
        } else {
            head = null;
        }
        size--;
        return val;
    }

    public int deleteValue(T value) {
        Node<T> curr = head;
        int idx = 0;
        while (curr != null) {
            if ((value == null && curr.value == null) || (value != null && value.equals(curr.value))) {
                unlink(curr);
                return idx;
            }
            curr = curr.next;
            idx++;
        }
        return -1;
    }

    private void unlink(Node<T> node) {
        if (node == head) {
            deleteHead();
            return;
        }
        if (node == tail) {
            deleteTail();
            return;
        }
        node.prev.next = node.next;
        node.next.prev = node.prev;
        size--;
    }

    public int indexOf(T value) {
        Node<T> curr = head;
        int idx = 0;
        while (curr != null) {
            if ((value == null && curr.value == null) || (value != null && value.equals(curr.value))) {
                return idx;
            }
            curr = curr.next;
            idx++;
        }
        return -1;
    }

    public void reverse() {
        Node<T> curr = head;
        Node<T> temp = null;
        while (curr != null) {
            temp = curr.prev;
            curr.prev = curr.next;
            curr.next = temp;
            curr = curr.prev;
        }
        if (temp != null) {
            tail = head;
            head = temp.prev;
        }
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public Node<T> getHead() {
        return head;
    }

    public Node<T> getTail() {
        return tail;
    }

    public List<T> toList() {
        List<T> list = new ArrayList<>(size);
        Node<T> curr = head;
        while (curr != null) {
            list.add(curr.value);
            curr = curr.next;
        }
        return list;
    }

    private Node<T> nodeAt(int index) {
        Node<T> curr;
        if (index < size / 2) {
            curr = head;
            for (int i = 0; i < index; i++) {
                curr = curr.next;
            }
        } else {
            curr = tail;
            for (int i = size - 1; i > index; i--) {
                curr = curr.prev;
            }
        }
        return curr;
    }
}
