package hotel.model;

import java.time.LocalDate;

public class WaitingRequest {

    private final Customer customer;
    private final RoomType type;
    private final LocalDate checkIn;
    private final int nights;

    public WaitingRequest(Customer customer, RoomType type, LocalDate checkIn, int nights) {
        this.customer = customer;
        this.type = type;
        this.checkIn = checkIn;
        this.nights = nights;
    }

    public Customer getCustomer() {
        return customer;
    }

    public RoomType getType() {
        return type;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public int getNights() {
        return nights;
    }

    public boolean isExpired() {
        return checkIn.isBefore(LocalDate.now());
    }
}
