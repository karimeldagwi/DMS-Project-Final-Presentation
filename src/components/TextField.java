package components;

import javax.swing.JTextField;

/**
 * Convenience builder for creating configured Swing text fields.
 */
public class TextField {

    private int x;
    private int y;
    private int width;
    private int height;
    private String text;
    private JTextField textField;

    /**
     * Creates an empty text field definition.
     */
    public TextField() {
        this("");
    }

    /**
     * Creates a text field definition with initial text.
     *
     * @param text initial field value
     */
    public TextField(String text) {
        this.text = text;
    }

    /**
     * Creates a text field definition with a preferred size.
     *
     * @param width field width
     * @param height field height
     * @param text initial field value
     */
    public TextField(int width, int height, String text) {
        this.width = width;
        this.height = height;
        this.text = text;
    }

    /**
     * Creates a text field definition with explicit bounds.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @param width field width
     * @param height field height
     * @param text initial field value
     */
    public TextField(int x, int y, int width, int height, String text) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;
    }

    /**
     * Creates the text field without applying size or bounds.
     *
     * @return the created text field
     */
    public JTextField create() {
        return buildTextField();
    }

    /**
     * Creates the text field and applies the configured size.
     *
     * @return the created text field
     */
    public JTextField createWithSize() {
        this.textField = buildTextField();
        this.textField.setSize(this.width, this.height);
        return this.textField;
    }

    /**
     * Creates the text field and applies the configured bounds.
     *
     * @return the created text field
     */
    public JTextField createWithBounds() {
        this.textField = buildTextField();
        this.textField.setBounds(this.x, this.y, this.width, this.height);
        return this.textField;
    }

    /**
     * Returns the most recently created text field.
     *
     * @return the created text field, or {@code null} if none has been created
     *         yet
     */
    public JTextField getTextField() {
        return this.textField;
    }

    private JTextField buildTextField() {
        this.textField = new JTextField(this.text);
        return this.textField;
    }
}
