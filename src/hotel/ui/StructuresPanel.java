package hotel.ui;

import hotel.ds.BinarySearchTree;
import hotel.ds.DoublyLinkedList;
import hotel.ds.HashTable;
import hotel.model.Room;
import hotel.service.HotelSystem;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Shows the five data structures live, with step by step animations. */
public class StructuresPanel extends JPanel {

    private static final String[] TABS = {"BST", "Hash Table", "Linked List", "Queue", "Stack"};
    private static final String[] INFO = {
        "Rooms by number. Smaller keys go left, bigger keys go right. Search is O(log n) on average.",
        "Customers by phone. Keys that land in the same bucket are chained. Search is O(1) on average.",
        "Reservations. Every node points to the next one and to the previous one.",
        "Waiting guests. They join at the rear and leave from the front (FIFO).",
        "Operations history. The last operation is on top, and Undo pops it (LIFO)."};

    private final HotelSystem hotel;
    private final StructureCanvas canvas;
    private final Theme.Button[] tabs = new Theme.Button[TABS.length];
    private final JPanel tools = Theme.row(FlowLayout.LEFT);
    private final JLabel info = Theme.label("", Theme.font(14), Theme.MUTED);
    private final JLabel result = Theme.label(" ", Theme.bold(14), Theme.BLUE);

    public StructuresPanel(MainFrame frame) {
        super(new BorderLayout(0, 16));
        setOpaque(false);
        hotel = frame.getHotel();
        canvas = new StructureCanvas(hotel);

        JPanel tabRow = Theme.row(FlowLayout.LEFT);
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            tabs[i] = new Theme.Button(TABS[i], Theme.CARD, () -> open(index));
            tabRow.add(tabs[i]);
        }

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(tabRow, BorderLayout.NORTH);
        top.add(info, BorderLayout.CENTER);
        top.add(tools, BorderLayout.SOUTH);

        Theme.Card card = new Theme.Card(new BorderLayout(0, 12));
        card.add(top, BorderLayout.NORTH);
        card.add(Theme.scroll(canvas), BorderLayout.CENTER);
        card.add(result, BorderLayout.SOUTH);
        add(Theme.header("Data structures", "The real structures in memory now, drawn live."), BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);
        open(0);
    }

    public void refresh() {
        result.setText(" ");
        canvas.refresh();
    }

    private void open(int index) {
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setColor(i == index ? Theme.NAVY : Theme.CARD);
        }
        info.setText(INFO[index]);
        result.setText(" ");
        tools.removeAll();
        switch (index) {
            case 0:
                addSearch("Room number", "203", this::searchTree);
                addTool("In-order", () -> walkRooms("In-order", hotel.getRooms().inOrder()));
                addTool("Pre-order", () -> walkRooms("Pre-order", hotel.getRooms().preOrder()));
                addTool("Post-order", () -> walkRooms("Post-order", hotel.getRooms().postOrder()));
                break;
            case 1:
                addSearch("Phone", hotel.getCustomers().size() == 0 ? ""
                        : hotel.getCustomers().display().getTail().data.getPhone(), this::searchTable);
                break;
            case 2:
                addTool("Walk forward", () -> walk("Forward, using next", hotel.getReservations()));
                addTool("Walk backward", () -> walk("Backward, using prev", hotel.getReservations().backward()));
                break;
            case 3:
                addTool("Display queue", () -> walk("Front to rear", hotel.getWaiting().display()));
                break;
            default:
                addTool("Display stack", () -> walk("Top to bottom", hotel.getHistory().display()));
        }
        tools.revalidate();
        tools.repaint();
        canvas.show(index);
    }

    private void addTool(String text, Runnable action) {
        tools.add(new Theme.Button(text, Theme.CARD, action));
    }

    private void addSearch(String label, String example, Consumer<String> action) {
        JTextField key = Theme.field(example);
        key.setColumns(12);
        key.addActionListener(e -> action.accept(key.getText().trim()));
        tools.add(Theme.label(label, Theme.font(13), Theme.MUTED));
        tools.add(key);
        tools.add(new Theme.Button("Search", Theme.BLUE, () -> action.accept(key.getText().trim())));
    }

    // ==================== Animations ====================
    private void searchTree(String text) {
        if (!text.matches("[0-9]{1,6}")) {
            result.setText("Write a room number");
            return;
        }
        int key = Integer.parseInt(text);
        DoublyLinkedList<Integer> path = new DoublyLinkedList<>();     // the rooms we pass by
        BinarySearchTree.Node node = hotel.getRooms().getRoot();
        while (node != null && node.room.getNumber() != key) {
            path.addLast(node.room.getNumber());
            node = key < node.room.getNumber() ? node.left : node.right;
        }
        boolean found = node != null;
        if (found) {
            path.addLast(key);
        }
        canvas.animate(path, found);
        result.setText((found ? "Found" : "Not found") + " after " + path.size() + " comparisons instead of up to "
                + hotel.getRooms().size() + ".   Path: " + path);
    }

    private void searchTable(String phone) {
        HashTable table = hotel.getCustomers();
        int bucket = table.hash(phone);
        DoublyLinkedList<Object> path = new DoublyLinkedList<>();
        path.addLast(bucket);                                          // first step: jump to the bucket
        boolean found = false;
        for (HashTable.Node node = table.getBucket(bucket); node != null && !found; node = node.next) {
            path.addLast(node.customer);
            found = node.customer.getPhone().equals(phone);
        }
        canvas.animate(path, found);
        result.setText("hash(" + phone + ") = bucket " + bucket + ".   "
                + (found ? "Found after checking " + (path.size() - 1) + " of " + table.size() + " customers"
                        : "Not found"));
    }

    private void walkRooms(String name, DoublyLinkedList<Room> rooms) {
        DoublyLinkedList<Integer> keys = new DoublyLinkedList<>();
        for (Room room : rooms) {
            keys.addLast(room.getNumber());
        }
        canvas.animate(keys, false);
        result.setText(name + ":   " + keys);
    }

    private void walk(String name, DoublyLinkedList<?> items) {
        canvas.animate(items, false);
        result.setText(name + ":   " + items.size() + " items");
    }
}
