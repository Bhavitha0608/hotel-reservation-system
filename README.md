# Hotel Reservation System (Java)

A full-featured, object-oriented Java application for hotel room booking and reservation management.

## Features
- **Modern Graphical User Interface (Swing GUI)**: Tabbed navigation, KPIs dashboard, styled tables, interactive filter bar, dynamic pricing calculation, and status badges.
- **Interactive Command-Line Interface (CLI)**: Alternative CLI runner accessible via `--cli` argument.
- **Java Collections Framework**: Efficient in-memory storage using `List`, `Map`, and `Set` collections.
- **Robust Exception Handling**: Custom checked exceptions (`RoomNotAvailableException`, `ReservationNotFoundException`, `InvalidBookingDetailsException`, `HotelSystemException`).
- **Disk Storage & File Persistence**: Automatic reading and saving of rooms, customer records, and reservation details to text data files (`data/`).
- **Complete Booking Operations**: Add, update dates, cancel, and view reservations.

## Project Structure
```
hotel-reservation-system/
├── data/                      # Text files for persistent storage
├── src/
│   └── com/hotel/
│       ├── app/Main.java      # Application Launcher
│       ├── exception/         # Custom Exceptions
│       ├── model/             # Data Models (Room, Customer, Reservation, Enums)
│       ├── service/           # Service & Persistence Logic (Collections & File I/O)
│       └── ui/                # Graphical (Swing) and Console UI
├── build_and_run.bat          # Windows batch script
└── README.md
```

## How to Compile & Run

### 1. Launch Swing GUI (Default)
```cmd
javac -d bin -sourcepath src src/com/hotel/app/Main.java
java -cp bin com.hotel.app.Main
```
Or double-click `build_and_run.bat`.

### 2. Launch Console CLI Mode
```cmd
java -cp bin com.hotel.app.Main --cli
```
