# CineReserve — Movie Reservation System

A full-stack movie reservation system built with Spring Boot 3.2, MySQL 8, and vanilla HTML/CSS/JS frontend, fully containerized with Docker Compose.

---

## Table of Contents

- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Default Credentials](#default-credentials)
- [Project Structure](#project-structure)
- [API Reference](#api-reference)
- [Architecture & Design Decisions](#architecture--design-decisions)
- [Local Development (without Docker)](#local-development-without-docker)

---

## Prerequisites

- Docker Desktop (or Docker + Docker Compose)

---

## Quick Start

```bash
# Clone or unzip the project
cd movie-reservation

# Start all services (MySQL + Backend + Frontend)
docker-compose up --build
```

Once all services are running:

| Service      | URL                          |
|--------------|------------------------------|
| Frontend     | http://localhost             |
| Backend API  | http://localhost:8080/api    |
| MySQL        | localhost:3306               |

---

## Default Credentials

These accounts are auto-created on first run via the data seeder.

| Role  | Username | Password   |
|-------|----------|------------|
| Admin | admin    | admin123   |
| User  | john     | john123    |

---

## Project Structure

```
movie-reservation/
├── docker-compose.yml
├── backend/                          # Spring Boot 3.2 application
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/moviereservation/
│       ├── config/                   # SecurityConfig (JWT, CORS)
│       ├── controller/               # REST endpoints
│       ├── dto/                      # Request / Response DTOs
│       ├── exception/                # Global error handling
│       ├── model/                    # JPA entities
│       ├── repository/               # Spring Data JPA repositories
│       ├── security/                 # JWT filter & provider
│       ├── seed/                     # DataSeeder (CommandLineRunner)
│       └── service/                  # Business logic
└── frontend/                         # Nginx + static HTML/CSS/JS
    ├── Dockerfile
    ├── nginx.conf                    # Proxies /api to backend:8080
    ├── css/style.css
    ├── js/
    │   ├── api.js                    # All API calls + auth utilities
    │   └── auth.js                   # Navbar, guards, formatters
    ├── index.html
    ├── login.html
    ├── register.html
    ├── movies.html
    ├── movie-detail.html
    ├── seat-selection.html
    ├── my-reservations.html
    └── admin/
        ├── index.html                # Dashboard + stats
        ├── movies.html               # Add / edit / delete movies
        ├── theaters.html             # Create theaters (auto-seat generation)
        ├── showtimes.html            # Schedule showtimes
        ├── reservations.html         # View all bookings + CSV export
        └── users.html                # View users, promote to admin
```

---

## API Reference

### Authentication

| Method | Endpoint             | Access |
|--------|----------------------|--------|
| POST   | /api/auth/register   | Public |
| POST   | /api/auth/login      | Public |

### Movies

| Method | Endpoint          | Access |
|--------|-------------------|--------|
| GET    | /api/movies       | Public |
| GET    | /api/movies/{id}  | Public |
| POST   | /api/movies       | Admin  |
| PUT    | /api/movies/{id}  | Admin  |
| DELETE | /api/movies/{id}  | Admin  |

### Theaters

| Method | Endpoint             | Access |
|--------|----------------------|--------|
| GET    | /api/theaters        | Public |
| POST   | /api/theaters        | Admin  |
| DELETE | /api/theaters/{id}   | Admin  |

### Showtimes

| Method | Endpoint                          | Access |
|--------|-----------------------------------|--------|
| GET    | /api/showtimes?date=YYYY-MM-DD    | Public |
| GET    | /api/showtimes/{id}               | Public |
| GET    | /api/showtimes/{id}/seats         | Public |
| GET    | /api/showtimes/movie/{movieId}    | Public |
| POST   | /api/showtimes                    | Admin  |
| PUT    | /api/showtimes/{id}               | Admin  |
| DELETE | /api/showtimes/{id}               | Admin  |

### Reservations

| Method | Endpoint                  | Access          |
|--------|---------------------------|-----------------|
| POST   | /api/reservations         | Authenticated   |
| GET    | /api/reservations/my      | Authenticated   |
| DELETE | /api/reservations/{id}    | Authenticated   |

### Admin

| Method | Endpoint                        | Access |
|--------|---------------------------------|--------|
| GET    | /api/admin/reservations         | Admin  |
| GET    | /api/admin/reports              | Admin  |
| GET    | /api/admin/users                | Admin  |
| PUT    | /api/admin/users/{id}/promote   | Admin  |

---

## Architecture & Design Decisions

### Overbooking Prevention

Pessimistic write locking (`SELECT FOR UPDATE`) is applied on the Showtime row when creating a reservation. This prevents two concurrent requests from double-booking the same seat.

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Showtime> findByIdWithLock(Long id);
```

### Authentication

Stateless JWT authentication is implemented with Spring Security 6. Tokens are stored in `localStorage` on the frontend.

### Seat Generation

When a theater is created with `totalRows` and `seatsPerRow`, all seat records are auto-generated at that time (e.g., A1–A10, B1–B10, and so on).

### Seat Availability

Availability is computed at query time by checking `reservation_seats` for `CONFIRMED` reservations. Cancelled reservations automatically free their seats.

---

## Local Development (without Docker)

### Backend

Requires Java 17 or later and a running MySQL instance.

```bash
cd backend

export DB_URL=jdbc:mysql://localhost:3306/moviereservation
export DB_USERNAME=root
export DB_PASSWORD=yourpassword
export JWT_SECRET=your-secret-key

mvn spring-boot:run
```

### Frontend

Serve the `frontend/` directory with any static file server, then update `API_BASE` in `js/api.js` to point to the local backend.

```bash
cd frontend
npx serve .
# Update js/api.js: API_BASE = 'http://localhost:8080/api'
```