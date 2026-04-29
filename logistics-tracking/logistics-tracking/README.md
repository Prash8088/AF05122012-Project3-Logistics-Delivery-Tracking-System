# Logistics & Delivery Tracking System

A Java + JDBC + MySQL console application that lets users create shipments, track them with a unique tracking ID, and gives admins / delivery agents a way to update status as the parcel moves through the network.

Status flow:

```
DISPATCHED → IN_TRANSIT → OUT_FOR_DELIVERY → DELIVERED
```

Every status change is appended to a `tracking_history` table with a timestamp and location, so customers always see the full journey of their parcel.

---

## Project Structure

```
logistics-tracking/
├── README.md
├── pom.xml
├── sql/
│   └── schema.sql                         # Tables + sample data
└── src/main/
    ├── java/com/logistics/
    │   ├── App.java                       # Main entry / role chooser
    │   ├── db/DBConnection.java
    │   ├── util/PasswordUtil.java         # SHA-256 hashing
    │   ├── model/
    │   │   ├── User.java
    │   │   ├── Agent.java
    │   │   ├── Shipment.java
    │   │   └── TrackingEvent.java
    │   ├── dao/
    │   │   ├── UserDAO.java
    │   │   ├── AgentDAO.java
    │   │   ├── ShipmentDAO.java
    │   │   └── TrackingDAO.java
    │   ├── service/
    │   │   ├── AuthService.java
    │   │   └── ShipmentService.java       # Transactions live here
    │   └── ui/
    │       ├── UserMenu.java
    │       ├── AdminMenu.java
    │       └── AgentMenu.java
    └── resources/
        └── db.properties
```

---

## Setup

### 1. Database

```bash
mysql -u root -p < sql/schema.sql
```

Creates the `logistics_db` schema with `users`, `agents`, `shipments`, and `tracking_history` plus a few sample rows (one admin, one agent, one demo shipment).

### 2. Configure credentials

Edit `src/main/resources/db.properties`:

```
db.url=jdbc:mysql://localhost:3306/logistics_db?useSSL=false&serverTimezone=UTC
db.user=root
db.password=YOUR_PASSWORD
```

### 3. Build & run

```bash
mvn clean package
java -jar target/logistics-tracking-1.0.jar
```

Or run `com.logistics.App` directly from your IDE with `mysql-connector-j` on the classpath.

---

## Default credentials

| Role  | Email                | Password   |
|-------|----------------------|------------|
| Admin | `admin@logistics.io` | `admin123` |
| User  | `john@example.com`   | `user123`  |
| Agent | `agent1@logistics.io`| `agent123` |

---

## Highlights

- **Unique tracking IDs** generated as `TRK-XXXXXXXX` (8-char base36, collision-checked).
- **Transactions** wrap shipment creation + the initial `DISPATCHED` event so the two writes are atomic.
- **PreparedStatement everywhere** — no string-concatenated SQL.
- **Hashed passwords** (SHA-256) — never stored in plain text.
- **JOIN queries** in the admin "all shipments" view to enrich rows with the agent name.
- **Status validation** prevents going backwards (e.g. you can't move a `DELIVERED` parcel back to `IN_TRANSIT`).
