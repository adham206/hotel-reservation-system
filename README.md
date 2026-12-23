<div align="center">

# 🏨 Hotel Reservation System

**A desktop hotel manager in Java Swing, running on five data structures written from scratch.**

![Java](https://img.shields.io/badge/Java-8%2B-E0A83A?style=flat-square)
![Swing](https://img.shields.io/badge/GUI-Swing-14213D?style=flat-square)
![NetBeans](https://img.shields.io/badge/IDE-NetBeans-2F6FDE?style=flat-square)
![Dependencies](https://img.shields.io/badge/dependencies-none-1E8E5A?style=flat-square)

<img src="docs/images/dashboard.png" alt="Dashboard with the room map and the recent operations" width="850">

</div>

## About

The receptionist can manage rooms, guests, bookings and a waiting list from one window. The project does not use `ArrayList`, `HashMap` or any other ready-made Java collection. Every record lives in a structure from the [`hotel.ds`](src/hotel/ds) package.

## See the structures work

The **Data structures** screen draws the real structures in memory and animates each step. Here the tree finds room 203 after 5 comparisons:

<div align="center">
<img src="docs/images/bst-search.gif" alt="Animated search for room 203 in the binary search tree" width="800">
</div>

| Structure | Used for | Why it fits |
|---|---|---|
| [Binary Search Tree](src/hotel/ds/BinarySearchTree.java) | Rooms, by number | Fast search, and in-order traversal gives sorted rooms |
| [Hash Table](src/hotel/ds/HashTable.java) | Customers, by phone | The phone number leads directly to the guest |
| [Doubly Linked List](src/hotel/ds/DoublyLinkedList.java) | Reservations | Move to the next or the previous booking |
| [Queue](src/hotel/ds/Queue.java) | Waiting list | First come, first served |
| [Stack](src/hotel/ds/Stack.java) | History of operations | Undo reverses the last operation first |

## Features

- **Room map:** see free and occupied rooms, and click a free room to book it.
- **Rooms, customers and reservations:** add, edit, delete and search.
- **Safe booking:** the same room can never be booked twice on the same dates.
- **Check-out** with a bill.
- **Waiting list** when no room of the wanted type is free.
- **Undo** from every screen.
- **Automatic saving** to simple text files.

## Screenshots

| Rooms | Reservations |
|---|---|
| ![Rooms](docs/images/rooms.png) | ![Reservations](docs/images/reservations.png) |
| **Customers** | **Waiting list** |
| ![Customers](docs/images/customers.png) | ![Waiting list](docs/images/waiting-list.png) |
| **Hash table with chaining** | **Undo history as a stack** |
| ![Hash table](docs/images/hash-table.png) | ![Stack](docs/images/stack.png) |

## Run it

You need JDK 8 or newer. There is nothing else to install.

**NetBeans**

1. Clone the repository, or download it as a ZIP and extract it.
2. Choose **File > Open Project** and select the folder.
3. Press **F6**.

**Command line** (from the project folder)

```bash
javac -encoding UTF-8 -d build/classes -sourcepath src src/hotel/Main.java src/hotel/tests/HotelTests.java
java -cp build/classes hotel.Main
```

The first run starts with sample records (invented guests). To return to them later, close the program and delete the `data` folder.

## Tests

[`HotelTests`](src/hotel/tests/HotelTests.java) runs 46 checks on the data structures and the hotel rules, without any library. In NetBeans, open the file and press **Shift+F6**, or run:

```bash
java -cp build/classes hotel.tests.HotelTests
```

## Project structure

```
src/hotel
├── ds         The five data structures
├── model      Room, Customer, Reservation, WaitingRequest, Action
├── service    Hotel operations, text files and sample records
├── ui         The Swing screens
├── tests      The test cases
└── Main.java  Start point
```

More details are in the [documentation](docs/documentation.md) and the [test cases](docs/test-cases.md).
