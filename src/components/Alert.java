package components;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 * Small wrapper around {@link JOptionPane} for application alerts and
 * confirmations.
 */
public class Alert {

    private JFrame parent;
    private String title;
    private String message;
    private int messageType;

    /**
     * Creates an informational alert with no parent frame.
     *
     * @param title dialog title
     * @param message dialog message
     */
    public Alert(String title, String message) {
        this(null, title, message, JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Creates an alert with no parent frame and a caller-supplied message type.
     *
     * @param title dialog title
     * @param message dialog message
     * @param messageType {@link JOptionPane} message type constant
     */
    public Alert(String title, String message, int messageType) {
        this(null, title, message, messageType);
    }

    /**
     * Creates an alert dialog configuration.
     *
     * @param parent owning frame, or {@code null} for no parent
     * @param title dialog title
     * @param message dialog message
     * @param messageType {@link JOptionPane} message type constant
     */
    public Alert(JFrame parent, String title, String message, int messageType) {
        this.parent = parent;
        this.title = title;
        this.message = message;
        this.messageType = messageType;
    }

    /**
     * Displays the configured message dialog.
     */
    public void show() {
        JOptionPane.showMessageDialog(this.parent, this.message, this.title, this.messageType);
    }

    /**
     * Shows an informational dialog.
     *
     * @param parent owning frame, or {@code null} for no parent
     * @param title dialog title
     * @param message dialog message
     */
    public static void showInfo(JFrame parent, String title, String message) {
        new Alert(parent, title, message, JOptionPane.INFORMATION_MESSAGE).show();
    }

    /**
     * Shows an error dialog.
     *
     * @param parent owning frame, or {@code null} for no parent
     * @param title dialog title
     * @param message dialog message
     */
    public static void showError(JFrame parent, String title, String message) {
        new Alert(parent, title, message, JOptionPane.ERROR_MESSAGE).show();
    }

    /**
     * Shows a warning dialog.
     *
     * @param parent owning frame, or {@code null} for no parent
     * @param title dialog title
     * @param message dialog message
     */
    public static void showWarning(JFrame parent, String title, String message) {
        new Alert(parent, title, message, JOptionPane.WARNING_MESSAGE).show();
    }

    /**
     * Prompts the user for a yes or no confirmation.
     *
     * @param parent owning frame, or {@code null} for no parent
     * @param title dialog title
     * @param message confirmation prompt
     * @return {@code true} when the user selects Yes; otherwise {@code false}
     */
    public static boolean confirm(JFrame parent, String title, String message) {
        int choice = JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION);
        return choice == JOptionPane.YES_OPTION;
    }
}
