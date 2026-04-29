package components;

import javax.swing.JButton;
import java.awt.event.ActionListener;

/**
 * Convenience builder for creating configured Swing buttons.
 */
public class Button {

    private int x;
    private int y;
    private int width;
    private int height;
    private String text;
    private ActionListener actionListener;
    private JButton button;

    /**
     * Creates a button definition with text and an optional action listener.
     *
     * @param text button label
     * @param actionListener listener invoked when the button is clicked
     */
    public Button(String text, ActionListener actionListener) {
        this.text = text;
        this.actionListener = actionListener;
    }

    /**
     * Creates a button definition with a preferred size.
     *
     * @param width button width
     * @param height button height
     * @param text button label
     * @param actionListener listener invoked when the button is clicked
     */
    public Button(int width, int height, String text, ActionListener actionListener) {
        this.width = width;
        this.height = height;
        this.text = text;
        this.actionListener = actionListener;
    }

    /**
     * Creates a button definition with explicit bounds.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @param width button width
     * @param height button height
     * @param text button label
     * @param actionListener listener invoked when the button is clicked
     */
    public Button(int x, int y, int width, int height, String text, ActionListener actionListener) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;
        this.actionListener = actionListener;
    }

    /**
     * Creates the button without applying size or bounds.
     *
     * @return the created button
     */
    public JButton create() {
        return buildButton();
    }

    /**
     * Creates the button and applies the configured size.
     *
     * @return the created button
     */
    public JButton createWithSize() {
        this.button = buildButton();
        button.setSize(this.width, this.height);
        return button;
    }

    /**
     * Creates the button and applies the configured bounds.
     *
     * @return the created button
     */
    public JButton createWithBounds() {
        this.button = buildButton();
        button.setBounds(this.x, this.y, this.width, this.height);
        return button;
    }

    /**
     * Returns the most recently created Swing button instance.
     *
     * @return the created button, or {@code null} if none has been created yet
     */
    public JButton getButton() {
        return this.button;
    }

    private JButton buildButton() {
        this.button = new JButton(this.text);
        if (this.actionListener != null) {
            this.button.addActionListener(this.actionListener);
        }
        return this.button;
    }
}
