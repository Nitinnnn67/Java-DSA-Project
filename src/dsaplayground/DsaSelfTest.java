package dsaplayground;

import dsaplayground.dsa.CustomBST;
import dsaplayground.dsa.CustomGraph;
import dsaplayground.dsa.CustomLinkedList;
import dsaplayground.dsa.CustomMaxHeap;
import dsaplayground.dsa.CustomQueue;
import dsaplayground.dsa.CustomStack;
import dsaplayground.dsa.ExpressionEvaluator;

import java.util.Arrays;
import java.util.List;

/**
 * Standalone verification suite for all custom DSA implementations.
 */
public class DsaSelfTest {
    private static void check(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Test failed: " + msg);
        }
    }

    public static void main(String[] args) {
        testStackAndExpressions();
        testCircularQueue();
        testDoublyLinkedList();
        testBst();
        testMaxHeap();
        testGraph();
        System.out.println("ALL DSA TESTS PASSED!");
    }

    private static void testStackAndExpressions() {
        CustomStack<Integer> s = new CustomStack<>(3);
        check(s.isEmpty(), "stack initially empty");
        check(s.push(10) && s.push(20) && s.push(30), "push up to capacity");
        check(!s.push(40) && s.isFull(), "overflow rejected");
        check(s.peek() == 30, "peek top");
        check(s.pop() == 30 && s.pop() == 20 && s.pop() == 10, "LIFO pop order");
        check(s.pop() == null && s.isEmpty(), "underflow returns null");

        List<ExpressionEvaluator.Step> steps = ExpressionEvaluator.infixToPostfixSteps("3 + 4 * (2 - 1)");
        String postfix = steps.get(steps.size() - 1).postfixSoFar;
        check("3 4 2 1 - * +".equals(postfix), "infix to postfix: " + postfix);
        Double result = ExpressionEvaluator.evaluatePostfix(postfix);
        check(result != null && Math.abs(result - 7.0) < 1e-6, "postfix evaluation == 7");
    }

    private static void testCircularQueue() {
        CustomQueue<String> q = new CustomQueue<>(3);
        check(q.enqueue("A") && q.enqueue("B") && q.enqueue("C"), "enqueue 3");
        check(!q.enqueue("D") && q.isFull(), "queue full");
        check("A".equals(q.dequeue()), "dequeue A");
        check(q.enqueue("D"), "wrap-around enqueue D");
        check(q.getRearIndex() == 0, "rear wrapped to index 0");
        check(Arrays.asList("B", "C", "D").equals(q.toLogicalList()), "logical order after wrap");
        check("B".equals(q.dequeue()) && "C".equals(q.dequeue()) && "D".equals(q.dequeue()), "drain FIFO");
        check(q.isEmpty() && q.dequeue() == null, "queue empty");
    }

    private static void testDoublyLinkedList() {
        CustomLinkedList<Integer> list = new CustomLinkedList<>();
        list.insertTail(20);
        list.insertHead(10);
        list.insertTail(40);
        check(list.insertAt(2, 30), "insertAt middle");
        check(Arrays.asList(10, 20, 30, 40).equals(list.toList()), "list elements");
        check(list.indexOf(30) == 2, "indexOf 30");
        list.reverse();
        check(Arrays.asList(40, 30, 20, 10).equals(list.toList()), "reversed list");
        check(list.deleteValue(30) == 1, "deleteValue 30");
        check(Arrays.asList(40, 20, 10).equals(list.toList()), "after deleteValue");
    }

    private static void testBst() {
        CustomBST bst = new CustomBST();
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80}) {
            check(bst.insert(v), "insert " + v);
        }
        check(!bst.insert(50), "duplicate ignored");
        check(Arrays.asList(20, 30, 40, 50, 60, 70, 80).equals(bst.inorder()), "inorder sorted");
        check(Arrays.asList(50, 30, 70, 20, 40, 60, 80).equals(bst.levelOrder()), "level order");
        check(bst.contains(40) && !bst.contains(99), "contains check");
        check(bst.delete(30) && bst.delete(50), "delete 1-child/2-child nodes");
        check(Arrays.asList(20, 40, 60, 70, 80).equals(bst.inorder()), "inorder after deletes");
    }

    private static void testMaxHeap() {
        CustomMaxHeap heap = new CustomMaxHeap();
        for (int v : new int[]{10, 45, 20, 90, 35}) {
            heap.insert(v);
        }
        check(heap.peek() == 90, "max at root");
        check(heap.extractMax() == 90, "extract 90");
        check(heap.extractMax() == 45, "extract 45");
        check(heap.extractMax() == 35, "extract 35");
        check(heap.extractMax() == 20, "extract 20");
        check(heap.extractMax() == 10, "extract 10");
        check(heap.isEmpty(), "heap drained");
    }

    private static void testGraph() {
        CustomGraph g = new CustomGraph();
        g.loadCampusPreset();
        List<CustomGraph.TraversalStep> bfs = g.bfsSteps(0);
        List<CustomGraph.TraversalStep> dfs = g.dfsSteps(0);
        List<CustomGraph.TraversalStep> dijk = g.dijkstraSteps(0, 5);
        check(bfs.get(bfs.size() - 1).resultOrder.size() == 6, "BFS visits all 6 nodes");
        check(dfs.get(dfs.size() - 1).resultOrder.size() == 6, "DFS visits all 6 nodes");
        CustomGraph.TraversalStep lastDijk = dijk.get(dijk.size() - 1);
        check(lastDijk.distances.get(5) == 10, "Shortest path A->F cost == 10 (A->C->B? A-2-C-1-B-5-D-2-E-3-F = 13; A-2-C-3-D-2-E-3-F = 10)");
        check(Arrays.asList(0, 2, 3, 4, 5).equals(lastDijk.finalPath), "Shortest path nodes A->C->D->E->F");
    }
}
