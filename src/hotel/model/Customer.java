package hotel.model;

public class Customer {

    private final String phone;
    private String name;
    private String nationalId;

    public Customer(String phone, String name, String nationalId) {
        this.phone = phone;
        this.name = name;
        this.nationalId = nationalId;
    }

    public String getPhone() {
        return phone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    @Override
    public String toString() {
        return name + "  (" + phone + ")";
    }
}
