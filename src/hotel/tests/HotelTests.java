package hotel.tests;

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
import hotel.service.FileStorage;
import hotel.service.HotelSystem;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;

/** Test cases without any library. In NetBeans: right click, Run File. */
public class HotelTests {

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        testDoublyLinkedList();
        testStack();
        testQueue();
        testBinarySearchTree();
        testHashTable();
        testHotel();
        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testDoublyLinkedList() {
        title("Doubly Linked List");
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        list.addLast(20);
        list.addLast(40);
        list.addFirst(10);
        list.insertAt(2, 30);
        test("Insert first, last and middle", "[10, 20, 30, 40]", list);
        test("Backward traversal", "[40, 30, 20, 10]", list.backward());
        test("Search for an existing value", 2, list.indexOf(30));
        test("Search for a missing value", null, list.find(99));
        list.remove(20);
        test("Delete from the middle", "[10, 30, 40]", list);
        list.remove(10);
        list.remove(40);
        test("Delete head and tail", "[30]", list);
        test("Delete a missing value", false, list.remove(99));
        list.remove(30);
        test("Delete the last item", true, list.isEmpty() && list.getHead() == null && list.getTail() == null);
    }

    private static void testStack() {
        title("Stack");
        Stack stack = new Stack();
        for (String name : new String[]{"A", "B", "C"}) {
            stack.push(new Action(name, null));
        }
        test("Peek returns the last item", "C", stack.peek().getDescription());
        test("Peek does not remove", 3, stack.size());
        test("Pop is LIFO", "CBA", stack.pop().getDescription() + stack.pop().getDescription()
                + stack.pop().getDescription());
        test("Pop from an empty stack", null, stack.pop());
    }

    private static void testQueue() {
        title("Queue");
        Queue queue = new Queue();
        WaitingRequest first = new WaitingRequest(null, RoomType.SINGLE, LocalDate.now(), 1);
        WaitingRequest second = new WaitingRequest(null, RoomType.SUITE, LocalDate.now(), 2);
        queue.enqueue(first);
        queue.enqueue(second);
        test("Display from front to rear", true, queue.display().indexOf(first) == 0
                && queue.display().indexOf(second) == 1);
        test("Dequeue is FIFO", true, queue.dequeue() == first && queue.dequeue() == second);
        test("Dequeue from an empty queue", null, queue.dequeue());
        queue.enqueue(second);
        test("Enqueue again after it was empty", true, queue.peek() == second && queue.size() == 1);
    }

    private static void testBinarySearchTree() {
        title("Binary Search Tree");
        BinarySearchTree tree = new BinarySearchTree();
        for (int number : new int[]{50, 30, 70, 20, 40, 60, 80}) {
            tree.insert(new Room(number, RoomType.SINGLE, 100));
        }
        test("In-order is sorted", "20 30 40 50 60 70 80 ", numbers(tree.inOrder()));
        test("Pre-order", "50 30 20 40 70 60 80 ", numbers(tree.preOrder()));
        test("Post-order", "20 40 30 60 80 70 50 ", numbers(tree.postOrder()));
        test("Search for an existing room", 60, tree.search(60).getNumber());
        test("Search for a missing room", null, tree.search(99));
        test("Duplicate number is refused", false, tree.insert(new Room(50, RoomType.SUITE, 100)));
        tree.delete(20);
        test("Delete a node with no children", "30 40 50 60 70 80 ", numbers(tree.inOrder()));
        tree.delete(30);
        test("Delete a node with one child", "50 40 70 60 80 ", numbers(tree.preOrder()));
        tree.delete(50);
        test("Delete the root with two children", "60 40 70 80 ", numbers(tree.preOrder()));
    }

    private static String numbers(DoublyLinkedList<Room> rooms) {
        String text = "";
        for (Room room : rooms) {
            text += room.getNumber() + " ";
        }
        return text;
    }

    private static void testHashTable() {
        title("Hash Table");
        HashTable table = new HashTable();
        // 'A' = 65, 'L' = 76 and 'W' = 87: the remainder of all of them by 11 is 10.
        for (String phone : new String[]{"A", "L", "W"}) {
            table.insert(new Customer(phone, "Name " + phone, "ID"));
        }
        test("Collision: three keys in one bucket", "10 10 10",
                table.hash("A") + " " + table.hash("L") + " " + table.hash("W"));
        test("Search inside a chain", "Name L", table.search("L").getName());
        table.delete("L");
        test("Delete from the middle of a chain", true,
                table.search("L") == null && table.search("A") != null && table.search("W") != null);
        test("Duplicate phone is refused", false, table.insert(new Customer("A", "Other", "ID")));
        test("Delete a missing phone", false, table.delete("Z"));
    }

    private static void testHotel() throws Exception {
        title("Hotel System");
        File folder = Files.createTempDirectory("hotel-test").toFile();
        HotelSystem hotel = new HotelSystem(new FileStorage(folder.getPath()));
        LocalDate today = LocalDate.now();

        hotel.addRoom(101, RoomType.SINGLE, 900);
        hotel.addRoom(201, RoomType.SUITE, 3000);
        hotel.addCustomer("01000000001", "Omar", "ID-1");
        hotel.addCustomer("01000000002", "Mariam", "ID-2");
        hotel.addCustomer("01000000003", "Youssef", "ID-3");
        Customer omar = hotel.getCustomers().search("01000000001");
        Customer mariam = hotel.getCustomers().search("01000000002");
        Customer youssef = hotel.getCustomers().search("01000000003");
        Room single = hotel.getRooms().search(101);
        Room suite = hotel.getRooms().search(201);

        testError("Duplicate room", "Room 101 already exists", () -> hotel.addRoom(101, RoomType.SUITE, 500));
        testError("Wrong phone", "Phone must be 7 to 15 digits", () -> hotel.addCustomer("abc", "X", "1"));
        testError("Date in the past", "Check-in date is in the past",
                () -> hotel.book(omar, single, today.minusDays(1), 1));

        Reservation stay = hotel.book(omar, suite, today, 3);
        test("Total price of 3 nights", 9000, stay.getTotal());
        testError("Overlapping dates", "Room 201 is booked in these dates",
                () -> hotel.book(mariam, suite, today.plusDays(2), 2));
        Reservation next = hotel.book(mariam, suite, today.plusDays(3), 1);
        test("Booking from the check-out day", "Upcoming", next.getStatus());
        testError("Delete a booked room", "Room 201 has reservations. Delete them first",
                () -> hotel.deleteRoom(suite));

        hotel.updateRoom(suite, RoomType.SUITE, 4000);
        test("New price does not change old bookings", 9000, stay.getTotal());
        hotel.undo();
        test("Undo a room update", 3000, suite.getPrice());

        hotel.deleteReservation(stay);
        hotel.undo();
        test("Undo returns a booking to its position", 0, hotel.getReservations().indexOf(stay));

        // Mariam and Youssef both want the suite. Mariam came first.
        hotel.addToWaitingList(mariam, RoomType.SUITE, today, 1);
        hotel.addToWaitingList(youssef, RoomType.SUITE, today, 1);
        testError("No room is ready yet", "No room is ready yet for Mariam", hotel::serveNextWaiting);
        hotel.checkOut(stay);
        test("Serve the first guest in line", "Mariam", hotel.serveNextWaiting().getCustomer().getName());
        test("The next guest becomes first", "Youssef", hotel.getWaiting().peek().getCustomer().getName());
        hotel.undo();
        test("Undo puts the guest back in front", "Mariam", hotel.getWaiting().peek().getCustomer().getName());

        HotelSystem reopened = new HotelSystem(new FileStorage(folder.getPath()));
        test("Files: all the records are loaded again", "2 3 2 2",
                reopened.getRooms().size() + " " + reopened.getCustomers().size() + " "
                + reopened.getReservations().size() + " " + reopened.getWaiting().size());

        while (!hotel.getHistory().isEmpty()) {
            hotel.undo();
        }
        test("Undo everything gives an empty hotel", "0 0 0 0",
                hotel.getRooms().size() + " " + hotel.getCustomers().size() + " "
                + hotel.getReservations().size() + " " + hotel.getWaiting().size());

        for (File file : folder.listFiles()) {
            file.delete();
        }
        folder.delete();
    }

    // ---------- Small test helpers ----------
    private static void title(String name) {
        System.out.println("\n== " + name + " ==");
    }

    private static void test(String name, Object expected, Object actual) {
        boolean ok = String.valueOf(expected).equals(String.valueOf(actual));
        System.out.println((ok ? "PASS  " : "FAIL  ") + name
                + (ok ? "" : "   expected " + expected + " but got " + actual));
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }

    private static void testError(String name, String expectedMessage, Runnable code) {
        String message = "no error";
        try {
            code.run();
        } catch (RuntimeException e) {
            message = e.getMessage();
        }
        test(name, expectedMessage, message);
    }
}
