package hotel.ui;

import hotel.ds.DoublyLinkedList;
import hotel.service.HotelSystem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * The parent of every screen that shows records in a table with a search box.
 * Each child only says: what are the records, what are the columns, and what
 * the buttons do. (OOP: inheritance and polymorphism)
 */
public abstract class RecordPanel<T> extends JPanel {

    protected final HotelSystem hotel;
    protected final MainFrame frame;
    protected final JPanel buttons = Theme.row(FlowLayout.RIGHT);
    protected final JTable table;

    private final JTextField search = Theme.field("");
    private final DefaultTableModel model;
    private DoublyLinkedList<T> shown = new DoublyLinkedList<>();

    protected RecordPanel(MainFrame frame, String title, String description, String searchHint, String... columns) {
        super(new BorderLayout(0, 16));
        this.frame = frame;
        this.hotel = frame.getHotel();
        setOpaque(false);

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.style(table);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selected() != null) {
                    edit(selected());
                }
            }
        });

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });

        JPanel tools = new JPanel(new BorderLayout());
        tools.setOpaque(false);
        tools.add(Theme.row(FlowLayout.LEFT,
                Theme.label(searchHint, Theme.font(13), Theme.MUTED), search), BorderLayout.WEST);
        tools.add(buttons, BorderLayout.EAST);

        Theme.Card card = new Theme.Card(new BorderLayout(0, 14));
        card.add(tools, BorderLayout.NORTH);
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        add(Theme.header(title, description), BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
    }

    // ---------- What every child must answer ----------
    /** The records that match the search text (empty text means all). */
    protected abstract DoublyLinkedList<T> find(String text);

    /** The cells of one record. */
    protected abstract Object[] row(T record);

    /** Runs on double click. */
    protected abstract void edit(T record);

    // ---------- Shared work ----------
    public void refresh() {
        T old = selected();
        shown = find(search.getText().trim().toLowerCase());
        model.setRowCount(0);
        for (T record : shown) {
            model.addRow(row(record));
        }
        if (old != null) {
            select(old);
        }
    }

    protected T selected() {
        int index = table.getSelectedRow();
        for (T record : shown) {
            if (index-- == 0) {
                return record;
            }
        }
        return null;
    }

    protected void select(T record) {
        int index = shown.indexOf(record);
        if (index >= 0) {
            table.setRowSelectionInterval(index, index);
            table.scrollRectToVisible(table.getCellRect(index, 0, true));
        } else {
            table.clearSelection();
        }
    }

    /** Adds a button that works on the selected record. */
    protected void addButton(String text, Color color, Consumer<T> action) {
        buttons.add(new Theme.Button(text, color, () -> {
            if (selected() == null) {
                frame.message("Select a row first", Theme.RED);
            } else {
                action.accept(selected());
            }
        }));
    }
}
