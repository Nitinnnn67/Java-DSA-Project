package dsaplayground;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Java DSA Visualizer Playground.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Default look and feel fallback
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
