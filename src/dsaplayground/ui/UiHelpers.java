package dsaplayground.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Factory helpers for consistent dark-themed Swing controls and log panels.
 */
public final class UiHelpers {
    private UiHelpers() {}

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(Theme.FONT_SUBTITLE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        return btn;
    }

    public static JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setBackground(Theme.BG_INPUT);
        tf.setForeground(Theme.TEXT_PRIMARY);
        tf.setCaretColor(Theme.ACCENT_CYAN);
        tf.setFont(Theme.FONT_MONO);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return tf;
    }

    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setBackground(Theme.BG_INPUT);
        box.setForeground(Theme.TEXT_PRIMARY);
        box.setFont(Theme.FONT_BODY);
        return box;
    }

    public static JLabel createBadge(String text, Color accent) {
        JLabel label = new JLabel(text);
        label.setForeground(accent);
        label.setBackground(Theme.BG_INPUT);
        label.setOpaque(true);
        label.setFont(Theme.FONT_MONO);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        return label;
    }

    public static JSlider createSpeedSlider() {
        JSlider slider = new JSlider(100, 1200, 480);
        slider.setInverted(true); // Right = faster
        slider.setBackground(Theme.BG_PANEL);
        slider.setForeground(Theme.ACCENT_CYAN);
        slider.setPreferredSize(new Dimension(115, 24));
        slider.setToolTipText("Animation speed (slide right for faster)");
        return slider;
    }

    public static JTextArea createLogArea() {
        JTextArea area = new JTextArea(6, 28);
        area.setEditable(false);
        area.setBackground(Theme.BG_INPUT);
        area.setForeground(Theme.TEXT_PRIMARY);
        area.setFont(Theme.FONT_MONO);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        return area;
    }

    public static JPanel wrapLogPanel(JTextArea logArea, String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Theme.BG_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JLabel lbl = new JLabel(title);
        lbl.setForeground(Theme.ACCENT_CYAN);
        lbl.setFont(Theme.FONT_SUBTITLE);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(290, 0));
        return panel;
    }

    public static void enableAntialiasing(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public static void appendLog(JTextArea area, String msg) {
        area.append("> " + msg + "\n");
        area.setCaretPosition(area.getDocument().getLength());
    }
}
