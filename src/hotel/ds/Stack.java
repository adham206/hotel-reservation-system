package hotel.ds;

import hotel.model.Action;

public class Stack {

    private static class Node {
        Action data;
        Node next;
    }

    private Node top;
    private int size;

    public void push(Action data) {
        Node node = new Node();
        node.data = data;
        node.next = top;
        top = node;
        size++;
    }

    /** Remove the top item and return it - O(1). */
    public Action pop() {
        if (isEmpty()) {
            return null;
        }
        Action data = top.data;
        top = top.next;
        size--;
        return data;
    }

    public Action peek() {
        return isEmpty() ? null : top.data;
    }

    public DoublyLinkedList<Action> display() {
        DoublyLinkedList<Action> list = new DoublyLinkedList<>();
        for (Node node = top; node != null; node = node.next) {
            list.addLast(node.data);
        }
        return list;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }
}
