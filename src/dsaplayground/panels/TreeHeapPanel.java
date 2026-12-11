package dsaplayground.panels;

import dsaplayground.dsa.CustomBST;
import dsaplayground.dsa.CustomMaxHeap;
import dsaplayground.ui.Theme;
import dsaplayground.ui.UiHelpers;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Dual-mode Visualizer for Binary Search Tree (BST) and Binary Max-Heap (Priority Queue).
 */
public class TreeHeapPanel extends JPanel {
    private enum Mode { BST, MAX_HEAP }

    private final CustomBST bst = new CustomBST();
    private final CustomMaxHeap heap = new CustomMaxHeap();
    private final Random random = new Random();

    private Mode mode = Mode.BST;
    private final JComboBox<String> modeBox = UiHelpers.createComboBox(
            new String[]{"Binary Search Tree (BST)", "Max-Heap (Priority Queue)"});
    private final JTextField valueField = UiHelpers.createTextField(6);
    private final JSlider speedSlider = UiHelpers.createSpeedSlider();
    private final JTextArea logArea = UiHelpers.createLogArea();
    private final TreeCanvas canvas = new TreeCanvas();
    private final JLabel badge = UiHelpers.createBadge("BST Avg: O(log n)", Theme.ACCENT_CYAN);

    // BST controls container & Heap controls container
    private JPanel bstControls;
    private JPanel heapControls;

    // Animation state
    private Timer animTimer;
    private String statusBanner = "Ready - Insert, Delete, or Animate BST Traversals";
    private String sequenceBanner = "";
    private final Set<Integer> visitedBstValues = new HashSet<>();
    private Integer activeBstValue = null;
    private Color activeBstColor = Theme.ACCENT_AMBER;

    private List<Integer> displayHeap = new ArrayList<>();
    private int heapIdxA = -1;
    private int heapIdxB = -1;

    public TreeHeapPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildToolbar(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(UiHelpers.wrapLogPanel(logArea, "Tree / Heap Log"), BorderLayout.EAST);

        seedBst();
        seedHeap();
        displayHeap = heap.toList();
    }

    private void seedBst() {
        bst.clear();
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80}) {
            bst.insert(v);
        }
        UiHelpers.appendLog(logArea, "Seeded BST with [50, 30, 70, 20, 40, 60, 80]");
    }

    private void seedHeap() {
        heap.clear();
        for (int v : new int[]{45, 20, 65, 15, 35, 80, 50}) {
            heap.insert(v);
        }
    }

    private JPanel buildToolbar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setBackground(Theme.BG_PANEL);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row1.setBackground(Theme.BG_PANEL);

        JLabel modeLbl = new JLabel("Structure:");
        modeLbl.setForeground(Theme.TEXT_PRIMARY);
        modeLbl.setFont(Theme.FONT_SUBTITLE);

        JLabel valLbl = new JLabel("Int Value:");
        valLbl.setForeground(Theme.TEXT_PRIMARY);
        valLbl.setFont(Theme.FONT_SUBTITLE);

        JButton insertBtn = UiHelpers.createButton("Insert", Theme.ACCENT_EMERALD);
        JButton randBtn = UiHelpers.createButton("Random +", Theme.ACCENT_BLUE);
        JButton clearBtn = UiHelpers.createButton("Clear", Theme.BG_CARD);

        insertBtn.addActionListener(e -> onInsert());
        valueField.addActionListener(e -> onInsert());
        randBtn.addActionListener(e -> {
            valueField.setText(String.valueOf(random.nextInt(90) + 10));
            onInsert();
        });
        clearBtn.addActionListener(e -> onClear());

        JLabel spdLbl = new JLabel("Speed:");
        spdLbl.setForeground(Theme.TEXT_MUTED);
        spdLbl.setFont(Theme.FONT_SMALL);

        row1.add(modeLbl);
        row1.add(modeBox);
        row1.add(valLbl);
        row1.add(valueField);
        row1.add(insertBtn);
        row1.add(randBtn);
        row1.add(clearBtn);
        row1.add(spdLbl);
        row1.add(speedSlider);
        row1.add(badge);

        // Row 2 swaps between BST actions and Heap actions
        JPanel row2Holder = new JPanel(new BorderLayout());
        row2Holder.setBackground(Theme.BG_PANEL);

        bstControls = buildBstRow();
        heapControls = buildHeapRow();
        row2Holder.add(bstControls, BorderLayout.CENTER);

        modeBox.addActionListener(e -> {
            stopAnim();
            visitedBstValues.clear();
            activeBstValue = null;
            heapIdxA = -1;
            heapIdxB = -1;
            sequenceBanner = "";
            row2Holder.removeAll();
            if (modeBox.getSelectedIndex() == 0) {
                mode = Mode.BST;
                badge.setText("BST Avg: O(log n)");
                statusBanner = "BST Mode - Left < Root < Right";
                row2Holder.add(bstControls, BorderLayout.CENTER);
            } else {
                mode = Mode.MAX_HEAP;
                displayHeap = heap.toList();
                badge.setText("Heap Insert/Extract: O(log n)");
                statusBanner = "Max-Heap Mode - Parent >= Children";
                row2Holder.add(heapControls, BorderLayout.CENTER);
            }
            row2Holder.revalidate();
            row2Holder.repaint();
            canvas.repaint();
        });

        wrapper.add(row1, BorderLayout.NORTH);
        wrapper.add(row2Holder, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel buildBstRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 2));
        row.setBackground(Theme.BG_PANEL);

        JButton delBtn = UiHelpers.createButton("Delete", Theme.ACCENT_ROSE);
        JButton searchBtn = UiHelpers.createButton("Animate Search", Theme.ACCENT_AMBER);
        JButton inorderBtn = UiHelpers.createButton("Inorder", Theme.ACCENT_CYAN);
        JButton preorderBtn = UiHelpers.createButton("Preorder", Theme.ACCENT_VIOLET);
        JButton postorderBtn = UiHelpers.createButton("Postorder", Theme.ACCENT_VIOLET);
        JButton levelBtn = UiHelpers.createButton("Level-Order (BFS)", Theme.ACCENT_BLUE);
        JButton sampleBtn = UiHelpers.createButton("Reset Sample", Theme.BG_CARD);

        delBtn.addActionListener(e -> onDeleteBst());
        searchBtn.addActionListener(e -> animateSearchBst());
        inorderBtn.addActionListener(e -> animateTraversal("Inorder (L-Root-R)", bst.inorder()));
        preorderBtn.addActionListener(e -> animateTraversal("Preorder (Root-L-R)", bst.preorder()));
        postorderBtn.addActionListener(e -> animateTraversal("Postorder (L-R-Root)", bst.postorder()));
        levelBtn.addActionListener(e -> animateTraversal("Level-Order (Queue BFS)", bst.levelOrder()));
        sampleBtn.addActionListener(e -> {
            stopAnim();
            visitedBstValues.clear();
            activeBstValue = null;
            sequenceBanner = "";
            seedBst();
            statusBanner = "Reset sample BST";
            canvas.repaint();
        });

        row.add(delBtn);
        row.add(searchBtn);
        row.add(inorderBtn);
        row.add(preorderBtn);
        row.add(postorderBtn);
        row.add(levelBtn);
        row.add(sampleBtn);
        return row;
    }

    private JPanel buildHeapRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row.setBackground(Theme.BG_PANEL);

        JButton extractBtn = UiHelpers.createButton("Extract Max (Animate Sift-Down)", Theme.ACCENT_ROSE);
        JButton peekBtn = UiHelpers.createButton("Peek Max", Theme.ACCENT_AMBER);
        JButton sampleBtn = UiHelpers.createButton("Reset Sample Heap", Theme.BG_CARD);

        extractBtn.addActionListener(e -> {
            stopAnim();
            if (heap.isEmpty()) {
                statusBanner = "Heap is empty!";
                canvas.repaint();
                return;
            }
            List<CustomMaxHeap.StepSnapshot> steps = heap.extractMaxWithSteps();
            animateHeapSteps(steps);
        });

        peekBtn.addActionListener(e -> {
            stopAnim();
            Integer max = heap.peek();
            displayHeap = heap.toList();
            heapIdxA = max == null ? -1 : 0;
            heapIdxB = -1;
            statusBanner = max == null ? "Heap is empty" : "Max element at root [0] = " + max;
            UiHelpers.appendLog(logArea, "heap.peek() -> " + max);
            canvas.repaint();
        });

        sampleBtn.addActionListener(e -> {
            stopAnim();
            seedHeap();
            displayHeap = heap.toList();
            heapIdxA = -1;
            heapIdxB = -1;
            statusBanner = "Reset sample Max-Heap: " + displayHeap;
            UiHelpers.appendLog(logArea, "Reset sample Max-Heap");
            canvas.repaint();
        });

        row.add(extractBtn);
        row.add(peekBtn);
        row.add(sampleBtn);
        return row;
    }

    private Integer parseIntInput() {
        String txt = valueField.getText().trim();
        if (txt.isEmpty()) {
            statusBanner = "Enter an integer value first!";
            canvas.repaint();
            return null;
        }
        try {
            int val = Integer.parseInt(txt);
            valueField.setText("");
            return val;
        } catch (NumberFormatException ex) {
            statusBanner = "Invalid integer: '" + txt + "'";
            canvas.repaint();
            return null;
        }
    }

    private void onInsert() {
        stopAnim();
        Integer val = parseIntInput();
        if (val == null) return;

        if (mode == Mode.BST) {
            visitedBstValues.clear();
            sequenceBanner = "";
            if (!bst.insert(val)) {
                statusBanner = val + " already exists in BST (duplicates ignored)";
                UiHelpers.appendLog(logArea, "BST duplicate ignored: " + val);
            } else {
                activeBstValue = val;
                activeBstColor = Theme.ACCENT_EMERALD;
                statusBanner = "Inserted " + val + " into BST (height=" + bst.height() + ")";
                UiHelpers.appendLog(logArea, "bst.insert(" + val + ")");
            }
            canvas.repaint();
        } else {
            List<CustomMaxHeap.StepSnapshot> steps = heap.insertWithSteps(val);
            animateHeapSteps(steps);
        }
    }

    private void onDeleteBst() {
        stopAnim();
        Integer val = parseIntInput();
        if (val == null) return;
        visitedBstValues.clear();
        activeBstValue = null;
        sequenceBanner = "";
        if (bst.delete(val)) {
            statusBanner = "Deleted " + val + " from BST";
            UiHelpers.appendLog(logArea, "bst.delete(" + val + ")");
        } else {
            statusBanner = val + " not found in BST";
            UiHelpers.appendLog(logArea, "bst.delete(" + val + ") -> not found");
        }
        canvas.repaint();
    }

    private void onClear() {
        stopAnim();
        visitedBstValues.clear();
        activeBstValue = null;
        sequenceBanner = "";
        heapIdxA = -1;
        heapIdxB = -1;
        if (mode == Mode.BST) {
            bst.clear();
            statusBanner = "Cleared BST";
            UiHelpers.appendLog(logArea, "Cleared BST");
        } else {
            heap.clear();
            displayHeap = new ArrayList<>();
            statusBanner = "Cleared Max-Heap";
            UiHelpers.appendLog(logArea, "Cleared Max-Heap");
        }
        canvas.repaint();
    }

    private void animateSearchBst() {
        stopAnim();
        Integer target = parseIntInput();
        if (target == null) return;
        List<Integer> path = bst.searchPath(target);
        if (path.isEmpty()) {
            statusBanner = "BST is empty";
            canvas.repaint();
            return;
        }
        visitedBstValues.clear();
        sequenceBanner = "";
        final int[] idx = {0};
        UiHelpers.appendLog(logArea, "BST search(" + target + ")...");
        animTimer = new Timer(speedSlider.getValue(), e -> {
            int curr = path.get(idx[0]);
            activeBstValue = curr;
            visitedBstValues.add(curr);
            if (curr == target) {
                activeBstColor = Theme.ACCENT_EMERALD;
                statusBanner = "FOUND " + target + " in " + (idx[0] + 1) + " comparison(s)!";
                UiHelpers.appendLog(logArea, "Found " + target + " along path " + path);
                ((Timer) e.getSource()).stop();
            } else if (idx[0] == path.size() - 1) {
                activeBstColor = Theme.ACCENT_ROSE;
                statusBanner = target + " NOT FOUND (stopped at " + curr + ")";
                UiHelpers.appendLog(logArea, target + " not found; visited " + path);
                ((Timer) e.getSource()).stop();
            } else {
                activeBstColor = Theme.ACCENT_AMBER;
                statusBanner = "Comparing " + target + (target < curr ? " < " : " > ") + curr;
            }
            idx[0]++;
            canvas.repaint();
        });
        animTimer.setInitialDelay(0);
        animTimer.start();
    }

    private void animateTraversal(String name, List<Integer> order) {
        stopAnim();
        if (order.isEmpty()) {
            statusBanner = "BST is empty";
            canvas.repaint();
            return;
        }
        visitedBstValues.clear();
        activeBstValue = null;
        List<Integer> soFar = new ArrayList<>();
        final int[] idx = {0};
        UiHelpers.appendLog(logArea, "Running " + name + "...");

        animTimer = new Timer(speedSlider.getValue(), e -> {
            if (idx[0] >= order.size()) {
                ((Timer) e.getSource()).stop();
                activeBstValue = null;
                statusBanner = name + " complete!";
                UiHelpers.appendLog(logArea, name + " -> " + order);
                canvas.repaint();
                return;
            }
            int val = order.get(idx[0]++);
            activeBstValue = val;
            activeBstColor = Theme.ACCENT_EMERALD;
            visitedBstValues.add(val);
            soFar.add(val);
            statusBanner = name + " -> visiting " + val;
            sequenceBanner = "Order: " + soFar;
            canvas.repaint();
        });
        animTimer.setInitialDelay(0);
        animTimer.start();
    }

    private void animateHeapSteps(List<CustomMaxHeap.StepSnapshot> steps) {
        if (steps.isEmpty()) return;
        final int[] idx = {0};
        animTimer = new Timer(speedSlider.getValue(), e -> {
            if (idx[0] >= steps.size()) {
                ((Timer) e.getSource()).stop();
                heapIdxA = -1;
                heapIdxB = -1;
                displayHeap = heap.toList();
                statusBanner = "Heap operation complete (size=" + displayHeap.size() + ")";
                canvas.repaint();
                return;
            }
            CustomMaxHeap.StepSnapshot snap = steps.get(idx[0]++);
            displayHeap = snap.heapState;
            heapIdxA = snap.indexA;
            heapIdxB = snap.indexB;
            statusBanner = snap.description;
            UiHelpers.appendLog(logArea, snap.description);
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

    private final class TreeCanvas extends JPanel {
        TreeCanvas() {
            setBackground(Theme.BG_PANEL);
            setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            UiHelpers.enableAntialiasing(g2);

            g2.setFont(Theme.FONT_SUBTITLE);
            g2.setColor(Theme.ACCENT_CYAN);
            g2.drawString(statusBanner, 20, 28);

            if (!sequenceBanner.isEmpty()) {
                g2.setFont(Theme.FONT_MONO);
                g2.setColor(Theme.ACCENT_AMBER);
                g2.drawString(sequenceBanner, 20, 50);
            }

            if (mode == Mode.BST) {
                drawBst(g2);
            } else {
                drawHeap(g2);
            }
        }

        private void drawBst(Graphics2D g2) {
            CustomBST.TreeNode root = bst.getRoot();
            if (root == null) {
                g2.setFont(Theme.FONT_TITLE);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("BST is Empty", getWidth() / 2 - 65, getHeight() / 2);
                return;
            }
            int initialSpread = Math.max(80, getWidth() / 4);
            drawBstNode(g2, root, getWidth() / 2, 95, initialSpread);
        }

        private void drawBstNode(Graphics2D g2, CustomBST.TreeNode node, int x, int y, int spread) {
            int nextSpread = Math.max(32, spread / 2);
            int childY = y + 72;

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Theme.BORDER);
            if (node.left != null) {
                g2.drawLine(x, y, x - spread, childY);
                drawBstNode(g2, node.left, x - spread, childY, nextSpread);
            }
            if (node.right != null) {
                g2.drawLine(x, y, x + spread, childY);
                drawBstNode(g2, node.right, x + spread, childY, nextSpread);
            }

            int r = 21;
            Color fill = Theme.BG_CARD;
            if (activeBstValue != null && activeBstValue == node.value) {
                fill = activeBstColor;
            } else if (visitedBstValues.contains(node.value)) {
                fill = Theme.ACCENT_BLUE;
            }

            g2.setColor(fill);
            g2.fillOval(x - r, y - r, r * 2, r * 2);
            g2.setColor(Color.WHITE);
            g2.drawOval(x - r, y - r, r * 2, r * 2);

            g2.setFont(Theme.FONT_MONO);
            String txt = String.valueOf(node.value);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(txt, x - fm.stringWidth(txt) / 2, y + fm.getAscent() / 2 - 2);
        }

        private void drawHeap(Graphics2D g2) {
            if (displayHeap.isEmpty()) {
                g2.setFont(Theme.FONT_TITLE);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("Max-Heap is Empty", getWidth() / 2 - 90, getHeight() / 2);
                return;
            }
            drawHeapNode(g2, 0, getWidth() / 2, 90, Math.max(80, getWidth() / 4));

            // Draw array representation at the bottom
            int arrayY = getHeight() - 78;
            g2.setFont(Theme.FONT_SUBTITLE);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("Underlying Array (parent=(i-1)/2, left=2i+1, right=2i+2):", 20, arrayY - 12);

            int cellW = 48;
            int cellH = 36;
            int x = 20;
            for (int i = 0; i < displayHeap.size(); i++) {
                boolean hl = (i == heapIdxA || i == heapIdxB);
                g2.setColor(hl ? Theme.ACCENT_AMBER : (i == 0 ? Theme.ACCENT_BLUE : Theme.BG_CARD));
                g2.fillRoundRect(x, arrayY, cellW, cellH, 8, 8);
                g2.setColor(Color.WHITE);
                g2.drawRoundRect(x, arrayY, cellW, cellH, 8, 8);

                g2.setFont(Theme.FONT_MONO);
                String val = String.valueOf(displayHeap.get(i));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(val, x + (cellW - fm.stringWidth(val)) / 2, arrayY + 23);

                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("[" + i + "]", x + 15, arrayY + cellH + 14);
                x += cellW + 8;
            }
        }

        private void drawHeapNode(Graphics2D g2, int idx, int x, int y, int spread) {
            if (idx >= displayHeap.size()) return;
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int nextSpread = Math.max(30, spread / 2);
            int childY = y + 68;

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Theme.BORDER);
            if (left < displayHeap.size()) {
                g2.drawLine(x, y, x - spread, childY);
                drawHeapNode(g2, left, x - spread, childY, nextSpread);
            }
            if (right < displayHeap.size()) {
                g2.drawLine(x, y, x + spread, childY);
                drawHeapNode(g2, right, x + spread, childY, nextSpread);
            }

            int r = 20;
            boolean hl = (idx == heapIdxA || idx == heapIdxB);
            Color fill = hl ? Theme.ACCENT_AMBER : (idx == 0 ? Theme.ACCENT_BLUE : Theme.BG_CARD);
            g2.setColor(fill);
            g2.fillOval(x - r, y - r, r * 2, r * 2);
            g2.setColor(Color.WHITE);
            g2.drawOval(x - r, y - r, r * 2, r * 2);

            g2.setFont(Theme.FONT_MONO);
            String txt = String.valueOf(displayHeap.get(idx));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(txt, x - fm.stringWidth(txt) / 2, y + fm.getAscent() / 2 - 2);
        }
    }
}
