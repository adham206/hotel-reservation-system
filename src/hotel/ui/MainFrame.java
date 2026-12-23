package hotel.ui;

import hotel.model.Reservation;
import hotel.model.Room;
import hotel.service.HotelSystem;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.UncheckedIOException;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/** The main window: the menu on the left and one screen on the right. */
public class MainFrame extends JFrame {

    private static final String[] SCREENS = {"Dashboard", "Rooms", "Customers", "Reservations",
        "Waiting list", "Data structures"};

    private final HotelSystem hotel;
    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final Theme.Button[] menu = new Theme.Button[SCREENS.length];
    private final Theme.Button undo;
    private final JLabel message = Theme.label(" ", Theme.bold(13), Theme.GREEN);
    private final Timer hideMessage = new Timer(4000, e -> message.setText(" "));

    private final DashboardPanel dashboard;
    private final RoomsPanel rooms;
    private final CustomersPanel customers;
    private final ReservationsPanel reservations;
    private final WaitingPanel waiting;
    private final StructuresPanel structures;

    public MainFrame(HotelSystem hotel) {
        super("Hotel Reservation System");
        this.hotel = hotel;
        hideMessage.setRepeats(false);
        undo = new Theme.Button("Undo", Theme.GOLD, this::undo);

        dashboard = new DashboardPanel(this);
        rooms = new RoomsPanel(this);
        customers = new CustomersPanel(this);
        reservations = new ReservationsPanel(this);
        waiting = new WaitingPanel(this);
        structures = new StructuresPanel(this);
        JPanel[] panels = {dashboard, rooms, customers, reservations, waiting, structures};
        screens.setOpaque(false);
        for (int i = 0; i < SCREENS.length; i++) {
            screens.add(panels[i], SCREENS[i]);
        }

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setBackground(Theme.BACKGROUND);
        right.setBorder(Theme.padding(22, 26));
        right.add(screens, BorderLayout.CENTER);
        right.add(message, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(createMenu(), BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1080, 660));
        setLocationRelativeTo(null);
        refresh();
        open("Dashboard");
    }

    private JPanel createMenu() {
        JPanel title = new JPanel(new GridLayout(2, 1));
        title.setOpaque(false);
        title.setBorder(Theme.padding(6, 8));
        title.add(Theme.label("Grand Hotel", Theme.bold(21), Color.WHITE));
        title.add(Theme.label("Reservation System", Theme.font(13), Theme.GOLD));

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 6));
        buttons.setOpaque(false);
        for (int i = 0; i < SCREENS.length; i++) {
            String name = SCREENS[i];
            menu[i] = new Theme.Button(name, Theme.NAVY, () -> open(name));
            menu[i].setIcon(new MenuIcon(i));
            menu[i].setIconTextGap(12);
            menu[i].setHorizontalAlignment(SwingConstants.LEFT);
            menu[i].setPreferredSize(new Dimension(190, 42));
            buttons.add(menu[i]);
        }
        JPanel top = new JPanel(new BorderLayout(0, 24));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.CENTER);

        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.NAVY);
        side.setBorder(Theme.padding(20, 14));
        side.add(top, BorderLayout.NORTH);
        side.add(undo, BorderLayout.SOUTH);
        return side;
    }

    // ==================== Navigation ====================
    public final void open(String screen) {
        cards.show(screens, screen);
        for (Theme.Button button : menu) {
            button.setColor(button.getText().equals(screen) ? Theme.NAVY_LIGHT : Theme.NAVY);
        }
    }

    public void bookRoom(Room room) {
        reservations.book(room);
    }

    public void showReservation(Reservation reservation) {
        open("Reservations");
        reservations.select(reservation);
    }

    // ==================== Running operations ====================
    /** Runs an operation. Wrong input is thrown back, so a form can show it. */
    public void save(String success, Runnable operation) {
        try {
            operation.run();
            message(success, Theme.GREEN);
        } catch (UncheckedIOException e) {
            JOptionPane.showMessageDialog(this, "The change was made, but it could not be saved to the files.\n"
                    + e.getMessage(), "Saving problem", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    /** Runs an operation. Wrong input is shown at the bottom of the window. */
    public void run(String success, Runnable operation) {
        try {
            save(success, operation);
        } catch (IllegalArgumentException e) {
            message(e.getMessage(), Theme.RED);
        }
    }

    private void undo() {
        String description = hotel.getHistory().peek().getDescription();
        run("Undone: " + description, hotel::undo);
    }

    public void message(String text, Color color) {
        message.setText(text);
        message.setForeground(color);
        hideMessage.restart();
    }

    private void refresh() {
        dashboard.refresh();
        rooms.refresh();
        customers.refresh();
        reservations.refresh();
        waiting.refresh();
        structures.refresh();
        int count = hotel.getHistory().size();
        undo.setEnabled(count > 0);
        undo.setText(count > 0 ? "Undo (" + count + ")" : "Undo");
        undo.setToolTipText(count > 0 ? hotel.getHistory().peek().getDescription() : null);
    }

    public HotelSystem getHotel() {
        return hotel;
    }
}
