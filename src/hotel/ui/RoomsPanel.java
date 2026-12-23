package hotel.ui;

import hotel.ds.DoublyLinkedList;
import hotel.model.Room;
import hotel.model.RoomType;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Rooms screen. The records come from the Binary Search Tree. */
public class RoomsPanel extends RecordPanel<Room> {

    public RoomsPanel(MainFrame frame) {
        super(frame, "Rooms", "Stored in a Binary Search Tree. In-order traversal shows them sorted by number.",
                "Room number or type", "Room", "Floor", "Type", "Price / night", "Today", "Guest");
        addButton("Edit", Theme.CARD, this::edit);
        addButton("Delete", Theme.CARD, room ->
                frame.run("Room deleted", () -> hotel.deleteRoom(room)));
        buttons.add(new Theme.Button("+ Add room", Theme.BLUE, this::add));
    }

    @Override
    protected DoublyLinkedList<Room> find(String text) {
        DoublyLinkedList<Room> result = new DoublyLinkedList<>();
        if (text.matches("[0-9]{3,4}")) {                 // full number: O(log n) tree search
            Room room = hotel.getRooms().search(Integer.parseInt(text));
            if (room != null) {
                result.addLast(room);
            }
            return result;
        }
        for (Room room : hotel.getRooms().inOrder()) {
            if ((room.getNumber() + " " + room.getType()).toLowerCase().contains(text)) {
                result.addLast(room);
            }
        }
        return result;
    }

    @Override
    protected Object[] row(Room room) {
        boolean free = hotel.currentStay(room) == null;
        return new Object[]{room.getNumber(), room.getFloor(), room.getType(),
            String.format("%,d EGP", room.getPrice()), free ? "Free" : "Occupied",
            free ? "" : hotel.currentStay(room).getCustomer().getName()};
    }

    private void add() {
        JTextField number = Theme.field("");
        JTextField price = Theme.field("");
        JComboBox<RoomType> type = typeBox();
        new Form(this, "Add room").add("Room number", number).add("Type", type).add("Price per night", price)
                .open("Add", () -> frame.save("Room added", () -> hotel.addRoom(
                        Form.number(number.getText(), "Room number"),
                        (RoomType) type.getSelectedItem(),
                        Form.number(price.getText(), "Price"))));
    }

    @Override
    protected void edit(Room room) {
        JTextField price = Theme.field("" + room.getPrice());
        JComboBox<RoomType> type = typeBox();
        type.setSelectedItem(room.getType());
        new Form(this, "Edit room " + room.getNumber()).add("Type", type).add("Price per night", price)
                .open("Save", () -> frame.save("Room updated", () -> hotel.updateRoom(room,
                        (RoomType) type.getSelectedItem(), Form.number(price.getText(), "Price"))));
    }

    static JComboBox<RoomType> typeBox() {
        JComboBox<RoomType> box = Theme.comboBox();
        for (RoomType type : RoomType.values()) {
            box.addItem(type);
        }
        return box;
    }
}
