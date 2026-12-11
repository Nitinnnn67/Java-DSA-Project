package dsaplayground;

import dsaplayground.panels.GraphPanel;
import dsaplayground.panels.LinkedListPanel;
import dsaplayground.panels.QueuePanel;
import dsaplayground.panels.StackPanel;
import dsaplayground.panels.TreeHeapPanel;
import dsaplayground.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

/**
 * Main application frame hosting all 5 interactive DSA Visualizer modules.
 */
public class MainFrame extends JFrame {
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame() {
        super("Java DSA Visualizer Playground");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1220, 780);
        setLocationRelativeTo(null);

        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        installKeyboardShortcuts();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

        JLabel title = new JLabel("Java DSA Visualizer Playground");
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setFont(Theme.FONT_TITLE);

        JLabel subtitle = new JLabel("Custom Implementations: Stack  |  Circular Queue  |  Doubly Linked List  |  BST & Max-Heap  |  Graph (BFS / DFS / Dijkstra)");
        subtitle.setForeground(Theme.ACCENT_CYAN);
        subtitle.setFont(Theme.FONT_SMALL);

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    private JTabbedPane buildTabs() {
        tabs.setBackground(Theme.BG_PANEL);
        tabs.setForeground(Theme.TEXT_PRIMARY);
        tabs.setFont(Theme.FONT_SUBTITLE);

        tabs.addTab("1. Stack & Expressions", new StackPanel());
        tabs.addTab("2. Circular Queue", new QueuePanel());
        tabs.addTab("3. Doubly Linked List", new LinkedListPanel());
        tabs.addTab("4. BST & Max-Heap", new TreeHeapPanel());
        tabs.addTab("5. Graph & Pathfinding", new GraphPanel());
        return tabs;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.BG_PANEL);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));

        JLabel hints = new JLabel("Shortcuts: Ctrl+1..5 switch DSA modules  |  Press Enter in value fields to run default action");
        hints.setForeground(Theme.TEXT_MUTED);
        hints.setFont(Theme.FONT_SMALL);

        JLabel legend = new JLabel("Legend:  Blue=Active/Front  |  Emerald=Success/Path  |  Amber=Compare/Current  |  Violet=Frontier");
        legend.setForeground(Color.LIGHT_GRAY);
        legend.setFont(Theme.FONT_SMALL);

        footer.add(hints, BorderLayout.WEST);
        footer.add(legend, BorderLayout.EAST);
        return footer;
    }

    private void installKeyboardShortcuts() {
        int[] keys = {KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3, KeyEvent.VK_4, KeyEvent.VK_5};
        JComponent root = getRootPane();
        for (int i = 0; i < keys.length; i++) {
            final int tabIdx = i;
            String actionKey = "switchTab" + i;
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(keys[i], InputEvent.CTRL_DOWN_MASK), actionKey);
            root.getActionMap().put(actionKey, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    tabs.setSelectedIndex(tabIdx);
                }
            });
        }
    }
}
