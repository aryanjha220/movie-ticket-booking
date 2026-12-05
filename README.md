# Marquee: Movie Ticket Booking System

A full-stack movie ticket booking app in the style of BookMyShow. Users browse movies by city, pick a showtime, choose seats on a live seat map, hold them for 10 minutes and pay. Admins add movies, theaters, screens and shows.

The main engineering problem it solves: **two people must never be able to book the same seat**, even when they click at the same instant.

**Status:** working end to end on a local machine (payments run in demo mode or Razorpay test mode). Cloud deployment is the next step.

## Features

**For users**
- Sign up and log in (JWT)
- Pick a city, browse movies, choose a date and showtime
- Live seat map with Regular, Premium and Recliner pricing
- Seats are held for 10 minutes with a countdown, then released automatically
- Pay with Razorpay (test mode) and get a ticket pass
- "My bookings" page with the status of every booking

**For admins**
- Add movies, theaters, screens (seats are generated automatically) and shows
- Overlapping shows on the same screen are rejected

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.1, Spring Data JPA (Hibernate), Spring Security |
| Auth | JWT (jjwt), BCrypt, role based access (USER, ADMIN) |
| Database | MySQL |
| Frontend | React (Vite), Tailwind CSS v4, React Router, Axios |
| Payments | Razorpay (test mode), plus a built-in demo mode that needs no keys |
| Email | Resend HTTPS API (optional, booking works without it) |
| Packaging | Docker (multi-stage: builds React, then Spring Boot, then runs) |

## How double booking is prevented

1. **Pessimistic row locks.** Holding seats runs `SELECT ... FOR UPDATE` on the seat rows inside one `@Transactional` method. A competing request waits for the lock, then sees the seat is taken and gets a clean `409 Conflict`.
2. **All or nothing.** A batch of up to 6 seats is validated and locked together. If one seat is gone, none are held.
3. **No deadlocks.** Seat IDs are sorted before locking, so two overlapping requests always lock rows in the same order. Booking rows are always locked before seat rows.
4. **Fail fast.** `innodb_lock_wait_timeout=5` means a stuck request fails after 5 seconds instead of hanging, and the API returns a retryable 409.
5. **Per-show inventory.** Every show has its own `ShowSeat` rows, so the same chair in the 6 PM and 9 PM shows never blocks each other.

### The 10-minute hold

- `ShowSeat` moves `AVAILABLE` -> `HELD` -> `BOOKED`. `Booking` moves `PENDING` -> `CONFIRMED`, `EXPIRED` or `CANCELLED`.
- Expiry is enforced twice. Reads treat an expired hold as free, and a scheduled job (every 30 seconds) releases them in one bulk `UPDATE`. If the job is late or down, correctness is unaffected.
- Confirming a booking re-checks everything under lock and is idempotent, so payment retries are safe.
- Each user can have at most 2 unpaid bookings, which stops seat hoarding.

### Payment flow

1. The server creates a payment order. The amount is always calculated from the database, never trusted from the browser.
2. The browser opens Razorpay Checkout.
3. The server verifies Razorpay's HMAC-SHA256 signature before confirming any seats.
4. If the payment arrives after the hold expired, the booking is not confirmed and the payment is refunded automatically.

With no Razorpay keys set, the server runs in **demo mode**: the Pay button asks to simulate a successful payment, and the rest of the flow is identical.

## Database design

```mermaid
erDiagram
    CITY ||--o{ THEATER : has
    THEATER ||--o{ SCREEN : has
    SCREEN ||--o{ SEAT : contains
    SCREEN ||--o{ SHOW : hosts
    MOVIE ||--o{ SHOW : "screened as"
    SHOW ||--o{ SHOW_SEAT : inventory
    SEAT ||--o{ SHOW_SEAT : "instance per show"
    USERS ||--o{ BOOKING : places
    SHOW ||--o{ BOOKING : for
    BOOKING ||--o{ SHOW_SEAT : reserves
    BOOKING ||--o| PAYMENT : "paid by"
```

- `Seat` is a physical chair in a screen. `ShowSeat` is that chair's state for one show, including its price.
- Prices are a snapshot taken when the show is created (base price x seat type multiplier: Regular 1.0, Premium 1.5, Recliner 2.0), so later changes never alter existing bookings.
- Constraints: unique `(show_id, seat_id)` on `show_seat`, unique `(screen_id, row_label, seat_number)` on `seat`.

## API overview

| Method and path | Access | Purpose |
|---|---|---|
| `POST /api/auth/register`, `/api/auth/login` | Public | Create account, get a JWT |
| `GET /api/cities`, `/api/movies`, `/api/theaters`, `/api/shows` | Public | Browse |
| `GET /api/shows/{id}/seats` | Public | Seat map |
| `POST /api/bookings/hold` | User | Hold seats for 10 minutes |
| `GET /api/bookings/my`, `GET /api/bookings/{ref}` | User | Own bookings only |
| `DELETE /api/bookings/{ref}` | User | Cancel an unpaid booking |
| `POST /api/payments/create-order` | User | Start a payment |
| `POST /api/payments/verify` | User | Verify payment and confirm the booking |
| `POST /api/admin/movies`, `/theaters`, `/screens`, `/shows` | Admin | Manage the catalog |

Errors share one JSON shape handled by a global `@RestControllerAdvice`: `{ timestamp, status, error }`.

## Security

- Stateless JWT authentication with BCrypt password hashing
- Registration always creates a `USER`. The admin account is created from environment variables at startup, never through the API
- Admin routes are restricted to `ROLE_ADMIN` on the server. The React route guard is only for user experience
- Users can only read or cancel their own bookings
- Booking references are random UUIDs, not guessable sequential IDs
- No secrets in the repository: every password and key comes from environment variables

## Run it locally

**Prerequisites:** Java 21, Maven (or the included `mvnw`), MySQL 8, Node.js (LTS)

### 1. Backend

Create an empty database named `ticket_engine` (or let the app create it by adding `createDatabaseIfNotExist=true` to the URL), then set these environment variables:

| Variable | Required | Meaning |
|---|---|---|
| `DB_PASSWORD` | Yes | MySQL password |
| `JWT_SECRET` | Yes | Random text, at least 32 characters |
| `ADMIN_PASSWORD` | Yes | Password for the admin user |
| `ADMIN_EMAIL` | No | Default `admin@bookmyshow.dev` |
| `SEED_DEMO` | No | `true` creates a demo city, theater, screen, movie and 7 days of shows |
| `DB_URL`, `DB_USER` | No | Default to local MySQL and `root` |
| `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET` | No | Razorpay test keys. Leave empty for demo mode |
| `RESEND_API_KEY`, `MAIL_FROM` | No | Enables ticket emails |

Run it:

```bash
./mvnw spring-boot:run
```

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The API URL is set in `frontend/.env` (`VITE_API_URL`, default `http://localhost:8080/api`).

### 3. Try the flow

1. Start the backend with `SEED_DEMO=true` so there is a movie to book.
2. Sign up, open a movie, choose a showtime and seats, then press **Hold seats**.
3. On the checkout page press **Pay**. In demo mode confirm the prompt and your ticket appears.
4. To see the locking in action, open a second browser window as another user and try the same seat. You will get a "no longer available" message.

## Run with Docker

The `Dockerfile` builds the React app, puts it inside the Spring Boot jar, and serves everything from one container on port 8080.

```bash
docker build -t movie-ticket-booking .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://host.docker.internal:3306/ticket_engine?sessionVariables=innodb_lock_wait_timeout=5" \
  -e DB_USER=root -e DB_PASSWORD=yourpassword \
  -e JWT_SECRET=a-long-random-secret-of-at-least-32-characters \
  -e ADMIN_PASSWORD=choose-a-password -e SEED_DEMO=true \
  movie-ticket-booking
```

The container sets the timezone to `Asia/Kolkata` so the 10-minute hold and showtimes match local time.

## Project structure

```
.
├── src/main/java/com/example/demo
│   ├── config/        DataSeeder (admin user, demo data)
│   ├── controller/    Auth, Catalog, Show, Booking, Payment, Admin
│   ├── dto/           Request and response records
│   ├── entity/        JPA entities and enums
│   ├── exception/     Custom exceptions, global handler
│   ├── repository/    Spring Data repositories, including locking queries
│   ├── scheduler/     Hold expiry job
│   ├── security/      JWT service, filter, security config
│   └── service/       Booking, Payment, Show, Catalog, Email, Auth
├── frontend/          React + Vite + Tailwind app
├── Dockerfile
└── pom.xml
```

## Known limitations and next steps

- The seat map refreshes by polling every 5 seconds. WebSockets or Server-Sent Events would make it instant
- Payment confirmation relies on the browser calling the verify endpoint. A Razorpay webhook would make it robust if the user closes the tab
- The JWT is stored in `localStorage`. HttpOnly cookies would remove the XSS risk but need CSRF protection
- `expiresAt` has no timezone, so the countdown assumes the browser and server share a timezone. Sending UTC would remove that assumption
- An automated concurrency test (many threads booking one seat) is planned
- Redis caching for movie and theater listings is planned for read-heavy load
- Cloud deployment is in progress

## Author

Aryan Jha
