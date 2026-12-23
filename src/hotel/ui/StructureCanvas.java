package hotel.ui;

import hotel.ds.BinarySearchTree;
import hotel.ds.DoublyLinkedList;
import hotel.ds.HashTable;
import hotel.model.Action;
import hotel.model.Reservation;
import hotel.model.WaitingRequest;
import hotel.service.HotelSystem;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Draws one data structure, and lights its nodes one by one in an animation. */
public class StructureCanvas extends JPanel {

    private static final int WIDTH = 150;     // size of a node
    private static final int HEIGHT = 52;
    private static final int GAP = 46;        // space between two nodes
    private static final int LEVEL = 72;      // height of one level of the tree
    private static final int MARGIN = 30;

    private final HotelSystem hotel;
    private final Timer timer = new Timer(450, e -> nextStep());
    private int structure = 0;                // 0 BST, 1 Hash, 2 List, 3 Queue, 4 Stack

    private DoublyLinkedList<?> path = new DoublyLinkedList<>();   // the nodes to light
    private int visited = 0;                                       // how many are lit now
    private boolean found = false;                                 // the last one becomes green
    private boolean moved = false;                                 // scroll to the new lit node
    private int column;                                            // used while drawing the tree

    public StructureCanvas(HotelSystem hotel) {
        this.hotel = hotel;
        setBackground(Theme.CARD);
    }

    public void show(int structure) {
        this.structure = structure;
        refresh();
        scrollRectToVisible(new Rectangle(0, 0, 1, 1));
    }

    /** Stops the animation and draws the structure again. */
    public void refresh() {
        timer.stop();
        visited = 0;
        setPreferredSize(neededSize());
        revalidate();
        repaint();
    }

    public void animate(DoublyLinkedList<?> path, boolean found) {
        this.path = path;
        this.found = found;
        visited = 0;
        timer.restart();
        nextStep();
    }

    private void nextStep() {
        visited = Math.min(visited + 1, path.size());
        moved = true;
        if (visited == path.size()) {
            timer.stop();
        }
        repaint();
    }

    /** The color of the node of this item, which is drawn at x, y. */
    private Color colorOf(Object item, int x, int y) {
        int index = path.indexOf(cast(item));
        if (index < 0 || index >= visited) {
            return Theme.NAVY;                          // not visited
        }
        if (moved && index == visited - 1) {            // make sure the user can see it
            moved = false;
            Rectangle area = new Rectangle(x - 40, y - 40, WIDTH + 80, HEIGHT + 80);
            SwingUtilities.invokeLater(() -> scrollRectToVisible(area));
        }
        return found && index == path.size() - 1 ? Theme.GREEN : Theme.GOLD;
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object item) {
        return (T) item;
    }

    private Dimension neededSize() {
        int step = WIDTH + GAP;
        switch (structure) {
            case 0:
                return new Dimension(2 * MARGIN + hotel.getRooms().size() * 66,
                        60 + height(hotel.getRooms().getRoot()) * LEVEL);
            case 1:
                return new Dimension(700, 2 * MARGIN + HashTable.CAPACITY * 62);
            case 2:
                return new Dimension(2 * MARGIN + hotel.getReservations().size() * step, 200);
            case 3:
                return new Dimension(2 * MARGIN + hotel.getWaiting().size() * step, 200);
            default:
                return new Dimension(500, 2 * MARGIN + 30 + hotel.getHistory().size() * 60);
        }
    }

    private int height(BinarySearchTree.Node node) {
        return node == null ? 0 : 1 + Math.max(height(node.left), height(node.right));
    }

    // ==================== Drawing ====================
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Theme.smooth(g);
        g2.setStroke(new BasicStroke(2));
        switch (structure) {
            case 0:
                column = 0;
                drawTree(g2, hotel.getRooms().getRoot(), 0);
                emptyText(g2, hotel.getRooms().size());
                break;
            case 1:
                drawTable(g2);
                break;
            case 2:
                drawList(g2);
                break;
            case 3:
                drawQueue(g2);
                break;
            default:
                drawStack(g2);
        }
    }

    /**
     * Draws in in-order, so every node gets the next column and the tree never
     * overlaps. Returns the x of the node to let its parent draw a line to it.
     */
    private int drawTree(Graphics2D g, BinarySearchTree.Node node, int level) {
        if (node == null) {
            return -1;
        }
        int y = 45 + level * LEVEL;
        int left = drawTree(g, node.left, level + 1);
        int x = MARGIN + 33 + 66 * column++;
        int right = drawTree(g, node.right, level + 1);

        g.setColor(Theme.LINE.darker());
        if (left >= 0) {
            g.drawLine(x - 16, y + 20, left, y + LEVEL - 26);
        }
        if (right >= 0) {
            g.drawLine(x + 16, y + 20, right, y + LEVEL - 26);
        }
        Color color = colorOf(node.room.getNumber(), x - 26, y - 26);
        g.setColor(color);
        g.fillOval(x - 26, y - 26, 52, 52);
        g.setColor(color == Theme.GOLD ? Theme.NAVY : Color.WHITE);
        center(g, "" + node.room.getNumber(), x, y + 5, true);
        return x;
    }

    private void drawTable(Graphics2D g) {
        HashTable table = hotel.getCustomers();
        for (int i = 0; i < HashTable.CAPACITY; i++) {
            int y = MARGIN + i * 62;
            Color color = colorOf(i, MARGIN, y);
            g.setColor(color == Theme.NAVY ? Theme.BACKGROUND : color);
            g.fillRoundRect(MARGIN, y, 52, HEIGHT, 10, 10);
            g.setColor(Theme.TEXT);
            center(g, "" + i, MARGIN + 26, y + 31, true);

            int x = MARGIN + 52 + GAP;
            for (HashTable.Node e = table.getBucket(i); e != null; e = e.next) {
                arrow(g, x - GAP + 5, x - 5, y + HEIGHT / 2);
                node(g, x, y, e.customer.getPhone(), e.customer.getName(), colorOf(e.customer, x, y));
                x += WIDTH + GAP;
            }
        }
    }

    private void drawList(Graphics2D g) {
        int x = MARGIN;
        int y = middle();
        for (Reservation r : hotel.getReservations()) {
            if (x > MARGIN) {
                arrow(g, x - GAP + 5, x - 5, y + 18);          // next
                arrow(g, x - 5, x - GAP + 5, y + 34);          // prev
            }
            node(g, x, y, "#" + r.getId() + "  Room " + r.getRoom().getNumber(),
                    r.getCustomer().getName(), colorOf(r, x, y));
            x += WIDTH + GAP;
        }
        ends(g, "head", "tail", x, hotel.getReservations().size());
    }

    private void drawQueue(Graphics2D g) {
        int x = MARGIN;
        int y = middle();
        for (WaitingRequest w : hotel.getWaiting().display()) {
            if (x > MARGIN) {
                arrow(g, x - GAP + 5, x - 5, y + HEIGHT / 2);
            }
            node(g, x, y, w.getCustomer().getName(), "needs " + w.getType(), colorOf(w, x, y));
            x += WIDTH + GAP;
        }
        ends(g, "front", "rear", x, hotel.getWaiting().size());
    }

    private void drawStack(Graphics2D g) {
        int y = MARGIN + 20;
        for (Action action : hotel.getHistory().display()) {
            Color color = colorOf(action, MARGIN, y);
            g.setColor(color);
            g.fillRoundRect(MARGIN + 60, y, 400, 48, 10, 10);
            g.setColor(color == Theme.GOLD ? Theme.NAVY : Color.WHITE);
            center(g, action.getTime() + "   " + action.getDescription(), MARGIN + 260, y + 29, true);
            y += 60;
        }
        if (hotel.getHistory().isEmpty()) {
            emptyText(g, 0);
        } else {
            g.setColor(Theme.MUTED);
            center(g, "top", MARGIN + 20, MARGIN + 49, true);
        }
    }

    // ---------- Drawing helpers ----------
    /** The y of the nodes in the structures that are drawn as one line. */
    private int middle() {
        return Math.max(60, getHeight() / 2 - 40);
    }

    private void node(Graphics2D g, int x, int y, String title, String text, Color color) {
        g.setColor(color);
        g.fillRoundRect(x, y, WIDTH, HEIGHT, 12, 12);
        g.setColor(color == Theme.GOLD ? Theme.NAVY : Color.WHITE);
        center(g, title, x + WIDTH / 2, y + 22, true);
        center(g, text, x + WIDTH / 2, y + 40, false);
    }

    /** Names of the first and the last node, under them. */
    private void ends(Graphics2D g, String first, String last, int endX, int size) {
        emptyText(g, size);
        g.setColor(Theme.MUTED);
        if (size == 1) {
            center(g, first + " = " + last, MARGIN + WIDTH / 2, middle() + 76, true);
        } else if (size > 1) {
            center(g, first, MARGIN + WIDTH / 2, middle() + 76, true);
            center(g, last, endX - GAP - WIDTH / 2, middle() + 76, true);
        }
    }

    private void emptyText(Graphics2D g, int size) {
        if (size == 0) {
            g.setColor(Theme.MUTED);
            center(g, "Empty", MARGIN + 40, 60, true);
        }
    }

    private void arrow(Graphics2D g, int from, int to, int y) {
        int back = from < to ? -7 : 7;
        g.setColor(Theme.MUTED);
        g.drawLine(from, y, to, y);
        g.drawLine(to, y, to + back, y - 5);
        g.drawLine(to, y, to + back, y + 5);
    }

    /** Text centered at x, cut with dots when it is wider than the shape. */
    private void center(Graphics2D g, String text, int x, int y, boolean bold) {
        g.setFont(bold ? Theme.bold(13) : Theme.font(12));
        int limit = structure == 4 ? 380 : WIDTH - 12;
        String shown = text;
        while (g.getFontMetrics().stringWidth(shown) > limit) {
            text = text.substring(0, text.length() - 1);
            shown = text + "...";
        }
        g.drawString(shown, x - g.getFontMetrics().stringWidth(shown) / 2, y);
    }
}
