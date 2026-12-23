# Test cases

We tested the project in two ways. The class HotelTests checks the data structures and the hotel rules automatically: **46 of 46 checks passed**. We also tried the main operations from the screens. To repeat the automatic tests, open HotelTests.java in NetBeans and press Shift+F6.

## 1. Data structures

### Doubly Linked List

| **\#** | **Test**           | **Steps or input**                             | **Expected result**             | **Result** |
|--------|--------------------|------------------------------------------------|---------------------------------|------------|
| 1      | Insertion          | Add 20 and 40 last, 10 first, 30 at position 2 | 10, 20, 30, 40                  | Pass       |
| 2      | Backward traversal | Walk from the tail                             | 40, 30, 20, 10                  | Pass       |
| 3      | Searching          | Look for 30, then for 99                       | 30 is found, 99 is not found    | Pass       |
| 4      | Deletion           | Delete the middle, the head and the tail       | The other values stay connected | Pass       |

### Stack

| **\#** | **Test**    | **Steps or input**      | **Expected result**           | **Result** |
|--------|-------------|-------------------------|-------------------------------|------------|
| 5      | Peek        | Push A, B, C, then peek | C, and the size stays 3       | Pass       |
| 6      | Pop         | Pop three times         | C, B, A                       | Pass       |
| 7      | Empty stack | Pop again               | Nothing is returned, no crash | Pass       |

### Queue

| **\#** | **Test**            | **Steps or input**              | **Expected result**                 | **Result** |
|--------|---------------------|---------------------------------|-------------------------------------|------------|
| 8      | Enqueue and display | Add two guests                  | Shown in the order of arrival       | Pass       |
| 9      | Dequeue             | Dequeue twice                   | The first guest leaves first        | Pass       |
| 10     | Empty queue         | Dequeue again, then add a guest | No crash, and the queue works again | Pass       |

### Binary Search Tree

| **\#** | **Test**      | **Steps or input**                                         | **Expected result**                 | **Result** |
|--------|---------------|------------------------------------------------------------|-------------------------------------|------------|
| 11     | In-order      | Insert 50, 30, 70, 20, 40, 60, 80                          | 20, 30, 40, 50, 60, 70, 80          | Pass       |
| 12     | Pre-order     | The same tree                                              | 50, 30, 20, 40, 70, 60, 80          | Pass       |
| 13     | Post-order    | The same tree                                              | 20, 40, 30, 60, 80, 70, 50          | Pass       |
| 14     | Searching     | Look for 60, then for 99                                   | 60 is found, 99 is not found        | Pass       |
| 15     | Duplicate key | Insert 50 again                                            | Refused                             | Pass       |
| 16     | Deletion      | Delete 20 (no children), 30 (one child), 50 (two children) | The tree stays in the correct order | Pass       |

### Hash Table

| **\#** | **Test**              | **Steps or input** | **Expected result**                           | **Result** |
|--------|-----------------------|--------------------|-----------------------------------------------|------------|
| 17     | Collision             | Insert A, L and W  | All three are in bucket 10, and all are found | Pass       |
| 18     | Deletion from a chain | Delete L           | A and W are still found                       | Pass       |
| 19     | Duplicate key         | Insert A again     | Refused                                       | Pass       |

## 2. Hotel operations

| **\#** | **Test**                | **Steps or input**                      | **Expected result**               | **Result** |
|--------|-------------------------|-----------------------------------------|-----------------------------------|------------|
| 20     | Repeated room           | Add room 101 twice                      | Room 101 already exists           | Pass       |
| 21     | Wrong phone             | Phone: abc                              | Phone must be 7 to 15 digits      | Pass       |
| 22     | Old date                | Check-in: yesterday                     | Check-in date is in the past      | Pass       |
| 23     | Bill                    | 3 nights in a room for 3,000            | 9,000 EGP                         | Pass       |
| 24     | Overlapping dates       | Book room 201 when it is already booked | Room 201 is booked in these dates | Pass       |
| 25     | Same-day change         | Book from the day the old guest leaves  | Accepted                          | Pass       |
| 26     | Delete a booked room    | Delete room 201                         | Refused with a message            | Pass       |
| 27     | Undo an update          | Change the price, then undo             | The old price returns             | Pass       |
| 28     | Undo a deletion         | Delete the first booking, then undo     | It returns to its old position    | Pass       |
| 29     | Waiting list, no room   | Serve while the hotel is full           | No room is ready yet              | Pass       |
| 30     | Waiting list, room free | Check a guest out, then serve           | The first guest gets the room     | Pass       |
| 31     | Undo everything         | Press Undo until the history is empty   | The data returns to the start     | Pass       |

## 3. Screens and files

| **\#** | **Test**             | **Steps or input**                                  | **Expected result**                 | **Result** |
|--------|----------------------|-----------------------------------------------------|-------------------------------------|------------|
| 32     | Search in a table    | Type "suite" in Rooms                               | Only the 3 suites are shown         | Pass       |
| 33     | Edit from the screen | Change the price of room 101 to 950                 | The new price is shown              | Pass       |
| 34     | Hotel is full        | Book a suite when all of them are full              | The program offers the waiting list | Pass       |
| 35     | Arabic text          | Add a customer with an Arabic name                  | Shown and saved correctly           | Pass       |
| 36     | Saving               | Add a customer, close the program and open it again | The customer is still there         | Pass       |
