package hotel.ds;

import hotel.model.WaitingRequest;

public class Queue {

    private static class Node {
        WaitingRequest data;
        Node next;
    }

    private Node front;
    private Node rear;
    private int size;

    public void enqueue(WaitingRequest data) {
        Node node = new Node();
        node.data = data;
        if (isEmpty()) {
            front = node;
        } else {
            rear.next = node;
        }
        rear = node;
        size++;
    }

    public WaitingRequest dequeue() {
        if (isEmpty()) {
            return null;
        }
        WaitingRequest data = front.data;
        front = front.next;
        size--;
        return data;
    }

    public WaitingRequest peek() {
        return isEmpty() ? null : front.data;
    }

    public DoublyLinkedList<WaitingRequest> display() {
        DoublyLinkedList<WaitingRequest> list = new DoublyLinkedList<>();
        for (Node node = front; node != null; node = node.next) {
            list.addLast(node.data);
        }
        return list;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }
}
