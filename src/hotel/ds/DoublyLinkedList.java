package hotel.ds;

import java.util.Iterator;

public class DoublyLinkedList<T> implements Iterable<T> {

    public static class Node<T> {
        public final T data;
        public Node<T> next;
        public Node<T> prev;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addFirst(T data) {
        Node<T> node = new Node<>(data);
        if (head == null) {
            head = tail = node;
        } else {
            node.next = head;
            head.prev = node;
            head = node;
        }
        size++;
    }

    public void addLast(T data) {
        Node<T> node = new Node<>(data);
        if (tail == null) {
            head = tail = node;
        } else {
            node.prev = tail;
            tail.next = node;
            tail = node;
        }
        size++;
    }

    public void insertAt(int index, T data) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index " + index + ", size " + size);
        }
        if (index == 0) {
            addFirst(data);
        } else if (index == size) {
            addLast(data);
        } else {
            Node<T> after = head;
            for (int i = 0; i < index; i++) {
                after = after.next;
            }
            Node<T> node = new Node<>(data);
            node.prev = after.prev;
            node.next = after;
            after.prev.next = node;
            after.prev = node;
            size++;
        }
    }

    public Node<T> find(T data) {
        for (Node<T> node = head; node != null; node = node.next) {
            if (node.data.equals(data)) {
                return node;
            }
        }
        return null;
    }

    public int indexOf(T data) {
        int index = 0;
        for (T item : this) {
            if (item.equals(data)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    public boolean remove(T data) {
        Node<T> node = find(data);
        if (node == null) {
            return false;
        }
        if (node.prev == null) {
            head = node.next;
        } else {
            node.prev.next = node.next;
        }
        if (node.next == null) {
            tail = node.prev;
        } else {
            node.next.prev = node.prev;
        }
        size--;
        return true;
    }

    public DoublyLinkedList<T> backward() {
        DoublyLinkedList<T> result = new DoublyLinkedList<>();
        for (Node<T> node = tail; node != null; node = node.prev) {
            result.addLast(node.data);
        }
        return result;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                T data = current.data;
                current = current.next;
                return data;
            }
        };
    }

    public Node<T> getHead() {
        return head;
    }

    public Node<T> getTail() {
        return tail;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("[");
        for (T item : this) {
            text.append(text.length() > 1 ? ", " : "").append(item);
        }
        return text.append("]").toString();
    }
}
