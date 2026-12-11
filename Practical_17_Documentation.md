# Practical 17: DSA Mini Project Documentation

**Name :** `[Your Name]`  
**Roll No. :** `[Your Roll No.]`  

---

## 1. Title of Project

**Java DSA Visualizer Playground** — An Interactive Desktop Visualizer for Core Data Structures and Algorithms using Java Swing.

---

## 2. Problem Statement

Understanding Data Structures and Algorithms (DSA) solely through static textbook diagrams or console text makes it difficult for students to trace how pointers, indices, recursion/iteration states, and graph frontiers evolve step by step during execution. For instance:
- How `TOP` moves and how operator precedence works when converting an infix expression to postfix using a **Stack**.
- How `FRONT` and `REAR` wrap around inside a fixed-capacity **Circular Queue** using modular arithmetic.
- How `prev` and `next` node links rewire during insertion, deletion, and in-place reversal in a **Doubly Linked List**.
- How **Binary Search Tree** traversals (`Inorder`, `Preorder`, `Postorder`, `Level-Order`) and **Max-Heap** sift-up/sift-down swaps maintain structural invariants.
- How **BFS**, **DFS**, and **Dijkstra's Shortest Path** explore nodes, manage their frontier (Queue / Stack / Priority Queue), and relax edge weights.

Therefore, there is a need for an interactive, dependency-free Java GUI application where every data structure is implemented from scratch and every operation can be triggered, logged, and visually animated in real time.

---

## 3. Data Structure Concepts Used

All core structures in this project are custom-implemented in `dsaplayground.dsa`:

| Sr. No. | Data Structure / Algorithm | Implementation Class | Key Concepts & Operations | Time Complexity |
| :--- | :--- | :--- | :--- | :--- |
| 1 | **Stack (LIFO)** | `CustomStack<T>` | Array-backed stack with `top` pointer, `push`, `pop`, `peek`, overflow & underflow detection | `O(1)` per operation |
| 2 | **Expression Evaluation (Stack Application)** | `ExpressionEvaluator` | Shunting-Yard Infix-to-Postfix conversion & postfix evaluation using `CustomStack` | `O(n)` |
| 3 | **Circular Queue (FIFO)** | `CustomQueue<T>` | Fixed-size ring buffer using `(index + 1) % capacity` wrap-around for `enqueue`, `dequeue`, `peek` | `O(1)` per operation |
| 4 | **Doubly Linked List** | `CustomLinkedList<T>` | Bidirectional nodes (`prev`, `next`) with `head` & `tail` pointers; insert/delete at head/tail/index, linear search, in-place reversal | Head/Tail: `O(1)`, Search/Reverse: `O(n)` |
| 5 | **Binary Search Tree (BST)** | `CustomBST` | Ordered binary tree (`left < root < right`); insert, delete (0/1/2 children via inorder successor), search path tracking, DFS traversals, and BFS Level-Order (`CustomQueue`) | Avg Search/Insert: `O(log n)`, Traversals: `O(n)` |
| 6 | **Binary Max-Heap (Priority Queue)** | `CustomMaxHeap` | Array-mapped complete binary tree (`parent=(i-1)/2`, `left=2i+1`, `right=2i+2`); animated sift-up on `insert` & sift-down on `extractMax` | Insert/Extract: `O(log n)`, Peek: `O(1)` |
| 7 | **Weighted Graph & Pathfinding** | `CustomGraph` | Adjacency list (`Map<Integer, List<Edge>>`); **BFS** (`CustomQueue`), iterative **DFS** (`CustomStack`), and **Dijkstra's Shortest Path** (`PriorityQueue` min-heap + path reconstruction) | BFS/DFS: `O(V + E)`, Dijkstra: `O((V + E) log V)` |

---

## 4. Objectives

1. **Custom From-Scratch Implementation:** Implement Stack, Circular Queue, Doubly Linked List, Binary Search Tree, Max-Heap, and Weighted Graph without relying on built-in `java.util` collection wrappers for the core structures.
2. **Real-Time Visual Learning:** Render clear, anti-aliased `Graphics2D` diagrams showing pointers (`TOP`, `FRONT`, `REAR`, `HEAD`, `TAIL`), tree links, heap arrays, and graph edge weights.
3. **Step-by-Step Algorithm Animation:** Animate complex multi-step algorithms (Infix-to-Postfix, Linked List search, BST traversals, Heapify swaps, BFS, DFS, and Dijkstra) with an adjustable speed slider and live operation log.
4. **Interactive Experimentation:** Allow users to enter custom values, insert/delete/search interactively, create custom graph nodes and weighted edges by clicking the canvas, or load preset networks.
5. **Clean Modular Architecture & Testing:** Separate pure DSA logic (`dsaplayground.dsa`), UI theme/helpers (`dsaplayground.ui`), and Swing visualizer panels (`dsaplayground.panels`), verified via an automated test suite (`DsaSelfTest.java`).

---

## 5. Coding

Below are the core custom DSA implementations and application entry classes. *(Full GUI panel and helper classes are located in `src/dsaplayground/panels/` and `src/dsaplayground/ui/`.)*

### 5.1 `CustomStack.java` (`src/dsaplayground/dsa/CustomStack.java`)

```java
package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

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

    public boolean isEmpty() { return top == -1; }
    public boolean isFull() { return top == data.length - 1; }
    public int size() { return top + 1; }
    public int capacity() { return data.length; }

    @SuppressWarnings("unchecked")
    public List<T> toList() {
        List<T> list = new ArrayList<>(size());
        for (int i = 0; i <= top; i++) {
            list.add((T) data[i]);
        }
        return list;
    }
}
```

### 5.2 `CustomQueue.java` (`src/dsaplayground/dsa/CustomQueue.java`)

```java
package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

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
        return isEmpty() ? null : (T) slots[front];
    }

    public boolean isEmpty() { return size == 0; }
    public boolean isFull() { return size == slots.length; }
    public int size() { return size; }
    public int getFrontIndex() { return isEmpty() ? -1 : front; }
    public int getRearIndex() { return isEmpty() ? -1 : rear; }

    @SuppressWarnings("unchecked")
    public List<T> toLogicalList() {
        List<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            result.add((T) slots[(front + i) % slots.length]);
        }
        return result;
    }
}
```

### 5.3 `CustomLinkedList.java` (`src/dsaplayground/dsa/CustomLinkedList.java`)

```java
package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

public class CustomLinkedList<T> {
    public static final class Node<T> {
        public T value;
        public Node<T> prev;
        public Node<T> next;
        Node(T value) { this.value = value; }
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
            head = head.next;
            if (head != null) head.prev = null; else tail = null;
        } else if (node == tail) {
            tail = tail.prev;
            if (tail != null) tail.next = null; else head = null;
        } else {
            node.prev.next = node.next;
            node.next.prev = node.prev;
        }
        size--;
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

    public List<T> toList() {
        List<T> list = new ArrayList<>(size);
        for (Node<T> curr = head; curr != null; curr = curr.next) {
            list.add(curr.value);
        }
        return list;
    }
}
```

### 5.4 `CustomBST.java` (`src/dsaplayground/dsa/CustomBST.java`)

```java
package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

public class CustomBST {
    public static final class TreeNode {
        public int value;
        public TreeNode left, right;
        TreeNode(int value) { this.value = value; }
    }

    private TreeNode root;
    private int size = 0;

    public boolean insert(int value) {
        if (root == null) {
            root = new TreeNode(value);
            size++;
            return true;
        }
        TreeNode curr = root;
        while (true) {
            if (value == curr.value) return false;
            if (value < curr.value) {
                if (curr.left == null) { curr.left = new TreeNode(value); size++; return true; }
                curr = curr.left;
            } else {
                if (curr.right == null) { curr.right = new TreeNode(value); size++; return true; }
                curr = curr.right;
            }
        }
    }

    public boolean delete(int value) {
        int before = size;
        root = deleteRec(root, value);
        return size < before;
    }

    private TreeNode deleteRec(TreeNode node, int value) {
        if (node == null) return null;
        if (value < node.value) node.left = deleteRec(node.left, value);
        else if (value > node.value) node.right = deleteRec(node.right, value);
        else {
            if (node.left == null) { size--; return node.right; }
            if (node.right == null) { size--; return node.left; }
            TreeNode succ = node.right;
            while (succ.left != null) succ = succ.left;
            node.value = succ.value;
            node.right = deleteRec(node.right, succ.value);
        }
        return node;
    }

    public List<Integer> levelOrder() {
        List<Integer> res = new ArrayList<>();
        if (root == null) return res;
        CustomQueue<TreeNode> queue = new CustomQueue<>(Math.max(16, size + 2));
        queue.enqueue(root);
        while (!queue.isEmpty()) {
            TreeNode curr = queue.dequeue();
            res.add(curr.value);
            if (curr.left != null) queue.enqueue(curr.left);
            if (curr.right != null) queue.enqueue(curr.right);
        }
        return res;
    }
}
```

### 5.5 `CustomMaxHeap.java` (`src/dsaplayground/dsa/CustomMaxHeap.java`)

```java
package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

public class CustomMaxHeap {
    private final List<Integer> heap = new ArrayList<>();

    public void insert(int value) {
        heap.add(value);
        int idx = heap.size() - 1;
        while (idx > 0) {
            int parent = (idx - 1) / 2;
            if (heap.get(idx) > heap.get(parent)) {
                swap(idx, parent);
                idx = parent;
            } else {
                break;
            }
        }
    }

    public Integer extractMax() {
        if (heap.isEmpty()) return null;
        int max = heap.get(0);
        int lastIdx = heap.size() - 1;
        if (lastIdx == 0) {
            heap.remove(0);
            return max;
        }
        heap.set(0, heap.get(lastIdx));
        heap.remove(lastIdx);

        int idx = 0, n = heap.size();
        while (true) {
            int left = 2 * idx + 1, right = 2 * idx + 2, largest = idx;
            if (left < n && heap.get(left) > heap.get(largest)) largest = left;
            if (right < n && heap.get(right) > heap.get(largest)) largest = right;
            if (largest != idx) {
                swap(idx, largest);
                idx = largest;
            } else {
                break;
            }
        }
        return max;
    }

    private void swap(int i, int j) {
        int tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);
    }
}
```

### 5.6 `CustomGraph.java` — BFS & DFS (`src/dsaplayground/dsa/CustomGraph.java`)

```java
    /**
     * Breadth-First Search using CustomQueue.
     */
    public List<TraversalStep> bfsSteps(int startId) {
        List<TraversalStep> steps = new ArrayList<>();
        if (!nodes.containsKey(startId)) return steps;

        CustomQueue<Integer> queue = new CustomQueue<>(Math.max(16, nodes.size() * 2));
        Set<Integer> visited = new HashSet<>();
        List<Integer> order = new ArrayList<>();
        List<Edge> treeEdges = new ArrayList<>();

        visited.add(startId);
        queue.enqueue(startId);
        steps.add(new TraversalStep(startId, visited, queue.toLogicalList(), order, treeEdges, null, null,
                "Enqueue start node " + nodes.get(startId).label));

        while (!queue.isEmpty()) {
            int curr = queue.dequeue();
            order.add(curr);
            steps.add(new TraversalStep(curr, visited, queue.toLogicalList(), order, treeEdges, null, null,
                    "Dequeue & visit " + nodes.get(curr).label));

            List<Edge> neighbors = new ArrayList<>(getNeighbors(curr));
            neighbors.sort(Comparator.comparingInt(e -> e.to));
            for (Edge e : neighbors) {
                if (!visited.contains(e.to)) {
                    visited.add(e.to);
                    queue.enqueue(e.to);
                    treeEdges.add(e);
                    steps.add(new TraversalStep(curr, visited, queue.toLogicalList(), order, treeEdges, null, null,
                            "Discover " + nodes.get(e.to).label + " from " + nodes.get(curr).label + " -> Enqueue"));
                }
            }
        }
        steps.add(new TraversalStep(-1, visited, Collections.emptyList(), order, treeEdges, null, null,
                "BFS complete! Visited " + order.size() + " node(s)."));
        return steps;
    }

    /**
     * Iterative Depth-First Search using CustomStack.
     */
    public List<TraversalStep> dfsSteps(int startId) {
        List<TraversalStep> steps = new ArrayList<>();
        if (!nodes.containsKey(startId)) return steps;

        CustomStack<Integer> stack = new CustomStack<>(Math.max(32, nodes.size() * 4));
        Set<Integer> visited = new HashSet<>();
        List<Integer> order = new ArrayList<>();
        List<Edge> activeEdges = new ArrayList<>();
        Map<Integer, Integer> parent = new HashMap<>();

        stack.push(startId);
        steps.add(new TraversalStep(startId, visited, stack.toList(), order, activeEdges, null, null,
                "Push start node " + nodes.get(startId).label + " onto Stack"));

        while (!stack.isEmpty()) {
            int curr = stack.pop();
            if (visited.contains(curr)) {
                continue;
            }
            visited.add(curr);
            order.add(curr);
            if (parent.containsKey(curr)) {
                int p = parent.get(curr);
                activeEdges.add(new Edge(p, curr, 1));
            }
            steps.add(new TraversalStep(curr, visited, stack.toList(), order, activeEdges, null, null,
                    "Pop & visit " + nodes.get(curr).label));

            List<Edge> neighbors = new ArrayList<>(getNeighbors(curr));
            neighbors.sort((a, b) -> Integer.compare(b.to, a.to));
            for (Edge e : neighbors) {
                if (!visited.contains(e.to)) {
                    parent.put(e.to, curr);
                    stack.push(e.to);
                    steps.add(new TraversalStep(curr, visited, stack.toList(), order, activeEdges, null, null,
                            "Push neighbor " + nodes.get(e.to).label + " onto Stack"));
                }
            }
        }
        steps.add(new TraversalStep(-1, visited, Collections.emptyList(), order, activeEdges, null, null,
                "DFS complete! Visited " + order.size() + " node(s)."));
        return steps;
    }
```

*(Complete `dijkstraSteps`, `ExpressionEvaluator`, `MainFrame`, and Swing panels are in `src/dsaplayground/`.)*

### 5.7 `Main.java` (`src/dsaplayground/Main.java`)

```java
package dsaplayground;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
```

---

## 6. Screenshots

### 6.1 Stack & Expression Evaluator Visualizer
![Stack Visualizer](docs/screenshots/01_stack_visualizer.png)

### 6.2 Circular Queue (Ring Buffer + Logical FIFO Strip)
![Circular Queue Visualizer](docs/screenshots/02_circular_queue.png)

### 6.3 Doubly Linked List Visualizer
![Doubly Linked List Visualizer](docs/screenshots/03_doubly_linked_list.png)

### 6.4 Binary Search Tree & Max-Heap Visualizer
![BST and Max-Heap Visualizer](docs/screenshots/04_bst_and_max_heap.png)

### 6.5 Weighted Graph & Pathfinding (BFS / DFS / Dijkstra)
![Graph and Pathfinding Visualizer](docs/screenshots/05_graph_pathfinding.png)
