package components;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Convenience wrapper for creating non-editable Swing tables from raw data.
 */
public class Table {

    private String[] columns;
    private Object[][] data;
    private JTable table;

    /**
     * Creates a table definition from column headers and row data.
     *
     * @param columns table column names
     * @param data table row data
     */
    public Table(String[] columns, Object[][] data) {
        this.columns = columns;
        this.data = data;
    }

    /**
     * Creates the Swing table using a non-editable table model.
     *
     * @return the created table
     */
    public JTable create() {
        DefaultTableModel model = new DefaultTableModel(this.data, this.columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.table = new JTable(model);
        return this.table;
    }

    /**
     * Creates the table if necessary and wraps it in a scroll pane.
     *
     * @return a scroll pane containing the table
     */
    public JScrollPane createInScrollPane() {
        if (this.table == null) {
            create();
        }

        return new JScrollPane(this.table);
    }

    /**
     * Returns the most recently created table.
     *
     * @return the created table, or {@code null} if none has been created yet
     */
    public JTable getTable() {
        return this.table;
    }
}
