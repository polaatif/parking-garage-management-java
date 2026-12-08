# Parking Garage Management System (Java)

A console application that runs a parking garage: ticket issuing at entry, free-spot lookup, spot assignment, and checkout with time-based billing. Tickets and parking history are saved to text files, so the data is still there after a restart.

## Object-oriented design

| Class | Responsibility |
|---|---|
| `Main` | Menu loop and system initialization (number of spots, operator) |
| `Ticket` | Ticket ID, plate number, entry time |
| `ParkingLot` / `ParkingSpot` | Spot inventory, availability, assignment and release |
| `EntryStationOperator` | Prints tickets, advises the customer on free spots, assigns spots |
| `TicketDatabase`, `ParkingHistoryDatabase` | File-based persistence (`tickets.txt`, `parking_history.txt`) |
| `TicketPrinter` | Formats the ticket output |

Billing: fee = parking duration in minutes × 0.10.

## Run

```bash
javac -d out src/Main.java
java -cp out Main
```

## Tech stack

Java · OOP (encapsulation, composition) · File I/O

---
Programming 2 (Java) course project, Helwan National University. Author: **Pola Atif**.
