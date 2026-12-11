package dsaplayground.panels;

import dsaplayground.dsa.CustomGraph;
import dsaplayground.ui.Theme;
import dsaplayground.ui.UiHelpers;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Interactive Weighted Graph & Pathfinding Visualizer:
 * Supports clicking to add/connect nodes, preset networks, and animated BFS, DFS, and Dijkstra.
 */
public class GraphPanel extends JPanel {
    private enum ClickMode { ADD_NODE, CONNECT_EDGE }

    private final CustomGraph graph = new CustomGraph();
    private final JComboBox<String> algoBox = UiHelpers.createComboBox(new String[]{
            "BFS (CustomQueue)",
            "DFS (CustomStack)",
            "Dijkstra Shortest Path (PriorityQueue)"
    });
    private final JComboBox<String> startBox = UiHelpers.createComboBox(new String[]{});
    private final JComboBox<String> targetBox = UiHelpers.createComboBox(new String[]{});
    private final JComboBox<String> modeBox = UiHelpers.createComboBox(new String[]{
            "Click Canvas: Add Node",
            "Click 2 Nodes: Add Edge"
    });
    private final JSlider speedSlider = UiHelpers.createSpeedSlider();
    private final JTextArea logArea = UiHelpers.createLogArea();
    private final GraphCanvas canvas = new GraphCanvas();

    private ClickMode clickMode = ClickMode.ADD_NODE;
    private Integer pendingConnectNodeId = null;
    private Timer animTimer;
    private CustomGraph.TraversalStep currentStep = null;
    private String statusBanner = "Ready - Pick an algorithm & click Run, or edit the graph!";

    public GraphPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildToolbar(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(UiHelpers.wrapLogPanel(logArea, "Graph Traversal Log"), BorderLayout.EAST);

        graph.loadCampusPreset();
        refreshNodeSelectors();
        UiHelpers.appendLog(logArea, "Loaded Campus Network preset (6 nodes, 9 weighted edges)");
    }

    private JPanel buildToolbar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setBackground(Theme.BG_PANEL);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 2));
        row1.setBackground(Theme.BG_PANEL);

        JLabel algoLbl = new JLabel("Algo:");
        algoLbl.setForeground(Theme.TEXT_PRIMARY);
        algoLbl.setFont(Theme.FONT_SUBTITLE);

        JLabel startLbl = new JLabel("Start:");
        startLbl.setForeground(Theme.TEXT_PRIMARY);
        startLbl.setFont(Theme.FONT_SUBTITLE);

        JLabel targetLbl = new JLabel("Target:");
        targetLbl.setForeground(Theme.TEXT_PRIMARY);
        targetLbl.setFont(Theme.FONT_SUBTITLE);

        JButton runBtn = UiHelpers.createButton("Run Algorithm", Theme.ACCENT_EMERALD);
        JButton resetAnimBtn = UiHelpers.createButton("Reset Highlights", Theme.BG_CARD);
        JLabel badge = UiHelpers.createBadge("BFS/DFS: O(V+E) | Dijkstra: O((V+E)logV)", Theme.ACCENT_CYAN);

        runBtn.addActionListener(e -> runSelectedAlgorithm());
        resetAnimBtn.addActionListener(e -> {
            stopAnim();
            currentStep = null;
            statusBanner = "Highlights cleared";
            canvas.repaint();
        });

        row1.add(algoLbl);
        row1.add(algoBox);
        row1.add(startLbl);
        row1.add(startBox);
        row1.add(targetLbl);
        row1.add(targetBox);
        row1.add(runBtn);
        row1.add(resetAnimBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 2));
        row2.setBackground(Theme.BG_PANEL);

        modeBox.addActionListener(e -> {
            pendingConnectNodeId = null;
            clickMode = modeBox.getSelectedIndex() == 0 ? ClickMode.ADD_NODE : ClickMode.CONNECT_EDGE;
            statusBanner = clickMode == ClickMode.ADD_NODE
                    ? "Click empty canvas space to add a node"
                    : "Click first node, then second node to add a weighted edge";
            canvas.repaint();
        });

        JButton campusBtn = UiHelpers.createButton("Campus Preset", Theme.ACCENT_BLUE);
        JButton gridBtn = UiHelpers.createButton("Grid Preset", Theme.ACCENT_VIOLET);
        JButton clearBtn = UiHelpers.createButton("Clear Graph", Theme.ACCENT_ROSE);

        campusBtn.addActionListener(e -> {
            stopAnim();
            currentStep = null;
            pendingConnectNodeId = null;
            graph.loadCampusPreset();
            refreshNodeSelectors();
            statusBanner = "Loaded Campus Network preset";
            UiHelpers.appendLog(logArea, "Loaded Campus Network preset");
            canvas.repaint();
        });

        gridBtn.addActionListener(e -> {
            stopAnim();
            currentStep = null;
            pendingConnectNodeId = null;
            graph.loadGridPreset();
            refreshNodeSelectors();
            statusBanner = "Loaded 4x3 Weighted Grid preset";
            UiHelpers.appendLog(logArea, "Loaded 4x3 Grid preset");
            canvas.repaint();
        });

        clearBtn.addActionListener(e -> {
            stopAnim();
            currentStep = null;
            pendingConnectNodeId = null;
            graph.clear();
            refreshNodeSelectors();
            statusBanner = "Graph cleared - click canvas to add nodes";
            UiHelpers.appendLog(logArea, "Cleared graph");
            canvas.repaint();
        });

        JLabel spdLbl = new JLabel("Speed:");
        spdLbl.setForeground(Theme.TEXT_MUTED);
        spdLbl.setFont(Theme.FONT_SMALL);

        row2.add(modeBox);
        row2.add(campusBtn);
        row2.add(gridBtn);
        row2.add(clearBtn);
        row2.add(spdLbl);
        row2.add(speedSlider);
        row2.add(badge);

        wrapper.add(row1, BorderLayout.NORTH);
        wrapper.add(row2, BorderLayout.SOUTH);
        return wrapper;
    }

    private void refreshNodeSelectors() {
        startBox.removeAllItems();
        targetBox.removeAllItems();
        for (CustomGraph.GraphNode node : graph.getNodes().values()) {
            String item = node.id + ": " + node.label;
            startBox.addItem(item);
            targetBox.addItem(item);
        }
        if (targetBox.getItemCount() > 1) {
            targetBox.setSelectedIndex(targetBox.getItemCount() - 1);
        }
    }

    private Integer parseSelectedNodeId(JComboBox<String> box) {
        Object sel = box.getSelectedItem();
        if (sel == null) return null;
        String text = sel.toString();
        int colon = text.indexOf(':');
        return colon > 0 ? Integer.parseInt(text.substring(0, colon)) : null;
    }

    private void runSelectedAlgorithm() {
        stopAnim();
        Integer startId = parseSelectedNodeId(startBox);
        Integer targetId = parseSelectedNodeId(targetBox);
        if (startId == null) {
            statusBanner = "Add at least one node first!";
            canvas.repaint();
            return;
        }

        int choice = algoBox.getSelectedIndex();
        List<CustomGraph.TraversalStep> steps;
        if (choice == 0) {
            steps = graph.bfsSteps(startId);
            UiHelpers.appendLog(logArea, "--- Running BFS from " + graph.getNodes().get(startId).label + " ---");
        } else if (choice == 1) {
            steps = graph.dfsSteps(startId);
            UiHelpers.appendLog(logArea, "--- Running DFS from " + graph.getNodes().get(startId).label + " ---");
        } else {
            if (targetId == null) return;
            steps = graph.dijkstraSteps(startId, targetId);
            UiHelpers.appendLog(logArea, "--- Running Dijkstra: "
                    + graph.getNodes().get(startId).label + " -> "
                    + graph.getNodes().get(targetId).label + " ---");
        }

        if (steps.isEmpty()) return;

        final int[] idx = {0};
        animTimer = new Timer(speedSlider.getValue(), e -> {
            if (idx[0] >= steps.size()) {
                ((Timer) e.getSource()).stop();
                return;
            }
            currentStep = steps.get(idx[0]++);
            statusBanner = currentStep.message;
            UiHelpers.appendLog(logArea, currentStep.message);
            canvas.repaint();
        });
        animTimer.setInitialDelay(0);
        animTimer.start();
    }

    private void stopAnim() {
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
    }

    private String nextAutoLabel() {
        int count = graph.getNodes().size();
        if (count < 26) {
            return String.valueOf((char) ('A' + count));
        }
        return "N" + count;
    }

    private final class GraphCanvas extends JPanel {
        private static final int NODE_R = 22;

        GraphCanvas() {
            setBackground(Theme.BG_PANEL);
            setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    handleCanvasClick(e.getX(), e.getY());
                }
            });
        }

        private void handleCanvasClick(int x, int y) {
            CustomGraph.GraphNode hit = findNodeAt(x, y);
            if (clickMode == ClickMode.ADD_NODE) {
                if (hit != null) {
                    statusBanner = "Too close to node " + hit.label + "!";
                    repaint();
                    return;
                }
                stopAnim();
                currentStep = null;
                CustomGraph.GraphNode added = graph.addNode(nextAutoLabel(), x, y);
                refreshNodeSelectors();
                statusBanner = "Added node " + added.label;
                UiHelpers.appendLog(logArea, "Added node " + added.label + " at (" + x + ", " + y + ")");
                repaint();
            } else {
                if (hit == null) {
                    pendingConnectNodeId = null;
                    statusBanner = "Click an existing node to start an edge";
                    repaint();
                    return;
                }
                if (pendingConnectNodeId == null) {
                    pendingConnectNodeId = hit.id;
                    statusBanner = "Selected " + hit.label + " - now click destination node";
                    repaint();
                } else if (pendingConnectNodeId == hit.id) {
                    pendingConnectNodeId = null;
                    statusBanner = "Cancelled edge selection";
                    repaint();
                } else {
                    String input = JOptionPane.showInputDialog(GraphPanel.this,
                            "Edge weight between " + graph.getNodes().get(pendingConnectNodeId).label
                                    + " and " + hit.label + ":", "4");
                    if (input != null) {
                        try {
                            int w = Integer.parseInt(input.trim());
                            if (w > 0) {
                                stopAnim();
                                currentStep = null;
                                graph.addUndirectedEdge(pendingConnectNodeId, hit.id, w);
                                UiHelpers.appendLog(logArea, "Added edge "
                                        + graph.getNodes().get(pendingConnectNodeId).label
                                        + " <-> " + hit.label + " (w=" + w + ")");
                                statusBanner = "Edge added with weight " + w;
                            } else {
                                statusBanner = "Weight must be positive!";
                            }
                        } catch (NumberFormatException ex) {
                            statusBanner = "Invalid integer weight!";
                        }
                    }
                    pendingConnectNodeId = null;
                    repaint();
                }
            }
        }

        private CustomGraph.GraphNode findNodeAt(int x, int y) {
            for (CustomGraph.GraphNode node : graph.getNodes().values()) {
                int dx = node.x - x;
                int dy = node.y - y;
                if (dx * dx + dy * dy <= (NODE_R + 8) * (NODE_R + 8)) {
                    return node;
                }
            }
            return null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            UiHelpers.enableAntialiasing(g2);

            g2.setFont(Theme.FONT_SUBTITLE);
            g2.setColor(Theme.ACCENT_CYAN);
            g2.drawString(statusBanner, 18, 26);

            // Build fast lookup sets for path edges
            Set<String> pathEdgeKeys = new HashSet<>();
            if (currentStep != null && currentStep.finalPath.size() >= 2) {
                List<Integer> p = currentStep.finalPath;
                for (int i = 0; i < p.size() - 1; i++) {
                    int u = Math.min(p.get(i), p.get(i + 1));
                    int v = Math.max(p.get(i), p.get(i + 1));
                    pathEdgeKeys.add(u + "-" + v);
                }
            }

            Set<String> activeEdgeKeys = new HashSet<>();
            if (currentStep != null) {
                for (CustomGraph.Edge ae : currentStep.activeEdges) {
                    int u = Math.min(ae.from, ae.to);
                    int v = Math.max(ae.from, ae.to);
                    activeEdgeKeys.add(u + "-" + v);
                }
            }

            Map<Integer, CustomGraph.GraphNode> nodes = graph.getNodes();

            // Draw edges
            for (CustomGraph.Edge edge : graph.getAllUniqueEdges()) {
                CustomGraph.GraphNode a = nodes.get(edge.from);
                CustomGraph.GraphNode b = nodes.get(edge.to);
                if (a == null || b == null) continue;

                String key = Math.min(edge.from, edge.to) + "-" + Math.max(edge.from, edge.to);
                if (pathEdgeKeys.contains(key)) {
                    g2.setColor(Theme.ACCENT_EMERALD);
                    g2.setStroke(new BasicStroke(4.2f));
                } else if (activeEdgeKeys.contains(key)) {
                    g2.setColor(Theme.ACCENT_AMBER);
                    g2.setStroke(new BasicStroke(2.8f));
                } else {
                    g2.setColor(Theme.BORDER);
                    g2.setStroke(new BasicStroke(2f));
                }
                g2.drawLine(a.x, a.y, b.x, b.y);

                // Edge weight pill
                int mx = (a.x + b.x) / 2;
                int my = (a.y + b.y) / 2;
                g2.setColor(Theme.BG_DARK);
                g2.fillRoundRect(mx - 12, my - 10, 24, 20, 6, 6);
                g2.setColor(Theme.TEXT_MUTED);
                g2.setFont(Theme.FONT_SMALL);
                g2.drawString(String.valueOf(edge.weight), mx - 4, my + 4);
            }

            // Draw nodes
            for (CustomGraph.GraphNode node : nodes.values()) {
                Color fill = Theme.BG_CARD;
                if (pendingConnectNodeId != null && pendingConnectNodeId == node.id) {
                    fill = Theme.ACCENT_VIOLET;
                } else if (currentStep != null) {
                    if (currentStep.finalPath.contains(node.id)) {
                        fill = Theme.ACCENT_EMERALD;
                    } else if (node.id == currentStep.currentNodeId) {
                        fill = Theme.ACCENT_AMBER;
                    } else if (currentStep.visited.contains(node.id)) {
                        fill = Theme.ACCENT_BLUE;
                    } else if (currentStep.frontier.contains(node.id)) {
                        fill = Theme.ACCENT_VIOLET;
                    }
                }

                g2.setColor(fill);
                g2.fillOval(node.x - NODE_R, node.y - NODE_R, NODE_R * 2, NODE_R * 2);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(node.x - NODE_R, node.y - NODE_R, NODE_R * 2, NODE_R * 2);

                g2.setFont(Theme.FONT_MONO);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(node.label, node.x - fm.stringWidth(node.label) / 2,
                        node.y + fm.getAscent() / 2 - 2);

                // Dijkstra distance tag above node
                if (currentStep != null && currentStep.distances.containsKey(node.id)) {
                    int d = currentStep.distances.get(node.id);
                    String dStr = d == Integer.MAX_VALUE ? "inf" : String.valueOf(d);
                    g2.setFont(Theme.FONT_SMALL);
                    g2.setColor(Theme.ACCENT_AMBER);
                    g2.drawString("d=" + dStr, node.x - 14, node.y - NODE_R - 6);
                }
            }

            // Bottom HUD: Frontier & Visit Order
            if (currentStep != null) {
                int hudY = getHeight() - 48;
                g2.setColor(new Color(15, 23, 42, 210));
                g2.fillRoundRect(14, hudY - 10, getWidth() - 28, 48, 8, 8);
                g2.setFont(Theme.FONT_MONO);
                g2.setColor(Theme.ACCENT_VIOLET);
                g2.drawString("Frontier: " + labelsOf(currentStep.frontier), 24, hudY + 10);
                g2.setColor(Theme.ACCENT_EMERALD);
                g2.drawString("Visited Order: " + labelsOf(currentStep.resultOrder), 24, hudY + 29);
            }
        }

        private String labelsOf(List<Integer> ids) {
            if (ids.isEmpty()) return "[]";
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < ids.size(); i++) {
                CustomGraph.GraphNode n = graph.getNodes().get(ids.get(i));
                sb.append(n != null ? n.label : ids.get(i));
                if (i < ids.size() - 1) sb.append(", ");
            }
            sb.append("]");
            return sb.toString();
        }
    }
}
