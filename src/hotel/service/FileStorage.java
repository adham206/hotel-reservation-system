package hotel.service;

import hotel.model.Customer;
import hotel.model.Reservation;
import hotel.model.Room;
import hotel.model.RoomType;
import hotel.model.WaitingRequest;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;

/**
 * Saves the hotel in four simple text files, one record in each line.
 * Example from rooms.txt:  101|SINGLE|900
 */
public class FileStorage {

    static final String SEPARATOR = "|";

    private final File folder;

    public FileStorage(String folderName) {
        folder = new File(folderName);
    }

    // ==================== Save ====================
    public void save(HotelSystem hotel) {
        // Pre-order keeps the shape of the tree when we insert the rooms again.
        StringBuilder rooms = new StringBuilder();
        for (Room r : hotel.getRooms().preOrder()) {
            addLine(rooms, r.getNumber(), r.getType().name(), r.getPrice());
        }
        StringBuilder customers = new StringBuilder();
        for (Customer c : hotel.getCustomers().display()) {
            addLine(customers, c.getPhone(), c.getName(), c.getNationalId());
        }
        StringBuilder reservations = new StringBuilder();
        for (Reservation r : hotel.getReservations()) {
            addLine(reservations, r.getId(), r.getCustomer().getPhone(), r.getRoom().getNumber(),
                    r.getCheckIn(), r.getNights(), r.getPricePerNight(), r.isActive());
        }
        StringBuilder waiting = new StringBuilder();
        for (WaitingRequest w : hotel.getWaiting().display()) {
            addLine(waiting, w.getCustomer().getPhone(), w.getType().name(), w.getCheckIn(), w.getNights());
        }
        write("rooms.txt", rooms);
        write("customers.txt", customers);
        write("reservations.txt", reservations);
        write("waiting.txt", waiting);
    }

    private void addLine(StringBuilder text, Object... fields) {
        for (int i = 0; i < fields.length; i++) {
            text.append(i == 0 ? "" : SEPARATOR).append(fields[i]);
        }
        text.append("\n");
    }

    private void write(String fileName, StringBuilder text) {
        folder.mkdirs();
        try (PrintWriter writer = new PrintWriter(new File(folder, fileName), "UTF-8")) {
            writer.print(text);
            if (writer.checkError()) {
                throw new IOException("Could not write " + fileName);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ==================== Load ====================
    public void load(HotelSystem hotel) {
        read("rooms.txt", f -> {
            hotel.getRooms().insert(new Room(Integer.parseInt(f[0]), RoomType.valueOf(f[1]), Integer.parseInt(f[2])));
        });
        read("customers.txt", f ->
                hotel.getCustomers().insert(new Customer(f[0], f[1], f[2])));
        read("reservations.txt", f -> {
            Customer customer = findCustomer(hotel, f[1]);
            Room room = hotel.getRooms().search(Integer.parseInt(f[2]));
            LocalDate checkIn = LocalDate.parse(f[3]);
            int nights = Integer.parseInt(f[4]);
            Reservation r = new Reservation(Integer.parseInt(f[0]), customer, room, checkIn, nights);
            r.change(customer, room, checkIn, nights, Integer.parseInt(f[5]));
            r.setActive(Boolean.parseBoolean(f[6]));
            hotel.getReservations().addLast(r);
        });
        read("waiting.txt", f ->
                hotel.getWaiting().enqueue(new WaitingRequest(findCustomer(hotel, f[0]),
                        RoomType.valueOf(f[1]), LocalDate.parse(f[2]), Integer.parseInt(f[3]))));
    }

    private Customer findCustomer(HotelSystem hotel, String phone) {
        Customer customer = hotel.getCustomers().search(phone);
        if (customer == null) {
            throw new IllegalArgumentException("Unknown customer " + phone);
        }
        return customer;
    }

    /** What to do with the fields of one line. */
    private interface LineReader {
        void read(String[] fields);
    }

    private void read(String fileName, LineReader reader) {
        File file = new File(folder, fileName);
        if (!file.exists()) {
            return;
        }
        String line = "";
        try (BufferedReader in = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    reader.read(line.split("\\|"));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (RuntimeException e) {
            throw new IllegalStateException("Bad line in " + file.getPath() + ":\n" + line, e);
        }
    }
}
