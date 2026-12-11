package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Binary Max-Heap (Priority Queue) recording step-by-step swap snapshots
 * so sift-up and sift-down operations can be animated in the UI.
 */
public class CustomMaxHeap {
    public static final class StepSnapshot {
        public final List<Integer> heapState;
        public final int indexA;
        public final int indexB;
        public final String description;

        StepSnapshot(List<Integer> heapState, int indexA, int indexB, String description) {
            this.heapState = heapState;
            this.indexA = indexA;
            this.indexB = indexB;
            this.description = description;
        }
    }

    private final List<Integer> heap = new ArrayList<>();

    public List<StepSnapshot> insertWithSteps(int value) {
        List<StepSnapshot> steps = new ArrayList<>();
        heap.add(value);
        int idx = heap.size() - 1;
        steps.add(new StepSnapshot(new ArrayList<>(heap), idx, -1,
                "Inserted " + value + " at index " + idx));

        while (idx > 0) {
            int parent = (idx - 1) / 2;
            steps.add(new StepSnapshot(new ArrayList<>(heap), idx, parent,
                    "Compare child " + heap.get(idx) + " with parent " + heap.get(parent)));
            if (heap.get(idx) > heap.get(parent)) {
                swap(idx, parent);
                steps.add(new StepSnapshot(new ArrayList<>(heap), idx, parent,
                        "Swap " + heap.get(parent) + " up to index " + parent));
                idx = parent;
            } else {
                break;
            }
        }
        return steps;
    }

    public void insert(int value) {
        insertWithSteps(value);
    }

    public List<StepSnapshot> extractMaxWithSteps() {
        List<StepSnapshot> steps = new ArrayList<>();
        if (heap.isEmpty()) {
            return steps;
        }
        int maxVal = heap.get(0);
        int lastIdx = heap.size() - 1;
        if (lastIdx == 0) {
            heap.remove(0);
            steps.add(new StepSnapshot(new ArrayList<>(heap), -1, -1,
                    "Extracted max " + maxVal + "; heap is now empty"));
            return steps;
        }

        heap.set(0, heap.get(lastIdx));
        heap.remove(lastIdx);
        steps.add(new StepSnapshot(new ArrayList<>(heap), 0, -1,
                "Extracted max " + maxVal + "; moved " + heap.get(0) + " to root"));

        int idx = 0;
        int n = heap.size();
        while (true) {
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int largest = idx;

            if (left < n && heap.get(left) > heap.get(largest)) {
                largest = left;
            }
            if (right < n && heap.get(right) > heap.get(largest)) {
                largest = right;
            }
            if (largest != idx) {
                steps.add(new StepSnapshot(new ArrayList<>(heap), idx, largest,
                        "Sift down: swap " + heap.get(idx) + " with larger child " + heap.get(largest)));
                swap(idx, largest);
                steps.add(new StepSnapshot(new ArrayList<>(heap), idx, largest,
                        "Swapped indices " + idx + " and " + largest));
                idx = largest;
            } else {
                break;
            }
        }
        return steps;
    }

    public Integer extractMax() {
        if (heap.isEmpty()) return null;
        int max = heap.get(0);
        extractMaxWithSteps();
        return max;
    }

    public Integer peek() {
        return heap.isEmpty() ? null : heap.get(0);
    }

    public void clear() {
        heap.clear();
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public List<Integer> toList() {
        return new ArrayList<>(heap);
    }

    private void swap(int i, int j) {
        int tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);
    }
}
