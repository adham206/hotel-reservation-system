package hotel.ds;

import hotel.model.Customer;

public class HashTable {

    public static class Node {
        public Customer customer;
        public Node next;
    }

    public static final int CAPACITY = 11;

    private final Node[] buckets = new Node[CAPACITY];
    private int size;

    public int hash(String phone) {
        int sum = 0;
        for (int i = 0; i < phone.length(); i++) {
            sum = (sum * 31 + phone.charAt(i)) % CAPACITY;
        }
        return sum;
    }

    /** Returns false when the phone number already exists. */
    public boolean insert(Customer customer) {
        if (search(customer.getPhone()) != null) {
            return false;
        }
        int index = hash(customer.getPhone());
        Node node = new Node();
        node.customer = customer;
        node.next = buckets[index];
        buckets[index] = node;
        size++;
        return true;
    }

    public Customer search(String phone) {
        for (Node node = buckets[hash(phone)]; node != null; node = node.next) {
            if (node.customer.getPhone().equals(phone)) {
                return node.customer;
            }
        }
        return null;
    }

    public boolean delete(String phone) {
        int index = hash(phone);
        Node previous = null;
        for (Node node = buckets[index]; node != null; node = node.next) {
            if (node.customer.getPhone().equals(phone)) {
                if (previous == null) {
                    buckets[index] = node.next;
                } else {
                    previous.next = node.next;
                }
                size--;
                return true;
            }
            previous = node;
        }
        return false;
    }

    public DoublyLinkedList<Customer> display() {
        DoublyLinkedList<Customer> list = new DoublyLinkedList<>();
        for (Node bucket : buckets) {
            for (Node node = bucket; node != null; node = node.next) {
                list.addLast(node.customer);
            }
        }
        return list;
    }

    public Node getBucket(int index) {
        return buckets[index];
    }

    public int size() {
        return size;
    }
}
