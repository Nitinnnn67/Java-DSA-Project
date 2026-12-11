package dsaplayground.panels;

import dsaplayground.dsa.CustomQueue;
import dsaplayground.ui.Theme;
import dsaplayground.ui.UiHelpers;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

/**
 * Interactive Circular Queue (Ring Buffer) Visualizer showing both the circular slots
 * with FRONT/REAR wrap-around pointers and the logical FIFO sequence.
 */
public class QueuePanel extends JPanel {
    private static final int CAPACITY = 8;
    private final CustomQueue<String> queue = new CustomQueue<>(CAPACITY);
    private final Random random = new Random();

    private final JTextField valueField = UiHelpers.createTextField(8);
    private final JTextArea logArea = UiHelpers.createLogArea();
    private final QueueCanvas canvas = new QueueCanvas();

    private String statusBanner = "Ready - Enqueue or Dequeue to see Circular Queue wrap-around";
    private int lastModifiedSlot = -1;
    private Color lastColor = Theme.ACCENT_EMERALD;

    public QueuePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildToolbar(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(UiHelpers.wrapLogPanel(logArea, "Queue Operation Log"), BorderLayout.EAST);

        queue.enqueue("A1");
        queue.enqueue("B2");
        queue.enqueue("C3");
        UiHelpers.appendLog(logArea, "Initialized Circular Queue (capacity " + CAPACITY + ") with [A1, B2, C3]");
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setBackground(Theme.BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        JLabel lbl = new JLabel("Value:");
        lbl.setForeground(Theme.TEXT_PRIMARY);
        lbl.setFont(Theme.FONT_SUBTITLE);

        JButton enqBtn = UiHelpers.createButton("Enqueue", Theme.ACCENT_EMERALD);
        JButton deqBtn = UiHelpers.createButton("Dequeue", Theme.ACCENT_ROSE);
        JButton peekBtn = UiHelpers.createButton("Peek Front", Theme.ACCENT_AMBER);
        JButton randBtn = UiHelpers.createButton("Random Enqueue", Theme.ACCENT_BLUE);
        JButton clearBtn = UiHelpers.createButton("Clear", Theme.BG_CARD);
        JLabel badge = UiHelpers.createBadge("Enqueue/Dequeue: O(1) Circular", Theme.ACCENT_CYAN);

        enqBtn.addActionListener(e -> doEnqueue());
        valueField.addActionListener(e -> doEnqueue());
        deqBtn.addActionListener(e -> doDequeue());
        peekBtn.addActionListener(e -> doPeek());
        randBtn.addActionListener(e -> {
            valueField.setText("N" + (random.nextInt(89) + 10));
            doEnqueue();
        });
        clearBtn.addActionListener(e -> {
            queue.clear();
            lastModifiedSlot = -1;
            statusBanner = "Queue cleared (front=0, rear=-1)";
            UiHelpers.appendLog(logArea, "Cleared circular queue");
            canvas.repaint();
        });

        bar.add(lbl);
        bar.add(valueField);
        bar.add(enqBtn);
        bar.add(deqBtn);
        bar.add(peekBtn);
        bar.add(randBtn);
        bar.add(clearBtn);
        bar.add(badge);
        return bar;
    }

    private void doEnqueue() {
        String val = valueField.getText().trim();
        if (val.isEmpty()) {
            statusBanner = "Enter a value to enqueue!";
            canvas.repaint();
            return;
        }
        if (val.length() > 6) val = val.substring(0, 6);
        if (!queue.enqueue(val)) {
            statusBanner = "Queue Full! Capacity (" + CAPACITY + ") reached";
            UiHelpers.appendLog(logArea, "OVERFLOW: queue full, cannot enqueue '" + val + "'");
            canvas.repaint();
            return;
        }
        lastModifiedSlot = queue.getRearIndex();
        lastColor = Theme.ACCENT_EMERALD;
        statusBanner = "Enqueued '" + val + "' at slot [" + lastModifiedSlot + "]";
        UiHelpers.appendLog(logArea, "enqueue(" + val + ") -> slot[" + lastModifiedSlot
                + "], front=" + queue.getFrontIndex() + ", rear=" + queue.getRearIndex());
        valueField.setText("");
        canvas.repaint();
    }

    private void doDequeue() {
        int prevFront = queue.getFrontIndex();
        String val = queue.dequeue();
        if (val == null) {
            lastModifiedSlot = -1;
            statusBanner = "Queue Underflow! Queue is empty";
            UiHelpers.appendLog(logArea, "UNDERFLOW: queue is empty");
        } else {
            lastModifiedSlot = prevFront;
            lastColor = Theme.ACCENT_ROSE;
            statusBanner = "Dequeued '" + val + "' from slot [" + prevFront + "]";
            UiHelpers.appendLog(logArea, "dequeue() -> " + val + " (new front=" + queue.getFrontIndex()
                    + ", rear=" + queue.getRearIndex() + ")");
        }
        canvas.repaint();
    }

    private void doPeek() {
        String val = queue.peek();
        if (val == null) {
            lastModifiedSlot = -1;
            statusBanner = "Queue is empty";
            UiHelpers.appendLog(logArea, "peek() -> null");
        } else {
            lastModifiedSlot = queue.getFrontIndex();
            lastColor = Theme.ACCENT_AMBER;
            statusBanner = "FRONT element is '" + val + "' at slot [" + lastModifiedSlot + "]";
            UiHelpers.appendLog(logArea, "peek() -> " + val);
        }
        canvas.repaint();
    }

    private final class QueueCanvas extends JPanel {
        QueueCanvas() {
            setBackground(Theme.BG_PANEL);
            setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            UiHelpers.enableAntialiasing(g2);

            int w = getWidth();
            int h = getHeight();

            g2.setFont(Theme.FONT_SUBTITLE);
            g2.setColor(Theme.ACCENT_CYAN);
            g2.drawString(statusBanner, 20, 28);

            // Draw circular ring in upper-middle region
            int cx = w / 2;
            int cy = Math.max(190, (h - 140) / 2 + 20);
            int radius = Math.min(w, h - 160) / 3;
            radius = Math.max(105, Math.min(165, radius));

            g2.setColor(new Color(71, 85, 105, 110));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

            // Center metadata
            g2.setFont(Theme.FONT_MONO);
            g2.setColor(Theme.TEXT_PRIMARY);
            String centerInfo = "Size: " + queue.size() + "/" + CAPACITY;
            FontMetrics fmCenter = g2.getFontMetrics();
            g2.drawString(centerInfo, cx - fmCenter.stringWidth(centerInfo) / 2, cy - 8);
            g2.setColor(Theme.TEXT_MUTED);
            String ptrInfo = "F=" + queue.getFrontIndex() + "  R=" + queue.getRearIndex();
            g2.drawString(ptrInfo, cx - fmCenter.stringWidth(ptrInfo) / 2, cy + 14);

            int slotW = 64;
            int slotH = 44;
            int front = queue.getFrontIndex();
            int rear = queue.getRearIndex();

            for (int i = 0; i < CAPACITY; i++) {
                double angle = -Math.PI / 2 + (2 * Math.PI * i) / CAPACITY;
                int sx = (int) (cx + radius * Math.cos(angle)) - slotW / 2;
                int sy = (int) (cy + radius * Math.sin(angle)) - slotH / 2;

                String val = queue.getSlot(i);
                Color bg = val == null ? Theme.BG_INPUT : Theme.BG_CARD;
                if (i == lastModifiedSlot && val != null) {
                    bg = lastColor;
                } else if (i == front && val != null) {
                    bg = Theme.ACCENT_BLUE;
                }

                g2.setColor(bg);
                g2.fillRoundRect(sx, sy, slotW, slotH, 10, 10);
                g2.setColor(val == null ? Theme.BORDER : Color.WHITE);
                g2.setStroke(new BasicStroke(i == front || i == rear ? 2.5f : 1.3f));
                g2.drawRoundRect(sx, sy, slotW, slotH, 10, 10);

                // Slot index label
                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("[" + i + "]", sx + 4, sy - 4);

                // Value text
                g2.setFont(Theme.FONT_MONO);
                g2.setColor(val == null ? Theme.TEXT_MUTED : Color.WHITE);
                String txt = val == null ? "-" : val;
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(txt, sx + (slotW - fm.stringWidth(txt)) / 2,
                        sy + (slotH + fm.getAscent() - fm.getDescent()) / 2);

                // FRONT / REAR tags
                String tag = "";
                if (i == front && i == rear) tag = "F, R";
                else if (i == front) tag = "FRONT";
                else if (i == rear) tag = "REAR";

                if (!tag.isEmpty()) {
                    g2.setFont(Theme.FONT_SMALL);
                    g2.setColor(Theme.ACCENT_AMBER);
                    g2.drawString(tag, sx + 10, sy + slotH + 14);
                }
            }

            // Logical FIFO strip at bottom
            int stripY = h - 85;
            g2.setFont(Theme.FONT_SUBTITLE);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("Logical FIFO Order (Front -> Rear):", 20, stripY - 12);

            List<String> logical = queue.toLogicalList();
            int x = 20;
            if (logical.isEmpty()) {
                g2.setFont(Theme.FONT_MONO);
                g2.drawString("(empty)", x, stripY + 24);
            } else {
                for (int i = 0; i < logical.size(); i++) {
                    g2.setColor(i == 0 ? Theme.ACCENT_BLUE : Theme.BG_CARD);
                    g2.fillRoundRect(x, stripY, 64, 34, 8, 8);
                    g2.setColor(Theme.BORDER);
                    g2.drawRoundRect(x, stripY, 64, 34, 8, 8);
                    g2.setColor(Color.WHITE);
                    g2.setFont(Theme.FONT_MONO);
                    String item = logical.get(i);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(item, x + (64 - fm.stringWidth(item)) / 2, stripY + 22);
                    if (i < logical.size() - 1) {
                        g2.setColor(Theme.ACCENT_CYAN);
                        g2.drawString("->", x + 69, stripY + 22);
                    }
                    x += 88;
                }
            }
        }
    }
}
