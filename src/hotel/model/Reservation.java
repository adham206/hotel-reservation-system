package hotel.model;

import java.time.LocalDate;

public class Reservation {

    private final int id;
    private Customer customer;
    private Room room;
    private LocalDate checkIn;
    private int nights;
    private int pricePerNight;
    private boolean active = true;

    public Reservation(int id, Customer customer, Room room, LocalDate checkIn, int nights) {
        this.id = id;
        change(customer, room, checkIn, nights, room.getPrice());
    }

    public final void change(Customer customer, Room room, LocalDate checkIn, int nights, int pricePerNight) {
        this.customer = customer;
        this.room = room;
        this.checkIn = checkIn;
        this.nights = nights;
        this.pricePerNight = pricePerNight;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public int getNights() {
        return nights;
    }

    public int getPricePerNight() {
        return pricePerNight;
    }

    public LocalDate getCheckOut() {
        return checkIn.plusDays(nights);
    }

    public int getTotal() {
        return nights * pricePerNight;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isStaying() {
        return active && !checkIn.isAfter(LocalDate.now());
    }

    public boolean isOverdue() {
        return active && getCheckOut().isBefore(LocalDate.now());
    }

    public boolean blocks(LocalDate from, LocalDate to) {
        LocalDate end = isOverdue() ? LocalDate.now().plusDays(1) : getCheckOut();
        return active && checkIn.isBefore(to) && from.isBefore(end);
    }

    public String getStatus() {
        if (!active) {
            return "Checked out";
        }
        return isOverdue() ? "Overdue" : isStaying() ? "Staying" : "Upcoming";
    }
}
