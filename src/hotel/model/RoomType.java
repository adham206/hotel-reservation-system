package hotel.model;

public enum RoomType {
    SINGLE("Single"), DOUBLE("Double"), SUITE("Suite");

    private final String label;

    RoomType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
