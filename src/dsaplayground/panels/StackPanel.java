package dsaplayground.panels;

import dsaplayground.dsa.CustomStack;
import dsaplayground.dsa.ExpressionEvaluator;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Interactive Stack Visualizer + Animated Infix-to-Postfix Expression Evaluator.
 */
public class StackPanel extends JPanel {
    private static final int CAPACITY = 8;
    private final CustomStack<String> stack = new CustomStack<>(CAPACITY);
    private final Random random = new Random();

    private final JTextField valueField = UiHelpers.createTextField(7);
    private final JTextField exprField = UiHelpers.createTextField(16);
    private final JSlider speedSlider = UiHelpers.createSpeedSlider();
    private final JTextArea logArea = UiHelpers.createLogArea();
    private final StackCanvas canvas = new StackCanvas();

    private int highlightedIndex = -1;
    private Color highlightColor = Theme.ACCENT_CYAN;
    private String statusBanner = "Ready - Push items or run an Infix expression";
    private String postfixBanner = "";
    private Timer animTimer;

    public StackPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildToolbar(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(UiHelpers.wrapLogPanel(logArea, "Stack Operation Log"), BorderLayout.EAST);

        // Seed initial items so canvas looks alive immediately
        stack.push("10");
        stack.push("25");
        stack.push("42");
        exprField.setText("3 + 4 * (2 - 1)");
        UiHelpers.appendLog(logArea, "Initialized Stack (capacity " + CAPACITY + ") with [10, 25, 42]");
    }

    private JPanel buildToolbar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setBackground(Theme.BG_PANEL);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row1.setBackground(Theme.BG_PANEL);

        JLabel valLbl = new JLabel("Value:");
        valLbl.setForeground(Theme.TEXT_PRIMARY);
        valLbl.setFont(Theme.FONT_SUBTITLE);

        JButton pushBtn = UiHelpers.createButton("Push", Theme.ACCENT_EMERALD);
        JButton popBtn = UiHelpers.createButton("Pop", Theme.ACCENT_ROSE);
        JButton peekBtn = UiHelpers.createButton("Peek", Theme.ACCENT_AMBER);
        JButton randBtn = UiHelpers.createButton("Random Push", Theme.ACCENT_BLUE);
        JButton clearBtn = UiHelpers.createButton("Clear", Theme.BG_CARD);
        JLabel badge = UiHelpers.createBadge("Push/Pop/Peek: O(1)", Theme.ACCENT_CYAN);

        pushBtn.addActionListener(e -> doPush());
        valueField.addActionListener(e -> doPush());
        popBtn.addActionListener(e -> doPop());
        peekBtn.addActionListener(e -> doPeek());
        randBtn.addActionListener(e -> {
            valueField.setText(String.valueOf(random.nextInt(90) + 10));
            doPush();
        });
        clearBtn.addActionListener(e -> {
            stopAnim();
            stack.clear();
            highlightedIndex = -1;
            postfixBanner = "";
            statusBanner = "Stack cleared";
            UiHelpers.appendLog(logArea, "Cleared stack");
            canvas.repaint();
        });

        row1.add(valLbl);
        row1.add(valueField);
        row1.add(pushBtn);
        row1.add(popBtn);
        row1.add(peekBtn);
        row1.add(randBtn);
        row1.add(clearBtn);
        row1.add(badge);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row2.setBackground(Theme.BG_PANEL);

        JLabel exprLbl = new JLabel("Infix Expr:");
        exprLbl.setForeground(Theme.ACCENT_VIOLET);
        exprLbl.setFont(Theme.FONT_SUBTITLE);

        JButton evalBtn = UiHelpers.createButton("Animate Infix -> Postfix", Theme.ACCENT_VIOLET);
        evalBtn.addActionListener(e -> runExpressionDemo());

        JLabel spdLbl = new JLabel("Speed:");
        spdLbl.setForeground(Theme.TEXT_MUTED);
        spdLbl.setFont(Theme.FONT_SMALL);

        row2.add(exprLbl);
        row2.add(exprField);
        row2.add(evalBtn);
        row2.add(spdLbl);
        row2.add(speedSlider);

        wrapper.add(row1, BorderLayout.NORTH);
        wrapper.add(row2, BorderLayout.SOUTH);
        return wrapper;
    }

    private void doPush() {
        stopAnim();
        postfixBanner = "";
        String val = valueField.getText().trim();
        if (val.isEmpty()) {
            statusBanner = "Enter a value to push!";
            canvas.repaint();
            return;
        }
        if (val.length() > 8) {
            val = val.substring(0, 8);
        }
        if (!stack.push(val)) {
            statusBanner = "Stack Overflow! Max capacity is " + CAPACITY;
            UiHelpers.appendLog(logArea, "OVERFLOW: cannot push '" + val + "'");
            canvas.repaint();
            return;
        }
        highlightedIndex = stack.size() - 1;
        highlightColor = Theme.ACCENT_EMERALD;
        statusBanner = "Pushed '" + val + "' at index " + highlightedIndex;
        UiHelpers.appendLog(logArea, "push(" + val + ") -> size=" + stack.size());
        valueField.setText("");
        canvas.repaint();
    }

    private void doPop() {
        stopAnim();
        postfixBanner = "";
        String popped = stack.pop();
        if (popped == null) {
            highlightedIndex = -1;
            statusBanner = "Stack Underflow! Stack is empty";
            UiHelpers.appendLog(logArea, "UNDERFLOW: stack is empty");
        } else {
            highlightedIndex = stack.size() - 1;
            highlightColor = Theme.ACCENT_ROSE;
            statusBanner = "Popped '" + popped + "' from TOP";
            UiHelpers.appendLog(logArea, "pop() -> " + popped + " (size=" + stack.size() + ")");
        }
        canvas.repaint();
    }

    private void doPeek() {
        stopAnim();
        String top = stack.peek();
        if (top == null) {
            highlightedIndex = -1;
            statusBanner = "Stack is empty (nothing to peek)";
            UiHelpers.appendLog(logArea, "peek() -> null");
        } else {
            highlightedIndex = stack.size() - 1;
            highlightColor = Theme.ACCENT_AMBER;
            statusBanner = "TOP element is '" + top + "'";
            UiHelpers.appendLog(logArea, "peek() -> " + top);
        }
        canvas.repaint();
    }

    private void runExpressionDemo() {
        stopAnim();
        String expr = exprField.getText().trim();
        if (expr.isEmpty()) {
            statusBanner = "Enter an infix expression like: 3 + 4 * (2 - 1)";
            canvas.repaint();
            return;
        }
        List<ExpressionEvaluator.Step> steps = ExpressionEvaluator.infixToPostfixSteps(expr);
        if (steps.isEmpty()) {
            statusBanner = "No tokens found in expression";
            canvas.repaint();
            return;
        }

        stack.clear();
        UiHelpers.appendLog(logArea, "--- Infix -> Postfix: " + expr + " ---");
        final int[] idx = {0};
        animTimer = new Timer(speedSlider.getValue(), e -> {
            if (idx[0] >= steps.size()) {
                ((Timer) e.getSource()).stop();
                String finalPostfix = steps.get(steps.size() - 1).postfixSoFar;
                Double val = ExpressionEvaluator.evaluatePostfix(finalPostfix);
                String resText = val == null ? "(symbolic)" : String.format("%.2f", val).replaceAll("\\.00$", "");
                postfixBanner = "Postfix: " + finalPostfix + "   |   Evaluated = " + resText;
                statusBanner = "Conversion & evaluation complete!";
                UiHelpers.appendLog(logArea, "Postfix = " + finalPostfix + " | Result = " + resText);
                canvas.repaint();
                return;
            }
            ExpressionEvaluator.Step step = steps.get(idx[0]++);
            stack.clear();
            for (String s : step.stackSnapshot) {
                stack.push(s);
            }
            highlightedIndex = stack.size() - 1;
            highlightColor = Theme.ACCENT_VIOLET;
            statusBanner = "[Token: " + step.token + "] " + step.action;
            postfixBanner = "Postfix so far: " + (step.postfixSoFar.isEmpty() ? "(empty)" : step.postfixSoFar);
            UiHelpers.appendLog(logArea, step.action);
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

    private final class StackCanvas extends JPanel {
        StackCanvas() {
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

            // Status & Postfix banners
            g2.setFont(Theme.FONT_SUBTITLE);
            g2.setColor(Theme.ACCENT_CYAN);
            g2.drawString(statusBanner, 20, 28);

            if (!postfixBanner.isEmpty()) {
                g2.setFont(Theme.FONT_MONO);
                g2.setColor(Theme.ACCENT_AMBER);
                g2.drawString(postfixBanner, 20, 50);
            }

            // Stack container dimensions
            int boxW = 200;
            int boxH = 40;
            int gap = 6;
            int containerX = (w - boxW) / 2;
            int bottomY = h - 45;
            int containerTopY = bottomY - CAPACITY * (boxH + gap) - 10;

            // Draw open-top U-shaped stack bucket
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(Theme.BORDER);
            g2.drawLine(containerX - 10, containerTopY, containerX - 10, bottomY + 6);
            g2.drawLine(containerX - 10, bottomY + 6, containerX + boxW + 10, bottomY + 6);
            g2.drawLine(containerX + boxW + 10, containerTopY, containerX + boxW + 10, bottomY + 6);

            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("LIFO Stack (Capacity: " + stack.size() + "/" + CAPACITY + ")",
                    containerX + 18, bottomY + 25);

            List<String> items = new ArrayList<>(stack.toList());
            for (int i = 0; i < CAPACITY; i++) {
                int y = bottomY - (i + 1) * (boxH + gap) + gap;
                g2.setFont(Theme.FONT_SMALL);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString("[" + i + "]", containerX - 38, y + 25);

                if (i < items.size()) {
                    boolean isTop = (i == items.size() - 1);
                    boolean isHighlight = (i == highlightedIndex);
                    Color fill = isHighlight ? highlightColor : (isTop ? Theme.ACCENT_BLUE : Theme.BG_CARD);

                    g2.setColor(fill);
                    g2.fillRoundRect(containerX, y, boxW, boxH, 10, 10);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(containerX, y, boxW, boxH, 10, 10);

                    g2.setFont(Theme.FONT_MONO);
                    String text = items.get(i);
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = containerX + (boxW - fm.stringWidth(text)) / 2;
                    int ty = y + (boxH + fm.getAscent() - fm.getDescent()) / 2;
                    g2.drawString(text, tx, ty);

                    if (isTop) {
                        g2.setColor(Theme.ACCENT_AMBER);
                        g2.setFont(Theme.FONT_SUBTITLE);
                        g2.drawString("<-- TOP", containerX + boxW + 22, y + 25);
                    }
                } else {
                    g2.setColor(new Color(51, 65, 85, 70));
                    g2.drawRoundRect(containerX, y, boxW, boxH, 10, 10);
                }
            }

            if (items.isEmpty()) {
                g2.setColor(Theme.TEXT_MUTED);
                g2.setFont(Theme.FONT_SUBTITLE);
                g2.drawString("EMPTY (top = -1)", containerX + 42, bottomY - 20);
            }
        }
    }
}
