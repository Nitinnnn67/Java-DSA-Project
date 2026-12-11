package dsaplayground.dsa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Custom Weighted Graph (Adjacency List) supporting interactive node coordinates
 * and step-by-step animated BFS, DFS (iterative Stack), and Dijkstra Shortest Path.
 */
public class CustomGraph {
    public static final class GraphNode {
        public final int id;
        public final String label;
        public int x;
        public int y;

        public GraphNode(int id, String label, int x, int y) {
            this.id = id;
            this.label = label;
            this.x = x;
            this.y = y;
        }
    }

    public static final class Edge {
        public final int from;
        public final int to;
        public final int weight;

        public Edge(int from, int to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    public static final class TraversalStep {
        public final int currentNodeId;
        public final Set<Integer> visited;
        public final List<Integer> frontier;
        public final List<Integer> resultOrder;
        public final List<Edge> activeEdges;
        public final Map<Integer, Integer> distances;
        public final List<Integer> finalPath;
        public final String message;

        public TraversalStep(
                int currentNodeId,
                Set<Integer> visited,
                List<Integer> frontier,
                List<Integer> resultOrder,
                List<Edge> activeEdges,
                Map<Integer, Integer> distances,
                List<Integer> finalPath,
                String message) {
            this.currentNodeId = currentNodeId;
            this.visited = new HashSet<>(visited);
            this.frontier = new ArrayList<>(frontier);
            this.resultOrder = new ArrayList<>(resultOrder);
            this.activeEdges = new ArrayList<>(activeEdges);
            this.distances = distances == null ? Collections.emptyMap() : new HashMap<>(distances);
            this.finalPath = finalPath == null ? Collections.emptyList() : new ArrayList<>(finalPath);
            this.message = message;
        }
    }

    private final Map<Integer, GraphNode> nodes = new LinkedHashMap<>();
    private final Map<Integer, List<Edge>> adj = new LinkedHashMap<>();
    private int nextId = 0;

    public GraphNode addNode(String label, int x, int y) {
        int id = nextId++;
        GraphNode node = new GraphNode(id, label, x, y);
        nodes.put(id, node);
        adj.put(id, new ArrayList<>());
        return node;
    }

    public boolean addUndirectedEdge(int u, int v, int weight) {
        if (!nodes.containsKey(u) || !nodes.containsKey(v) || u == v || weight <= 0) {
            return false;
        }
        // Replace existing edge weight if already present
        removeEdgeBetween(u, v);
        adj.get(u).add(new Edge(u, v, weight));
        adj.get(v).add(new Edge(v, u, weight));
        return true;
    }

    public void removeEdgeBetween(int u, int v) {
        List<Edge> listU = adj.get(u);
        if (listU != null) {
            listU.removeIf(e -> e.to == v);
        }
        List<Edge> listV = adj.get(v);
        if (listV != null) {
            listV.removeIf(e -> e.to == u);
        }
    }

    public void clear() {
        nodes.clear();
        adj.clear();
        nextId = 0;
    }

    public Map<Integer, GraphNode> getNodes() {
        return nodes;
    }

    public List<Edge> getNeighbors(int id) {
        return adj.getOrDefault(id, Collections.emptyList());
    }

    public List<Edge> getAllUniqueEdges() {
        List<Edge> edges = new ArrayList<>();
        for (Map.Entry<Integer, List<Edge>> entry : adj.entrySet()) {
            int u = entry.getKey();
            for (Edge e : entry.getValue()) {
                if (u < e.to) {
                    edges.add(e);
                }
            }
        }
        return edges;
    }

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

    /**
     * Dijkstra's Shortest Path using a Min-PriorityQueue.
     */
    public List<TraversalStep> dijkstraSteps(int startId, int targetId) {
        List<TraversalStep> steps = new ArrayList<>();
        if (!nodes.containsKey(startId) || !nodes.containsKey(targetId)) return steps;

        Map<Integer, Integer> dist = new HashMap<>();
        Map<Integer, Integer> prev = new HashMap<>();
        for (Integer id : nodes.keySet()) {
            dist.put(id, Integer.MAX_VALUE);
        }
        dist.put(startId, 0);

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{startId, 0});

        Set<Integer> settled = new HashSet<>();
        List<Integer> order = new ArrayList<>();
        List<Edge> relaxedEdges = new ArrayList<>();

        steps.add(new TraversalStep(startId, settled, pqIds(pq), order, relaxedEdges, dist, null,
                "Init Dijkstra: dist[" + nodes.get(startId).label + "] = 0"));

        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int u = top[0];
            int d = top[1];
            if (settled.contains(u)) continue;

            settled.add(u);
            order.add(u);
            steps.add(new TraversalStep(u, settled, pqIds(pq), order, relaxedEdges, dist, null,
                    "Settle " + nodes.get(u).label + " with shortest dist = " + d));

            if (u == targetId) {
                break;
            }

            for (Edge e : getNeighbors(u)) {
                if (settled.contains(e.to)) continue;
                int newDist = d + e.weight;
                if (newDist < dist.get(e.to)) {
                    dist.put(e.to, newDist);
                    prev.put(e.to, u);
                    pq.offer(new int[]{e.to, newDist});
                    relaxedEdges.add(e);
                    steps.add(new TraversalStep(u, settled, pqIds(pq), order, relaxedEdges, dist, null,
                            "Relax edge " + nodes.get(u).label + " -> " + nodes.get(e.to).label
                                    + " (new dist = " + newDist + ")"));
                }
            }
        }

        List<Integer> path = reconstructPath(prev, startId, targetId, dist.get(targetId));
        String finalMsg = path.isEmpty()
                ? "No path from " + nodes.get(startId).label + " to " + nodes.get(targetId).label
                : "Shortest path cost = " + dist.get(targetId);

        steps.add(new TraversalStep(-1, settled, Collections.emptyList(), order, relaxedEdges, dist, path, finalMsg));
        return steps;
    }

    private List<Integer> pqIds(PriorityQueue<int[]> pq) {
        List<int[]> copy = new ArrayList<>(pq);
        copy.sort(Comparator.comparingInt(a -> a[1]));
        List<Integer> ids = new ArrayList<>(copy.size());
        for (int[] pair : copy) {
            ids.add(pair[0]);
        }
        return ids;
    }

    private List<Integer> reconstructPath(Map<Integer, Integer> prev, int start, int target, int totalDist) {
        if (totalDist == Integer.MAX_VALUE) {
            return Collections.emptyList();
        }
        List<Integer> path = new ArrayList<>();
        Integer curr = target;
        while (curr != null) {
            path.add(curr);
            if (curr == start) break;
            curr = prev.get(curr);
        }
        Collections.reverse(path);
        if (path.isEmpty() || path.get(0) != start) {
            return Collections.emptyList();
        }
        return path;
    }

    public void loadCampusPreset() {
        clear();
        GraphNode gate = addNode("A", 110, 180);
        GraphNode library = addNode("B", 250, 80);
        GraphNode lab = addNode("C", 250, 290);
        GraphNode cafe = addNode("D", 420, 120);
        GraphNode hostel = addNode("E", 420, 270);
        GraphNode audi = addNode("F", 580, 190);

        addUndirectedEdge(gate.id, library.id, 4);
        addUndirectedEdge(gate.id, lab.id, 2);
        addUndirectedEdge(library.id, lab.id, 1);
        addUndirectedEdge(library.id, cafe.id, 5);
        addUndirectedEdge(lab.id, hostel.id, 8);
        addUndirectedEdge(lab.id, cafe.id, 3);
        addUndirectedEdge(cafe.id, hostel.id, 2);
        addUndirectedEdge(cafe.id, audi.id, 6);
        addUndirectedEdge(hostel.id, audi.id, 3);
    }

    public void loadGridPreset() {
        clear();
        int cols = 4;
        int rows = 3;
        int startX = 120;
        int startY = 85;
        int dx = 145;
        int dy = 115;
        int[][] ids = new int[rows][cols];
        char label = 'A';
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                ids[r][c] = addNode(String.valueOf(label++), startX + c * dx, startY + r * dy).id;
            }
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (c + 1 < cols) addUndirectedEdge(ids[r][c], ids[r][c + 1], (r + c) % 4 + 2);
                if (r + 1 < rows) addUndirectedEdge(ids[r][c], ids[r + 1][c], (r * 2 + c) % 5 + 1);
            }
        }
    }
}
