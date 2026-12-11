package dsaplayground.panels;

import dsaplayground.dsa.CustomLinkedList;
import dsaplayground.ui.Theme;
import dsaplayground.ui.UiHelpers;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import java.util.List;

/**
 * Interactive Doubly Linked List Visualizer supporting Head/Tail/Index insertion,
 * deletion, animated linear search, and in-place pointer reversal.
 */
public class LinkedListPanel extends JPanel {
    private final CustomLinkedList<String> list = new CustomLinkedList<>();

    private final JTextField valueField = UiHelpers.createTextField(6);
    private final JTextField indexField = UiHelpers.createTextField(3);
    private final JSlider speedSlider = UiHelpers.createSpeedSlider();
    private final JTextArea logArea = UiHelpers.createLogArea();
    private final ListCanvas canvas = new ListCanvas();

    private int highlightedIndex = -1;
    private Color highlightColor = Theme.ACCENT_CYAN;
    private String statusBanner = "Ready - Doubly Linked List with HEAD & TAIL pointers";
    private Timer animTimer;

    public LinkedListPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildToolbar(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(UiHelpers.wrapLogPanel(logArea, "Linked List Log"), BorderLayout.EAST);

        list.insertTail("12");
        list.insertTail("34");
        list.insertTail("56");
        list.insertTail("78");
        UiHelpers.appendLog(logArea, "Initialized Doubly Linked List: 12 <-> 34 <-> 56 <-> 78");
    }

    private JPanel buildToolbar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setBackground(Theme.BG_PANEL);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 2));
        row1.setBackground(Theme.BG_PANEL);

        JLabel valLbl = new JLabel("Val:");
        valLbl.setForeground(Theme.TEXT_PRIMARY);
        valLbl.setFont(Theme.FONT_SUBTITLE);

        JLabel idxLbl = new JLabel("Idx:");
        idxLbl.setForeground(Theme.TEXT_PRIMARY);
        idxLbl.setFont(Theme.FONT_SUBTITLE);

        JButton insHead = UiHelpers.createButton("Insert Head", Theme.ACCENT_EMERALD);
        JButton insTail = UiHelpers.createButton("Insert Tail", Theme.ACCENT_BLUE);
        JButton insAt = UiHelpers.createButton("Insert @ Idx", Theme.ACCENT_VIOLET);
        JButton delVal = UiHelpers.createButton("Delete Val", Theme.ACCENT_ROSE);
        JButton searchBtn = UiHelpers.createButton("Animate Search", Theme.ACCENT_AMBER);
        JButton revBtn = UiHelpers.createButton("Reverse", Theme.ACCENT_CYAN);
        JButton clearBtn = UiHelpers.createButton("Clear", Theme.BG_CARD);

        insHead.addActionListener(e -> {
            stopAnim();
            String v = readValue();
            if (v == null) return;
            list.insertHead(v);
            highlightedIndex = 0;
            highlightColor = Theme.ACCENT_EMERALD;
            statusBanner = "Inserted '" + v + "' at HEAD (O(1))";
            UiHelpers.appendLog(logArea, "insertHead(" + v + ") -> size=" + list.size());
            canvas.repaint();
        });

        insTail.addActionListener(e -> {
            stopAnim();
            String v = readValue();
            if (v == null) return;
            list.insertTail(v);
            highlightedIndex = list.size() - 1;
            highlightColor = Theme.ACCENT_BLUE;
            statusBanner = "Inserted '" + v + "' at TAIL (O(1))";
            UiHelpers.appendLog(logArea, "insertTail(" + v + ") -> size=" + list.size());
            canvas.repaint();
        });

        insAt.addActionListener(e -> {
            stopAnim();
            String v = readValue();
            if (v == null) return;
            int idx;
            try {
                idx = Integer.parseInt(indexField.getText().trim());
            } catch (NumberFormatException ex) {
                statusBanner = "Enter a valid integer index!";
                canvas.repaint();
                return;
            }
            if (!list.insertAt(idx, v)) {
                statusBanner = "Invalid index " + idx + " (valid: 0.." + list.size() + ")";
                canvas.repaint();
                return;
            }
            highlightedIndex = idx;
            highlightColor = Theme.ACCENT_VIOLET;
            statusBanner = "Inserted '" + v + "' at index " + idx;
            UiHelpers.appendLog(logArea, "insertAt(" + idx + ", " + v + ")");
            canvas.repaint();
        });

        delVal.addActionListener(e -> {
            stopAnim();
            String v = readValue();
            if (v == null) return;
            int removedIdx = list.deleteValue(v);
            if (removedIdx == -1) {
                highlightedIndex = -1;
                statusBanner = "Value '" + v + "' not found in list";
                UiHelpers.appendLog(logArea, "deleteValue(" + v + ") -> not found");
            } else {
                highlightedIndex = Math.min(removedIdx, list.size() - 1);
                highlightColor = Theme.ACCENT_ROSE;
                statusBanner = "Deleted '" + v + "' from index " + removedIdx;
                UiHelpers.appendLog(logArea, "deleteValue(" + v + ") removed at index " + removedIdx);
            }
            canvas.repaint();
        });

        searchBtn.addActionListener(e -> animateSearch());

        revBtn.addActionListener(e -> {
            stopAnim();
            list.reverse();
            highlightedIndex = -1;
            statusBanner = "Reversed Doubly Linked List in-place (O(n))";
            UiHelpers.appendLog(logArea, "reverse() -> " + list.toList());
            canvas.repaint();
        });

        clearBtn.addActionListener(e -> {
            stopAnim();
            list.clear();
            highlightedIndex = -1;
            statusBanner = "Cleared list";
            UiHelpers.appendLog(logArea, "Cleared list");
            canvas.repaint();
        });

        row1.add(valLbl);
        row1.add(valueField);
        row1.add(idxLbl);
        row1.add(indexField);
        row1.add(insHead);
        row1.add(insTail);
        row1.add(insAt);
        row1.add(delVal);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row2.setBackground(Theme.BG_PANEL);
        JLabel spdLbl = new JLabel("Speed:");
        spdLbl.setForeground(Theme.TEXT_MUTED);
        spdLbl.setFont(Theme.FONT_SMALL);
        JLabel badge = UiHelpers.createBadge("Head/Tail: O(1) | Search: O(n)", Theme.ACCENT_CYAN);

        row2.add(searchBtn);
        row2.add(revBtn);
        row2.add(clearBtn);
        row2.add(spdLbl);
        row2.add(speedSlider);
        row2.add(badge);

        wrapper.add(row1, BorderLayout.NORTH);
        wrapper.add(row2, BorderLayout.SOUTH);
        return wrapper;
    }

    private String readValue() {
        String v = valueField.getText().trim();
        if (v.isEmpty()) {
            statusBanner = "Enter a value first!";
            canvas.repaint();
            return null;
        }
        if (v.length() > 6) v = v.substring(0, 6);
        valueField.setText("");
        return v;
    }

    private void animateSearch() {
        stopAnim();
        String target = valueField.getText().trim();
        if (target.isEmpty()) {
            statusBanner = "Enter a value in 'Val' box to search!";
            canvas.repaint();
            return;
        }
        List<String> items = list.toList();
        if (items.isEmpty()) {
            statusBanner = "List is empty!";
            canvas.repaint();
            return;
        }

        final int[] idx = {0};
        UiHelpers.appendLog(logArea, "Searching for '" + target + "'...");
        animTimer = new Timer(speedSlider.getValue(), e -> {
            if (idx[0] >= items.size()) {
                ((Timer) e.getSource()).stop();
                highlightedIndex = -1;
                statusBanner = "'" + target + "' not found after traversing " + items.size() + " node(s)";
                UiHelpers.appendLog(logArea, "Search ended: '" + target + "' not found");
                canvas.repaint();
                return;
            }
            highlightedIndex = idx[0];
            String curr = items.get(idx[0]);
            if (curr.equals(target)) {
                ((Timer) e.getSource()).stop();
                highlightColor = Theme.ACCENT_EMERALD;
                statusBanner = "FOUND '" + target + "' at index " + idx[0] + "!";
                UiHelpers.appendLog(logArea, "Found '" + target + "' at index " + idx[0]);
            } else {
                highlightColor = Theme.ACCENT_AMBER;
                statusBanner = "Visiting index " + idx[0] + " (" + curr + " != " + target + ")";
            }
            idx[0]++;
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

    private final class ListCanvas extends JPanel {
        ListCanvas() {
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

            List<String> items = list.toList();
            if (items.isEmpty()) {
                g2.setFont(Theme.FONT_TITLE);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("HEAD -> null <- TAIL", getWidth() / 2 - 110, getHeight() / 2);
                return;
            }

            int nodeW = 92;
            int nodeH = 48;
            int gap = 36;
            int perRow = Math.max(1, (getWidth() - 60) / (nodeW + gap));
            int startX = 32;
            int startY = 105;
            int rowSpacing = 120;

            for (int i = 0; i < items.size(); i++) {
                int row = i / perRow;
                int col = i % perRow;
                int x = startX + col * (nodeW + gap);
                int y = startY + row * rowSpacing;

                Color fill = (i == highlightedIndex) ? highlightColor : Theme.BG_CARD;
                g2.setColor(fill);
                g2.fillRoundRect(x, y, nodeW, nodeH, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(x, y, nodeW, nodeH, 10, 10);

                // Prev/Val/Next divider lines
                g2.setColor(Theme.BORDER);
                g2.drawLine(x + 20, y, x + 20, y + nodeH);
                g2.drawLine(x + nodeW - 20, y, x + nodeW - 20, y + nodeH);

                g2.setFont(Theme.FONT_MONO);
                g2.setColor(Color.WHITE);
                String val = items.get(i);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(val, x + 20 + (nodeW - 40 - fm.stringWidth(val)) / 2,
                        y + (nodeH + fm.getAscent() - fm.getDescent()) / 2);

                // Index label underneath
                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("idx " + i, x + 32, y + nodeH + 16);

                // HEAD / TAIL badges above
                if (i == 0) {
                    g2.setColor(Theme.ACCENT_EMERALD);
                    g2.setFont(Theme.FONT_SUBTITLE);
                    g2.drawString("HEAD", x + 26, y - 10);
                }
                if (i == items.size() - 1) {
                    g2.setColor(Theme.ACCENT_AMBER);
                    g2.setFont(Theme.FONT_SUBTITLE);
                    g2.drawString("TAIL", x + 28, i == 0 ? y - 26 : y - 10);
                }

                // Doubly linked arrows to next node
                if (i < items.size() - 1) {
                    g2.setColor(Theme.ACCENT_CYAN);
                    g2.setStroke(new BasicStroke(2f));
                    if (col < perRow - 1) {
                        int x1 = x + nodeW;
                        int x2 = x + nodeW + gap;
                        int yTop = y + 16;
                        int yBot = y + 32;
                        // next ->
                        g2.drawLine(x1, yTop, x2, yTop);
                        g2.drawLine(x2 - 6, yTop - 4, x2, yTop);
                        g2.drawLine(x2 - 6, yTop + 4, x2, yTop);
                        // <- prev
                        g2.drawLine(x1, yBot, x2, yBot);
                        g2.drawLine(x1 + 6, yBot - 4, x1, yBot);
                        g2.drawLine(x1 + 6, yBot + 4, x1, yBot);
                    } else {
                        // Wrap arrow to next row
                        g2.drawLine(x + nodeW / 2, y + nodeH, x + nodeW / 2, y + nodeH + 28);
                        g2.drawLine(x + nodeW / 2, y + nodeH + 28, startX + nodeW / 2, y + nodeH + 28);
                        g2.drawLine(startX + nodeW / 2, y + nodeH + 28, startX + nodeW / 2, y + rowSpacing);
                    }
                }
            }
        }
    }
}
