# Event Ticket Booking Backend

REST API for registering users, publishing and searching events, booking tickets, and cancelling bookings. The application uses Spring Boot, PostgreSQL, Spring Security with JWT, and JPA. Prices are stored as decimal values, and row-level locks protect available-seat counts during bookings and cancellations.

## Run locally

Requirements: Java 17 or newer and PostgreSQL.

1. Create a PostgreSQL database named `event_ticket_booking`.
2. Set connection and token settings as needed:

   ```powershell
   $env:DATABASE_URL = "jdbc:postgresql://localhost:5432/event_ticket_booking"
   $env:DATABASE_USERNAME = "postgres"
   $env:DATABASE_PASSWORD = "<your-local-database-password>"
   $env:JWT_SECRET = "<a-random-secret-at-least-32-bytes-long>"
   ```

   `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS` (milliseconds), and `CORS_ALLOWED_ORIGINS` are configurable. Defaults are intended only for local development; set a unique `JWT_SECRET` and suitable database credentials before deployment. CORS defaults to `http://localhost:5173,http://localhost:3000`.

3. Start the API:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   The API listens on `http://localhost:8080`. Hibernate creates or updates the schema on startup.

Run the test suite with:

```powershell
.\mvnw.cmd test
```

Tests use an isolated in-memory H2 database; the application itself uses PostgreSQL.

## Authentication and roles

Register or log in at the endpoints below. Both return a bearer token. Send it on protected requests as `Authorization: Bearer <token>`. New registrations always receive the `USER` role. To grant administrator access, promote an existing account through a trusted database administration connection:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your-username';
```

## API

All event and booking endpoints require a valid JWT. Event creation, update, deletion, and adding seats require the `ADMIN` role. Error responses include `timestamp`, `status`, `error`, `message`, and `path`.

| Method | Path | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register with `username`, `password`, and `email` |
| `POST` | `/api/auth/login` | Public | Log in with `username` and `password` |
| `GET` | `/api/events` | User | List upcoming events |
| `GET` | `/api/events/search` | User | Filter with optional `name`, `venue`, `category`, `minPrice`, `maxPrice`, `startDate`, and `endDate` |
| `POST` | `/api/events` | Admin | Create an event |
| `PUT` | `/api/events/{id}` | Admin | Update an event |
| `DELETE` | `/api/events/{id}` | Admin | Delete an event without booking history |
| `POST` | `/api/events/{id}/add-seats` | Admin | Add seats with `{"seats": 50}` |
| `POST` | `/api/events/{id}/book` | User | Book tickets with `{"tickets": 2}` |
| `GET` | `/api/bookings/me` | User | List the signed-in user's bookings |
| `POST` | `/api/bookings/{id}/cancel` | Owner | Cancel a booking before its event starts |

Event creation and updates accept `eventCode`, `name`, `venue`, `category`, `eventDateTime`, `ticketPrice`, and `seatsAvailable`. Categories are `CONCERT`, `CONFERENCE`, `SPORTS`, and `THEATRE`. Prices must be positive and have at most two decimal places. Search date-time parameters use ISO local date-time format, for example `2027-05-20T19:30:00`.

The API rejects duplicate event codes, invalid ticket counts, insufficient inventory, bookings for started events, repeated cancellations, and cancellations by anyone other than the booking owner. Booking totals use the ticket price at the time of purchase.

## Test report

Latest local run: `.\mvnw.cmd test` — **22 tests passed, 0 failures, 0 errors**.

## My AI Usage

I used GitHub Copilot during this session to help implement the backend controllers and services, draft business-rule and API tests, and diagnose test failures. I used the test results to guide fixes and reviewed the resulting behavior against the booking, authorization, and persistence requirements. AI accelerated scaffolding and iteration; verifying the generated changes with tests and checking the business rules remained part of the development workflow.
