package components;

import java.awt.LayoutManager;

import javax.swing.JPanel;

/**
 * Convenience builder for creating configured Swing panels.
 */
public class JPane {

    private int x;
    private int y;
    private int width;
    private int height;
    private LayoutManager layout;
    private JPanel panel;

    /**
     * Creates a panel definition with default settings.
     */
    public JPane() {
    }

    /**
     * Creates a panel definition with the supplied layout manager.
     *
     * @param layout layout manager to apply when the panel is created
     */
    public JPane(LayoutManager layout) {
        this.layout = layout;
    }

    /**
     * Creates a panel definition with a size and layout manager.
     *
     * @param width panel width
     * @param height panel height
     * @param layout layout manager to apply when the panel is created
     */
    public JPane(int width, int height, LayoutManager layout) {
        this.width = width;
        this.height = height;
        this.layout = layout;
    }

    /**
     * Creates a panel definition with explicit bounds and layout manager.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @param width panel width
     * @param height panel height
     * @param layout layout manager to apply when the panel is created
     */
    public JPane(int x, int y, int width, int height, LayoutManager layout) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.layout = layout;
    }

    /**
     * Creates the panel without applying size or bounds.
     *
     * @return the created panel
     */
    public JPanel create() {
        return buildPanel();
    }

    /**
     * Creates the panel and applies the configured size.
     *
     * @return the created panel
     */
    public JPanel createWithSize() {
        this.panel = buildPanel();
        this.panel.setSize(this.width, this.height);
        return this.panel;
    }

    /**
     * Creates the panel and applies the configured bounds.
     *
     * @return the created panel
     */
    public JPanel createWithBounds() {
        this.panel = buildPanel();
        this.panel.setBounds(this.x, this.y, this.width, this.height);
        return this.panel;
    }

    /**
     * Returns the most recently created Swing panel.
     *
     * @return the created panel, or {@code null} if none has been created yet
     */
    public JPanel getPanel() {
        return this.panel;
    }

    private JPanel buildPanel() {
        this.panel = new JPanel();
        if (this.layout != null) {
            this.panel.setLayout(this.layout);
        }
        return this.panel;
    }
}
