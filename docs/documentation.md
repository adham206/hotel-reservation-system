# Documentation

## 1. About the application

The application helps a hotel receptionist manage rooms, customers, reservations and a waiting list. It is written in Java with a Swing interface. The five data structures are written from scratch in the package hotel.ds.

![The dashboard: today's numbers, the room map and the last operations](images/dashboard.png)

*The dashboard: today's numbers, the room map and the last operations*

## 2. How to run it

1.  Open NetBeans, choose File, then Open Project, and select the project folder.

2.  Press F6. The main class is hotel.Main.

3.  To run the test cases, open HotelTests.java and press Shift+F6.

The project needs JDK 8 or newer and no external libraries. The first run starts with sample records.

## 3. What the user can do

| **Screen**      | **Functions**                                                                                                        |
|-----------------|----------------------------------------------------------------------------------------------------------------------|
| Dashboard       | See the free and occupied rooms. Click a free room to book it, or an occupied room to see its reservation.           |
| Rooms           | Add, edit, delete, display and search by number or type.                                                             |
| Customers       | Add, edit, delete, display and search by phone or name.                                                              |
| Reservations    | Book, edit, check out with a bill, delete and search. First, Previous, Next and Last move between the records.       |
| Waiting list    | Display the line, serve the next guest, or remove a guest. A guest joins from the booking form when no room is free. |
| Data structures | See the five structures as they are in memory, with a step by step animation of the search and the traversals.       |
| Undo button     | Reverse the last operation. It works from every screen.                                                              |

## 4. How each data structure is used

### 4.1 Binary Search Tree: rooms

The key is the room number. A smaller number goes to the left and a bigger number goes to the right. To find a room we compare and go down one side only, so we skip the other side.

- **Insertion:** go left or right until an empty place is found.

- **Searching:** in the picture, room 203 is found after 5 comparisons instead of checking 13 rooms one by one.

- **Deletion:** three cases. No children: remove the node. One child: the child takes its place. Two children: the smallest room on the right side takes its place.

- **Traversal:** in-order shows the rooms sorted, so we use it in the Rooms screen and the room map. Pre-order is used for saving, because reading the rooms in this order builds the same tree again. Post-order is shown in the Data structures screen.

![Searching for room 203: gold nodes were visited, the green node is the result](images/bst-search.gif)

*Searching for room 203: gold nodes were visited, the green node is the result*

### 4.2 Hash Table: customers

The key is the phone number. The hash function reads the characters one by one, sum = (sum \* 31 + character) % 11, and gives a bucket from 0 to 10. We go directly to this bucket.

- **Collision handling:** two phones can get the same bucket. We use chaining: customers of the same bucket are linked together.

- **Insertion:** the new customer becomes the first node in the chain. A repeated phone number is refused.

- **Searching:** go to the bucket, then compare the phones in its chain.

- **Deletion:** connect the previous node to the next one.

![Two customers in bucket 7: a collision solved by chaining](images/hash-table.png)

*Two customers in bucket 7: a collision solved by chaining*

### 4.3 Doubly Linked List: reservations

Every node has the reservation, a next reference and a prev reference. The Next and Previous buttons in the Reservations screen follow these references directly.

- **Insertion:** a new booking is added at the end, using the tail. insertAt returns a deleted booking to its old position when the user presses Undo.

- **Deletion:** connect the two neighbours together.

- **Searching:** walk from the head until the record is found.

- **Traversal:** forward from head to tail with next, and backward from tail to head with prev.

![The reservations screen with the navigation buttons](images/reservations.png)

*The reservations screen with the navigation buttons*

### 4.4 Queue: waiting list

When no room of the wanted type is free, the guest joins the waiting list. The first guest who joined is the first one served (FIFO).

- **Enqueue:** add the guest at the rear.

- **Dequeue:** remove the guest from the front after a room becomes free.

- **Display:** show the guests from front to rear, with a mark when a room is ready.

### 4.5 Stack: history and Undo

After every change we push an Action on the stack. It has a description and the code that reverses the change. The last operation is on top (LIFO).

- **Push:** after every successful operation.

- **Pop:** the Undo button removes the top action and runs its reverse code.

- **Peek:** shows the user which operation will be undone, without removing it.

![The history stack after three operations](images/stack.png)

*The history stack after three operations*

## 5. Speed of the operations

| **Data structure** | **Insert**       | **Search**       | **Delete**                    |
|--------------------|------------------|------------------|-------------------------------|
| Binary Search Tree | O(log n) average | O(log n) average | O(log n) average              |
| Hash Table         | O(1) average     | O(1) average     | O(1) average                  |
| Doubly Linked List | O(1) at the ends | O(n)             | O(n), because we search first |
| Queue              | O(1) enqueue     |                  | O(1) dequeue                  |
| Stack              | O(1) push        | O(1) peek        | O(1) pop                      |

In the worst case the tree becomes one long line, or all the customers fall in one bucket. Then the search is O(n).

## 6. Design of the project

| **Package**   | **Content**                                                                                   |
|---------------|-----------------------------------------------------------------------------------------------|
| hotel.ds      | The five data structures, one class for each                                                  |
| hotel.model   | Room, RoomType, Customer, Reservation, WaitingRequest, Action                                 |
| hotel.service | HotelSystem (all the operations), FileStorage (saving and loading), DemoData (sample records) |
| hotel.ui      | The Swing screens                                                                             |
| hotel.tests   | The test cases                                                                                |

**Object-oriented programming in the project:**

- **Encapsulation:** the fields are private and are used through methods.

- **Inheritance:** the Rooms, Customers, Reservations and Waiting list screens extend one abstract class, RecordPanel, which has the table and the search box.

- **Polymorphism:** each screen writes its own version of find, row and edit.

- **Abstraction:** the screens call HotelSystem and do not need to know how the data is stored.

## 7. Saving the data

The records are saved in four text files in the data folder after every change, and loaded when the program starts. One line is one record. For example, 101\|SINGLE\|900 is room 101, a single room for 900 EGP a night. The undo history is not saved, so it starts empty each time.

## 8. Rules the program checks

- A room cannot have two bookings on the same dates. A new guest can arrive on the day the old guest leaves.

- A room or a customer with reservations cannot be deleted.

- Changing the price of a room does not change the old bookings.

- Wrong input, such as letters in the price or a date in the past, shows a clear message and the form stays open.

![The booking form](images/booking-form.png)

*The booking form*
