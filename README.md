# Flight Reservation System

**ENSF 614: Advanced System Analysis and Software Design**  
*Term Project: Flight Reservation System*

---

## Run the system

Double-click the .jar file if .jar is associated with javaw.exe, or:

```powershell
java -jar flight-reservation-system-1.0.0.jar
```

---

## 1. Project Overview

The **Flight Reservation System** is a standalone, role-based desktop application developed using object-oriented principles, domain-driven design, and a clean **three-layer architecture**.

The application uses an embedded **SQLite** backend with pre-configured schemas and seed data to support all required user roles:
- **Customer**: Search flights, select seats, book flights with simulated card payments, receive monthly promotional news, view booking confirmations, modify seats (within the same seat class), cancel reservations, and edit profile details.
- **Flight Agent**: Manage bookings across customers, modify customer seats (any available class), cancel reservations, view and edit customer profiles, and inspect flight schedules.
- **System Administrator**: Search/filter flights and manage flight schedules, routes, aircraft, and pricing (add, edit, remove flights).

---

## 2. Database Schema (SQLite)

The SQLite database (`flight_reservation.db`) is automatically created and populated upon application launch using `schema.sql` and `seed-data.sql`:

1. **`users`**: User ID, username, password, role (`CUSTOMER`, `FLIGHT_AGENT`, `ADMIN`).
2. **`customers`**: Customer ID, user ID (foreign key), first name, last name, email (unique), phone (optional).
3. **`flights`**: Flight ID, flight number, airline, origin, destination, departure/arrival times, base price, aircraft.
4. **`seats`**: Seat ID, flight ID, seat number (e.g. *1A*, *10B*), class (`BUSINESS`, `ECONOMY`), price, availability (`0` or `1`).
5. **`reservations`**: Reservation ID, booking code (e.g. `BK-A1B2C3`), customer ID, flight ID, seat ID, booking date, status (`CONFIRMED`, `CANCELLED`, `MODIFIED`).
6. **`payments`**: Payment ID, reservation ID, amount, masked card number, payment date, status.
7. **`promotions`**: Promotion ID, title, description, valid month (`YYYY-MM`), active flag.
8. **`promo_views`**: User ID, month-year, viewed timestamp (ensures promotions appear only once per month).

---

## 3. Default Seed Accounts

The system includes pre-configured accounts for testing each role:

| Role | Username | Password | Notes |
|---|---|---|---|
| **Customer** | `customer` | `customer123` | Pre-linked to customer profile (John Doe) |
| **Customer** | `alice` | `alice123` | Second customer profile (Alice Smith) |
| **Flight Agent** | `agent` | `agent123` | Airline employee account |
| **System Admin** | `admin` | `admin123` | System administrator account |

> **Tip**: The login screen features **Quick Demo Login** buttons for instant testing of all three roles.