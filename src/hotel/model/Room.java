package hotel.model;

public class Room {

    private final int number;
    private RoomType type;
    private int price;

    public Room(int number, RoomType type, int price) {
        this.number = number;
        this.type = type;
        this.price = price;
    }

    public int getNumber() {
        return number;
    }

    public RoomType getType() {
        return type;
    }

    public void setType(RoomType type) {
        this.type = type;
    }

    /** Price of one night in EGP. */
    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    /** Rooms 101, 102... are on floor 1, rooms 201, 202... on floor 2. */
    public int getFloor() {
        return number / 100;
    }

    @Override
    public String toString() {
        return number + "  -  " + type + "  -  " + price + " EGP";
    }
}
