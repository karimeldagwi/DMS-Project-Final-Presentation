package components;

import javax.swing.JLabel;

/**
 * Convenience builder for creating configured Swing labels.
 */
public class Label {

    private int x;
    private int y;
    private int width;
    private int height;
    private String text;
    private JLabel label;

    /**
     * Creates a label definition with text only.
     *
     * @param text label text
     */
    public Label(String text) {
        this.text = text;
    }

    /**
     * Creates a label definition with a preferred size.
     *
     * @param width label width
     * @param height label height
     * @param text label text
     */
    public Label(int width, int height, String text) {
        this.width = width;
        this.height = height;
        this.text = text;
    }

    /**
     * Creates a label definition with explicit bounds.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @param width label width
     * @param height label height
     * @param text label text
     */
    public Label(int x, int y, int width, int height, String text) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;
    }

    /**
     * Creates the label without applying size or bounds.
     *
     * @return the created label
     */
    public JLabel create() {
        return buildLabel();
    }

    /**
     * Creates the label and applies the configured size.
     *
     * @return the created label
     */
    public JLabel createWithSize() {
        this.label = buildLabel();
        this.label.setSize(this.width, this.height);
        return this.label;
    }

    /**
     * Creates the label and applies the configured bounds.
     *
     * @return the created label
     */
    public JLabel createWithBounds() {
        this.label = buildLabel();
        this.label.setBounds(this.x, this.y, this.width, this.height);
        return this.label;
    }

    /**
     * Returns the most recently created Swing label.
     *
     * @return the created label, or {@code null} if none has been created yet
     */
    public JLabel getLabel() {
        return this.label;
    }

    private JLabel buildLabel() {
        this.label = new JLabel(this.text);
        return this.label;
    }
}
