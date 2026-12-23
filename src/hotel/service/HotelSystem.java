package hotel.service;

import hotel.ds.BinarySearchTree;
import hotel.ds.DoublyLinkedList;
import hotel.ds.HashTable;
import hotel.ds.Queue;
import hotel.ds.Stack;
import hotel.model.Action;
import hotel.model.Customer;
import hotel.model.Reservation;
import hotel.model.Room;
import hotel.model.RoomType;
import hotel.model.WaitingRequest;
import java.time.LocalDate;

/**
 * The brain of the application. It connects the five data structures.
 * Wrong input is reported with IllegalArgumentException, and every
 * successful change is pushed on the history stack so it can be undone.
 */
public class HotelSystem {

    private final BinarySearchTree rooms = new BinarySearchTree();
    private final HashTable customers = new HashTable();
    private final DoublyLinkedList<Reservation> reservations = new DoublyLinkedList<>();
    private Queue waiting = new Queue();
    private final Stack history = new Stack();

    private final FileStorage storage;

    public HotelSystem(FileStorage storage) {
        this.storage = storage;
        storage.load(this);
    }

    // ==================== Rooms (Binary Search Tree) ====================
    public void addRoom(int number, RoomType type, int price) {
        check(number >= 100 && number <= 9999, "Room number must be between 100 and 9999");
        checkPrice(price);
        check(rooms.insert(new Room(number, type, price)), "Room " + number + " already exists");
        done("Added room " + number, () -> rooms.delete(number));
    }

    public void updateRoom(Room room, RoomType type, int price) {
        checkPrice(price);
        RoomType oldType = room.getType();
        int oldPrice = room.getPrice();
        room.setType(type);
        room.setPrice(price);
        done("Updated room " + room.getNumber(), () -> {
            room.setType(oldType);
            room.setPrice(oldPrice);
        });
    }

    public void deleteRoom(Room room) {
        for (Reservation r : reservations) {
            check(r.getRoom() != room, "Room " + room.getNumber() + " has reservations. Delete them first");
        }
        rooms.delete(room.getNumber());
        done("Deleted room " + room.getNumber(), () -> rooms.insert(room));
    }

    // ==================== Customers (Hash Table) ====================
    public void addCustomer(String phone, String name, String nationalId) {
        check(phone.matches("\\+?[0-9]{7,15}"), "Phone must be 7 to 15 digits");
        checkText(name, "Name");
        checkText(nationalId, "National ID");
        check(customers.insert(new Customer(phone, name, nationalId)),
                "This phone number is already registered");
        done("Added customer " + name, () -> customers.delete(phone));
    }

    public void updateCustomer(Customer customer, String name, String nationalId) {
        checkText(name, "Name");
        checkText(nationalId, "National ID");
        String oldName = customer.getName();
        String oldId = customer.getNationalId();
        customer.setName(name);
        customer.setNationalId(nationalId);
        done("Updated customer " + name, () -> {
            customer.setName(oldName);
            customer.setNationalId(oldId);
        });
    }

    public void deleteCustomer(Customer customer) {
        for (Reservation r : reservations) {
            check(r.getCustomer() != customer, customer.getName() + " has reservations. Delete them first");
        }
        for (WaitingRequest w : waiting.display()) {
            check(w.getCustomer() != customer, customer.getName() + " is in the waiting list");
        }
        customers.delete(customer.getPhone());
        done("Deleted customer " + customer.getName(),
                () -> customers.insert(customer));
    }

    // ==================== Reservations (Doubly Linked List) ====================
    public Reservation book(Customer customer, Room room, LocalDate checkIn, int nights) {
        checkStay(customer, checkIn, nights);
        check(!checkIn.isBefore(LocalDate.now()), "Check-in date is in the past");
        checkFree(room, checkIn, nights, null);
        Reservation reservation = new Reservation(nextId(), customer, room, checkIn, nights);
        reservations.addLast(reservation);
        done("Booked room " + room.getNumber() + " for " + customer.getName(),
                () -> reservations.remove(reservation));
        return reservation;
    }

    public void updateReservation(Reservation r, Customer customer, Room room, LocalDate checkIn, int nights) {
        check(r.isActive(), "This guest already checked out");
        checkStay(customer, checkIn, nights);
        check(checkIn.equals(r.getCheckIn()) || !checkIn.isBefore(LocalDate.now()),
                "Check-in date is in the past");
        checkFree(room, checkIn, nights, r);

        Customer oldCustomer = r.getCustomer();
        Room oldRoom = r.getRoom();
        LocalDate oldCheckIn = r.getCheckIn();
        int oldNights = r.getNights();
        int oldPrice = r.getPricePerNight();

        // Same room keeps the agreed price, a new room uses its own price.
        r.change(customer, room, checkIn, nights, room == oldRoom ? oldPrice : room.getPrice());
        done("Updated reservation #" + r.getId(),
                () -> r.change(oldCustomer, oldRoom, oldCheckIn, oldNights, oldPrice));
    }

    public void checkOut(Reservation r) {
        check(r.isActive(), "This guest already checked out");
        check(r.isStaying(), "This stay has not started yet. You can delete it instead");
        r.setActive(false);
        done("Checked out room " + r.getRoom().getNumber(), () -> r.setActive(true));
    }

    public void deleteReservation(Reservation r) {
        int position = reservations.indexOf(r);
        reservations.remove(r);
        done("Deleted reservation #" + r.getId(), () -> reservations.insertAt(position, r));
    }

    /** First free room of this type (smallest number first), or null. */
    public Room findFreeRoom(RoomType type, LocalDate checkIn, int nights) {
        for (Room room : rooms.inOrder()) {
            if (room.getType() == type && isFree(room, checkIn, nights, null)) {
                return room;
            }
        }
        return null;
    }

    /** A room is free when no other booking blocks these dates. */
    public boolean isFree(Room room, LocalDate checkIn, int nights, Reservation ignore) {
        for (Reservation r : reservations) {
            if (r != ignore && r.getRoom() == room && r.blocks(checkIn, checkIn.plusDays(nights))) {
                return false;
            }
        }
        return true;
    }

    /** The guest who is in the room now, or null. */
    public Reservation currentStay(Room room) {
        for (Reservation r : reservations) {
            if (r.getRoom() == room && r.isStaying()) {
                return r;
            }
        }
        return null;
    }

    // ==================== Waiting list (Queue) ====================
    public void addToWaitingList(Customer customer, RoomType type, LocalDate checkIn, int nights) {
        checkStay(customer, checkIn, nights);
        check(!checkIn.isBefore(LocalDate.now()), "Check-in date is in the past");
        check(findFreeRoom(type, checkIn, nights) == null,
                "A " + type + " room is free for these dates. Book it directly");
        Queue before = copyOfWaiting();
        waiting.enqueue(new WaitingRequest(customer, type, checkIn, nights));
        done(customer.getName() + " joined the waiting list", () -> waiting = before);
    }

    /** Books a room for the first guest in line, then removes the guest from the line. */
    public Reservation serveNextWaiting() {
        check(!waiting.isEmpty(), "The waiting list is empty");
        WaitingRequest first = waiting.peek();
        Room room = roomFor(first);
        check(room != null, "No room is ready yet for " + first.getCustomer().getName());

        Queue before = copyOfWaiting();
        waiting.dequeue();
        Reservation reservation = new Reservation(nextId(), first.getCustomer(), room,
                first.getCheckIn(), first.getNights());
        reservations.addLast(reservation);
        done("Served " + first.getCustomer().getName() + " from the waiting list", () -> {
            reservations.remove(reservation);
            waiting = before;
        });
        return reservation;
    }

    /** Builds the line again without this guest, so the others keep their order. */
    public void removeFromWaitingList(WaitingRequest target) {
        Queue before = waiting;
        waiting = new Queue();
        for (WaitingRequest request : before.display()) {
            if (request != target) {
                waiting.enqueue(request);
            }
        }
        done("Removed " + target.getCustomer().getName() + " from the waiting list", () -> waiting = before);
    }

    /** The old line is kept, so Undo can return to it. */
    private Queue copyOfWaiting() {
        Queue copy = new Queue();
        for (WaitingRequest request : waiting.display()) {
            copy.enqueue(request);
        }
        return copy;
    }

    /** The free room that fits a waiting request, or null. */
    public Room roomFor(WaitingRequest request) {
        return request.isExpired() ? null
                : findFreeRoom(request.getType(), request.getCheckIn(), request.getNights());
    }

    // ==================== Undo (Stack) ====================
    /** Reverses the last operation and returns its description. */
    public String undo() {
        check(!history.isEmpty(), "Nothing to undo");
        Action action = history.pop();
        action.undo();
        storage.save(this);
        return action.getDescription();
    }

    private void done(String description, Runnable undo) {
        history.push(new Action(description, undo));
        storage.save(this);
    }

    // ==================== Validation ====================
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    private static void checkText(String text, String field) {
        check(!text.trim().isEmpty(), field + " is required");
        check(!text.contains(FileStorage.SEPARATOR), field + " cannot contain " + FileStorage.SEPARATOR);
    }

    private static void checkPrice(int price) {
        check(price >= 1 && price <= 1000000, "Price must be between 1 and 1,000,000");
    }

    private static void checkStay(Customer customer, LocalDate checkIn, int nights) {
        check(customer != null, "Add a customer first");
        check(nights >= 1 && nights <= 365, "Nights must be between 1 and 365");
    }

    private void checkFree(Room room, LocalDate checkIn, int nights, Reservation ignore) {
        check(room != null, "Choose a room");
        check(isFree(room, checkIn, nights, ignore), "Room " + room.getNumber() + " is booked in these dates");
    }

    private int nextId() {
        int max = 1000;
        for (Reservation r : reservations) {
            max = Math.max(max, r.getId());
        }
        return max + 1;
    }

    // ==================== Getters ====================
    public BinarySearchTree getRooms() {
        return rooms;
    }

    public HashTable getCustomers() {
        return customers;
    }

    public DoublyLinkedList<Reservation> getReservations() {
        return reservations;
    }

    public Queue getWaiting() {
        return waiting;
    }

    public Stack getHistory() {
        return history;
    }
}
