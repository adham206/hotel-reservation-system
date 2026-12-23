package hotel.ds;

import hotel.model.Room;

public class BinarySearchTree {

    public static class Node {
        public Room room;
        public Node left;
        public Node right;

        Node(Room room) {
            this.room = room;
        }
    }

    private Node root;
    private int size;

    public boolean insert(Room room) {
        if (search(room.getNumber()) != null) {
            return false;
        }
        root = insert(root, room);
        size++;
        return true;
    }

    private Node insert(Node node, Room room) {
        if (node == null) {
            return new Node(room);
        }
        if (room.getNumber() < node.room.getNumber()) {
            node.left = insert(node.left, room);
        } else {
            node.right = insert(node.right, room);
        }
        return node;
    }

    public Room search(int number) {
        Node node = root;
        while (node != null) {
            if (number == node.room.getNumber()) {
                return node.room;
            }
            node = number < node.room.getNumber() ? node.left : node.right;
        }
        return null;
    }

    public boolean delete(int number) {
        if (search(number) == null) {
            return false;
        }
        root = delete(root, number);
        size--;
        return true;
    }

    private Node delete(Node node, int number) {
        if (number < node.room.getNumber()) {
            node.left = delete(node.left, number);
        } else if (number > node.room.getNumber()) {
            node.right = delete(node.right, number);
        } else if (node.left == null) {
            return node.right;
        } else if (node.right == null) {
            return node.left;
        } else {
            Node smallest = node.right;
            while (smallest.left != null) {
                smallest = smallest.left;
            }
            node.room = smallest.room;
            node.right = delete(node.right, smallest.room.getNumber());
        }
        return node;
    }

    public DoublyLinkedList<Room> inOrder() {
        DoublyLinkedList<Room> list = new DoublyLinkedList<>();
        inOrder(root, list);
        return list;
    }

    private void inOrder(Node node, DoublyLinkedList<Room> list) {
        if (node != null) {
            inOrder(node.left, list);
            list.addLast(node.room);
            inOrder(node.right, list);
        }
    }

    public DoublyLinkedList<Room> preOrder() {
        DoublyLinkedList<Room> list = new DoublyLinkedList<>();
        preOrder(root, list);
        return list;
    }

    private void preOrder(Node node, DoublyLinkedList<Room> list) {
        if (node != null) {
            list.addLast(node.room);
            preOrder(node.left, list);
            preOrder(node.right, list);
        }
    }

    public DoublyLinkedList<Room> postOrder() {
        DoublyLinkedList<Room> list = new DoublyLinkedList<>();
        postOrder(root, list);
        return list;
    }

    private void postOrder(Node node, DoublyLinkedList<Room> list) {
        if (node != null) {
            postOrder(node.left, list);
            postOrder(node.right, list);
            list.addLast(node.room);
        }
    }

    public Node getRoot() {
        return root;
    }

    public int size() {
        return size;
    }
}
