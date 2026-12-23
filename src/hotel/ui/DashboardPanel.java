package hotel.ui;

import hotel.model.Action;
import hotel.model.Reservation;
import hotel.model.Room;
import hotel.service.HotelSystem;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Home screen: numbers of today, the map of the rooms and the last operations. */
public class DashboardPanel extends JPanel {

    private final HotelSystem hotel;
    private final MainFrame frame;
    private final JPanel numbers = new JPanel(new GridLayout(1, 4, 14, 0));
    private final JPanel map = column();
    private final JPanel history = column();

    public DashboardPanel(MainFrame frame) {
        super(new BorderLayout(16, 16));
        this.frame = frame;
        this.hotel = frame.getHotel();
        setOpaque(false);
        numbers.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(Theme.header("Dashboard", "Today is " + LocalDate.now() + ". Click a free room to book it."),
                BorderLayout.NORTH);
        top.add(numbers, BorderLayout.CENTER);

        JPanel recent = section("Recent operations", history);
        recent.setPreferredSize(new Dimension(280, 0));
        add(top, BorderLayout.NORTH);
        add(section("Room map (price per night)", map), BorderLayout.CENTER);
        add(recent, BorderLayout.EAST);
    }

    public void refresh() {
        int occupied = 0;
        for (Room room : hotel.getRooms().inOrder()) {
            occupied += hotel.currentStay(room) == null ? 0 : 1;
        }
        long income = 0;
        for (Reservation r : hotel.getReservations()) {
            income += r.getTotal();
        }
        numbers.removeAll();
        addNumber("Free rooms", "" + (hotel.getRooms().size() - occupied), Theme.GREEN);
        addNumber("Occupied rooms", "" + occupied, Theme.RED);
        addNumber("Waiting guests", "" + hotel.getWaiting().size(), Theme.GOLD);
        addNumber("Bookings value (EGP)", String.format("%,d", income), Theme.BLUE);

        drawMap();
        drawHistory();
        revalidate();
        repaint();
    }

    private void addNumber(String name, String value, Color color) {
        Theme.Card card = new Theme.Card(new BorderLayout(0, 2));
        card.add(Theme.label(name, Theme.font(13), Theme.MUTED), BorderLayout.NORTH);
        card.add(Theme.label(value, Theme.bold(28), color == Theme.GOLD ? Theme.TEXT : color), BorderLayout.CENTER);
        numbers.add(card);
    }

    /** In-order traversal is sorted, so the rooms of one floor come together. */
    private void drawMap() {
        map.removeAll();
        int floor = -1;
        JPanel tiles = null;
        for (Room room : hotel.getRooms().inOrder()) {
            if (room.getFloor() != floor) {
                floor = room.getFloor();
                tiles = new JPanel(new GridLayout(0, 4, 10, 10));
                tiles.setOpaque(false);
                JLabel title = Theme.label("Floor " + floor, Theme.bold(13), Theme.MUTED);
                title.setBorder(Theme.padding(6, 0));
                map.add(leftAligned(title));
                map.add(tiles);
                map.add(Box.createVerticalStrut(8));
            }
            tiles.add(new RoomTile(room));
        }
        if (floor == -1) {
            map.add(leftAligned(Theme.label("Add rooms from the Rooms screen", Theme.font(13), Theme.MUTED)));
        }
    }

    private void drawHistory() {
        history.removeAll();
        for (Action action : hotel.getHistory().display()) {
            JLabel time = Theme.label(action.getTime(), Theme.bold(12), Theme.BLUE);
            JLabel text = Theme.label("<html><body width=180>" + escape(action.getDescription()) + "</body></html>",
                    Theme.font(13), Theme.TEXT);
            JPanel line = new JPanel(new BorderLayout(10, 0));
            line.setOpaque(false);
            line.setBorder(Theme.padding(6, 0));
            line.add(time, BorderLayout.WEST);
            line.add(text, BorderLayout.CENTER);
            history.add(line);
        }
        if (hotel.getHistory().isEmpty()) {
            history.add(leftAligned(Theme.label("Your changes will appear here", Theme.font(13), Theme.MUTED)));
        }
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;");
    }

    // ---------- Layout helpers ----------
    private static JPanel column() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.CARD);
        return panel;
    }

    private static JPanel leftAligned(JLabel label) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        panel.add(label);
        return panel;
    }

    private static JPanel section(String title, JPanel content) {
        JPanel topAligned = new JPanel(new BorderLayout());   // keeps the content at the top
        topAligned.setBackground(Theme.CARD);
        topAligned.add(content, BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(topAligned);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.Card card = new Theme.Card(new BorderLayout(0, 8));
        card.add(Theme.label(title, Theme.bold(16), Theme.TEXT), BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    /** One room on the map: green when free, red when occupied. */
    private class RoomTile extends JButton {

        private final Room room;
        private final Reservation stay;

        RoomTile(Room room) {
            this.room = room;
            this.stay = hotel.currentStay(room);
            setPreferredSize(new Dimension(130, 88));
            setBorder(null);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName("Room " + room.getNumber());
            addActionListener(e -> {
                if (stay == null) {
                    frame.bookRoom(room);
                } else {
                    frame.showReservation(stay);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g);
            Color color = stay == null ? Theme.GREEN : Theme.RED;
            g2.setColor(Theme.soft(color));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(getModel().isRollover() || isFocusOwner() ? color : Theme.soft(color).darker());
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(color);
            g2.fillOval(getWidth() - 22, 13, 9, 9);
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.bold(18));
            g2.drawString("" + room.getNumber(), 12, 25);
            g2.setFont(Theme.font(12));
            g2.drawString(room.getType() + String.format("   %,d", room.getPrice()), 12, 47);
            g2.setColor(color);
            g2.setFont(Theme.bold(12));
            g2.drawString(stay == null ? "Free" : stay.getCustomer().getName(), 12, 70);
        }
    }
}
