package hotel.ui;

import hotel.ds.DoublyLinkedList;
import hotel.model.Customer;
import hotel.model.Reservation;
import hotel.model.Room;
import hotel.model.RoomType;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Reservations screen. The records come from the Doubly Linked List. */
public class ReservationsPanel extends RecordPanel<Reservation> {

    /** The node on the navigation card. Previous and Next follow its links. */
    private DoublyLinkedList.Node<Reservation> current;
    private final JLabel cardTitle = Theme.label("", Theme.bold(16), Theme.TEXT);
    private final JLabel cardDetails = Theme.label("", Theme.font(13), Theme.MUTED);

    public ReservationsPanel(MainFrame frame) {
        super(frame, "Reservations", "Stored in a Doubly Linked List. Walk forward and backward with the buttons below.",
                "Guest, room or #", "#", "Guest", "Room", "Check-in", "Check-out", "Total", "Status");
        addButton("Check out", Theme.CARD, this::showBill);
        addButton("Edit", Theme.CARD, this::edit);
        addButton("Delete", Theme.CARD, r -> frame.run("Reservation deleted", () -> hotel.deleteReservation(r)));
        buttons.add(new Theme.Button("+ Book", Theme.BLUE, () -> book(null)));

        JPanel text = new JPanel(new BorderLayout(0, 3));
        text.setOpaque(false);
        text.add(cardTitle, BorderLayout.NORTH);
        text.add(cardDetails, BorderLayout.CENTER);
        JPanel arrows = Theme.row(FlowLayout.RIGHT,
                new Theme.Button("First", Theme.CARD, () -> show(hotel.getReservations().getHead())),
                new Theme.Button("Previous", Theme.NAVY, () -> show(current == null ? null : current.prev)),
                new Theme.Button("Next", Theme.NAVY, () -> show(current == null ? null : current.next)),
                new Theme.Button("Last", Theme.CARD, () -> show(hotel.getReservations().getTail())));
        Theme.Card card = new Theme.Card(new BorderLayout());
        card.add(text, BorderLayout.CENTER);
        card.add(arrows, BorderLayout.EAST);
        add(card, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (selected() != null) {
                current = hotel.getReservations().find(selected());
                showCard();
            }
        });
    }

    @Override
    protected DoublyLinkedList<Reservation> find(String text) {
        DoublyLinkedList<Reservation> result = new DoublyLinkedList<>();
        for (Reservation r : hotel.getReservations()) {
            String all = "#" + r.getId() + " " + r.getCustomer() + " " + r.getRoom().getNumber() + " " + r.getStatus();
            if (all.toLowerCase().contains(text)) {
                result.addLast(r);
            }
        }
        return result;
    }

    @Override
    protected Object[] row(Reservation r) {
        return new Object[]{r.getId(), r.getCustomer().getName(), r.getRoom().getNumber(), r.getCheckIn(),
            r.getCheckOut(), String.format("%,d EGP", r.getTotal()), r.getStatus()};
    }

    // ==================== Navigation card ====================
    @Override
    public void refresh() {
        super.refresh();
        DoublyLinkedList<Reservation> list = hotel.getReservations();
        current = current == null ? null : list.find(current.data);
        if (current == null) {
            current = list.getHead();
        }
        showCard();
    }

    private void show(DoublyLinkedList.Node<Reservation> node) {
        if (node == null) {
            frame.message("No more reservations in this direction", Theme.RED);
        } else {
            current = node;
            select(node.data);
            showCard();
        }
    }

    private void showCard() {
        if (current == null) {
            cardTitle.setText("No reservations yet");
            cardDetails.setText("Press + Book to add the first one");
            return;
        }
        Reservation r = current.data;
        cardTitle.setText("#" + r.getId() + "   " + r.getCustomer().getName() + "   Room " + r.getRoom().getNumber());
        cardDetails.setText((hotel.getReservations().indexOf(r) + 1) + " of " + hotel.getReservations().size()
                + "     " + r.getNights() + " nights x " + String.format("%,d", r.getPricePerNight())
                + " EGP     " + r.getStatus());
    }

    // ==================== Check out ====================
    /** Shows the bill first. The guest checks out after pressing Paid. */
    private void showBill(Reservation r) {
        if (!r.isStaying()) {
            frame.run("", () -> hotel.checkOut(r));      // shows why it is not possible
            return;
        }
        new Form(this, "Bill of reservation #" + r.getId())
                .add("Guest", billLine(r.getCustomer().getName()))
                .add("Room", billLine(r.getRoom().getNumber() + "  " + r.getRoom().getType()))
                .add("Stay", billLine(r.getCheckIn() + "  to  " + r.getCheckOut()))
                .add("Nights", billLine(r.getNights() + " x " + String.format("%,d EGP", r.getPricePerNight())))
                .add("Total", Theme.label(String.format("%,d EGP", r.getTotal()), Theme.bold(22), Theme.GREEN))
                .open("Paid, check out", () -> frame.save("Guest checked out", () -> hotel.checkOut(r)));
    }

    private JLabel billLine(String text) {
        return Theme.label(text, Theme.font(14), Theme.TEXT);
    }

    // ==================== Book and edit ====================
    /** Books the given room, or the first free room of the chosen type. */
    public void book(Room room) {
        JComboBox<Customer> customer = customerBox();
        JComboBox<RoomType> type = RoomsPanel.typeBox();
        JTextField checkIn = Theme.field("" + LocalDate.now());
        JTextField nights = Theme.field("1");

        Form form = new Form(this, room == null ? "New reservation" : "Book room " + room.getNumber());
        form.add("Guest", customer);
        if (room == null) {
            form.add("Room type", type);
        }
        form.add("Check-in", checkIn).add("Nights", nights).open("Book", () -> {
            Customer guest = (Customer) customer.getSelectedItem();
            RoomType wanted = (RoomType) type.getSelectedItem();
            LocalDate from = Form.date(checkIn.getText());
            int count = Form.number(nights.getText(), "Nights");
            Room free = room != null ? room : hotel.findFreeRoom(wanted, from, count);
            if (free != null) {
                frame.save("Room " + free.getNumber() + " booked", () -> hotel.book(guest, free, from, count));
            } else if (askToWait(wanted)) {
                frame.save("Added to the waiting list",
                        () -> hotel.addToWaitingList(guest, wanted, from, count));
            } else {
                throw new IllegalArgumentException("No " + wanted + " room is free for these dates");
            }
        });
    }

    private boolean askToWait(RoomType type) {
        return JOptionPane.showConfirmDialog(this,
                "No " + type + " room is free for these dates.\nAdd the guest to the waiting list?",
                "Hotel is full", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    @Override
    protected void edit(Reservation r) {
        if (!r.isActive()) {
            frame.message("This guest already checked out", Theme.RED);
            return;
        }
        JComboBox<Customer> customer = customerBox();
        customer.setSelectedItem(r.getCustomer());
        JComboBox<Room> room = Theme.comboBox();
        for (Room item : hotel.getRooms().inOrder()) {
            room.addItem(item);
        }
        room.setSelectedItem(r.getRoom());
        JTextField checkIn = Theme.field("" + r.getCheckIn());
        JTextField nights = Theme.field("" + r.getNights());
        new Form(this, "Edit reservation #" + r.getId())
                .add("Guest", customer).add("Room", room).add("Check-in", checkIn).add("Nights", nights)
                .open("Save", () -> frame.save("Reservation updated", () -> hotel.updateReservation(r,
                        (Customer) customer.getSelectedItem(), (Room) room.getSelectedItem(),
                        Form.date(checkIn.getText()), Form.number(nights.getText(), "Nights"))));
    }

    private JComboBox<Customer> customerBox() {
        JComboBox<Customer> box = Theme.comboBox();
        for (Customer customer : hotel.getCustomers().display()) {
            box.addItem(customer);
        }
        return box;
    }
}
