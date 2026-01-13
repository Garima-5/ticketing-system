# 🎟️ Ticketing System – Backend

A backend ticketing system built using **Spring Boot**, **PostgreSQL**, and **Docker**.  
It supports event creation, ticket booking, cancellation, and handles concurrent booking requests safely.

---

## 🛠 Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA (Hibernate)
- PostgreSQL
- Docker & Docker Compose

---

## 🚀 How to Run (Zero Setup)

### Prerequisites
- Docker
- Docker Compose (v2)

### Start the application
```bash
  docker compose up
```

This will:
- Start PostgreSQL in a container
- Start the Spring Boot application
- Automatically create database tables

Application URL:
```
http://localhost:8080
```

No local database or additional setup is required.

---

## 📦 API Endpoints

### Create Event
```http
POST /api/events
```

Request:
```json
{
  "name": "Concert",
  "totalTickets": 100
}
```

---

### Get All Events
```http
GET /api/events
```

---

### Get Event By ID
```http
GET /api/events/{eventId}
```

---

### Update Event
```http
PUT /api/events/{eventId}
```

Request:
```json
{
  "name": "Updated Concert",
  "totalTickets": 120
}
```

---

### Delete Event

Request:
```http
DELETE /api/events/{eventId}
```

---

### Book Ticket
```http
POST /api/bookings
```

Request:
```json
{
  "userId": 1,
  "eventId": 1,
  "tickets": 1
}
```

Response:
```json
{
  "success": true,
  "message": "Booking created successfully",
  "data": {
    "bookingId": 1,
    "userId": 1,
    "eventId": 1,
    "ticketsBooked": 1
  }
}
```

---

### Get All Bookings
```http
GET /api/bookings
```

---

### Get Booking By ID
```http
GET /api/bookings/{bookingId}
```

---

### Cancel Booking
```http
DELETE /api/bookings/{bookingId}
```

---

## 📌 Business Rules

- Events are initialized with a fixed number of tickets.
- Tickets are deducted on booking and restored on cancellation.
- A user can book tickets incrementally for the same event.
- A configurable maximum number of tickets per user per event is enforced.
- A single booking record exists per user per event.
- Overbooking is strictly prevented.

---

## ⚙️ Configuration

Maximum tickets per user per event:
```properties
booking.max-tickets-per-user=2
```

Can be overridden using environment variables in Docker.

---

## 🔐 Concurrency Handling

To prevent race conditions:
- Events are fetched using **pessimistic locking** (`SELECT FOR UPDATE`)
- Ticket checks and updates happen inside a single transaction
- Concurrent booking requests never oversell tickets

---

## 🗄 Database Behavior

```properties
spring.jpa.hibernate.ddl-auto=create
```

- Tables are created on startup
- Database starts fresh on every run

---

## ❗ Error Handling

All errors return a consistent response:
```json
{
  "success": false,
  "message": "Error message",
  "data": null
}
```

---

## ✅ Summary

- One-command startup
- No local setup needed
- Race-condition safe booking
- Clean REST APIs
- Production-style transaction handling

---

## 📎 Notes

This project demonstrates:
- Backend system design
- Transaction management
- Concurrency control
- Clean architecture using Spring Boot
