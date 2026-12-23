package hotel.ui;

import hotel.ds.DoublyLinkedList;
import hotel.model.Customer;
import hotel.model.Reservation;
import javax.swing.JTextField;

/** Customers screen. The records come from the Hash Table. */
public class CustomersPanel extends RecordPanel<Customer> {

    public CustomersPanel(MainFrame frame) {
        super(frame, "Customers", "Stored in a Hash Table. The phone number is the key, so finding a guest is O(1).",
                "Phone or name", "Phone", "Name", "National ID", "Reservations");
        addButton("Edit", Theme.CARD, this::edit);
        addButton("Delete", Theme.CARD, customer ->
                frame.run("Customer deleted", () -> hotel.deleteCustomer(customer)));
        buttons.add(new Theme.Button("+ Add customer", Theme.BLUE, this::add));
    }

    @Override
    protected DoublyLinkedList<Customer> find(String text) {
        DoublyLinkedList<Customer> result = new DoublyLinkedList<>();
        Customer exact = hotel.getCustomers().search(text);   // full phone: O(1) hash search
        if (exact != null) {
            result.addLast(exact);
            return result;
        }
        for (Customer c : hotel.getCustomers().display()) {
            if ((c.getPhone() + " " + c.getName()).toLowerCase().contains(text)) {
                result.addLast(c);
            }
        }
        return result;
    }

    @Override
    protected Object[] row(Customer customer) {
        int count = 0;
        for (Reservation r : hotel.getReservations()) {
            if (r.getCustomer() == customer) {
                count++;
            }
        }
        return new Object[]{customer.getPhone(), customer.getName(), customer.getNationalId(), count};
    }

    private void add() {
        JTextField phone = Theme.field("");
        JTextField name = Theme.field("");
        JTextField id = Theme.field("");
        new Form(this, "Add customer").add("Phone", phone).add("Name", name).add("National ID", id)
                .open("Add", () -> frame.save("Customer added", () -> hotel.addCustomer(
                        phone.getText().trim(), name.getText().trim(), id.getText().trim())));
    }

    @Override
    protected void edit(Customer customer) {
        JTextField name = Theme.field(customer.getName());
        JTextField id = Theme.field(customer.getNationalId());
        new Form(this, "Edit " + customer.getPhone()).add("Name", name).add("National ID", id)
                .open("Save", () -> frame.save("Customer updated", () -> hotel.updateCustomer(customer,
                        name.getText().trim(), id.getText().trim())));
    }
}
