package hotel.service;

import hotel.model.Customer;
import hotel.model.Reservation;
import hotel.model.Room;
import hotel.model.RoomType;
import hotel.model.WaitingRequest;
import java.time.LocalDate;

/** Sample records for the first run, so the screens are not empty. */
public class DemoData {

    public static void fill(HotelSystem hotel) {
        // This insertion order gives a balanced tree.
        int[] numbers = {204, 102, 302, 101, 104, 202, 304, 103, 201, 203, 301, 303};
        for (int number : numbers) {
            int door = number % 100;
            RoomType type = door <= 2 ? RoomType.SINGLE : door == 3 ? RoomType.DOUBLE : RoomType.SUITE;
            int price = type == RoomType.SINGLE ? 900 : type == RoomType.DOUBLE ? 1500 : 3200;
            hotel.getRooms().insert(new Room(number, type, price));
        }

        String[] names = {"Omar Khaled", "Mariam Adel", "Youssef Samir", "Nour Hassan",
            "Salma Tarek", "Karim Mostafa", "Laila Ashraf"};
        for (int i = 0; i < names.length; i++) {
            String phone = "0100000" + (1001 + i * 137);
            hotel.getCustomers().insert(new Customer(phone, names[i], "ID-" + (5001 + i)));
        }

        LocalDate today = LocalDate.now();
        book(hotel, 0, 101, today.minusDays(6), 3).setActive(false);
        book(hotel, 1, 104, today.minusDays(1), 4);
        book(hotel, 2, 204, today, 3);
        book(hotel, 3, 304, today, 2);
        book(hotel, 4, 203, today.minusDays(2), 5);
        book(hotel, 0, 302, today.plusDays(3), 2);

        // All the suites are full tonight, so these two guests have to wait.
        hotel.getWaiting().enqueue(new WaitingRequest(customer(hotel, 5), RoomType.SUITE, today, 2));
        hotel.getWaiting().enqueue(new WaitingRequest(customer(hotel, 6), RoomType.SUITE, today.plusDays(1), 1));
    }

    private static Customer customer(HotelSystem hotel, int i) {
        return hotel.getCustomers().search("0100000" + (1001 + i * 137));
    }

    private static Reservation book(HotelSystem hotel, int customer, int room, LocalDate checkIn, int nights) {
        Reservation r = new Reservation(1001 + hotel.getReservations().size(), customer(hotel, customer),
                hotel.getRooms().search(room), checkIn, nights);
        hotel.getReservations().addLast(r);
        return r;
    }
}
