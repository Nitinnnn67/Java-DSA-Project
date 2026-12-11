package dsaplayground.ui;

import java.awt.Color;
import java.awt.Font;

/**
 * Shared dark-mode color palette and typography for the DSA Visualizer.
 */
public final class Theme {
    private Theme() {}

    public static final Color BG_DARK = new Color(15, 23, 42);        // #0F172A
    public static final Color BG_PANEL = new Color(30, 41, 59);       // #1E293B
    public static final Color BG_CARD = new Color(51, 65, 85);        // #334155
    public static final Color BG_INPUT = new Color(15, 23, 42);
    public static final Color BORDER = new Color(71, 85, 105);        // #475569

    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);

    public static final Color ACCENT_CYAN = new Color(34, 211, 238);
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);
    public static final Color ACCENT_EMERALD = new Color(16, 185, 129);
    public static final Color ACCENT_AMBER = new Color(245, 158, 11);
    public static final Color ACCENT_ROSE = new Color(244, 63, 94);
    public static final Color ACCENT_VIOLET = new Color(139, 92, 246);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
}
