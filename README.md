# Unboggling Complexity — Current Codebase Summary

This README documents the current, factual state of the repository: what controllers, services, DTOs and business rules are implemented in code right now. It intentionally avoids speculation — it reflects the actual Java classes and behavior found in the project.

Quick facts
- Language: Java (Spring Boot)
- Seed data: the application seeds two users and two rooms on startup (see `UnbogglingComplexityApplication`).

How to build & run
1. From the project root run:

```bash
mvn -DskipTests package
mvn spring-boot:run
```

2. Server listens on port 8080 by default.

Seeded sample data (on first run)
- Users: Alice, Bob
- Rooms: Room A (price=10, size=24), Room B (price=6, size=12)

Primary controllers (available endpoints)
- `com.unboggling.controller.UserController`
  - GET /api/users — list users
  - GET /api/users/{id} — get user
  - POST /api/users — create user (payload: `UserRequest`)
  - DELETE /api/users/{id}

- `com.unboggling.controller.RoomController`
  - GET /api/rooms — list rooms
  - GET /api/rooms/{id} — get room
  - POST /api/rooms — create room (payload: `RoomRequest`)
  - DELETE /api/rooms/{id}

- `com.unboggling.controller.BookingController`
  - GET /api/bookings — list all bookings
  - POST /api/bookings — create a booking (payload: `BookingRequest`)
    - `BookingRequest` fields: userId, roomId, start (yyyy-MM-dd'T'HH:mm:ss), end (same), catering (boolean)

- `com.unboggling.controller.CleaningController`
  - GET /api/cleaning — list cleaning sessions
  - POST /api/cleaning — schedule cleaning (payload: `CleaningRequest`)

- `com.unboggling.controller.UserBookingController`
  - GET /api/users/{userId}/bookings — returns user bookings enriched with cleaning price when cleaning is included (returns `UserBookingDto`)

Auxiliary code (important services and utils)
- `com.unboggling.service.BookingService`
  - Core booking creation logic, enforces booking validation rules and schedules auto-cleaning when `catering` is requested.
  - Provides `listBookingsForUser(userId)` used by `UserBookingController` to return booking+cleaning price details to users.

- `com.unboggling.service.CleaningService`
  - Schedules cleaning sessions and enforces cleaning validation rules.
  - Creates a shadow booking record (userId=0) to block the cleaning timeslot and bills the shadow booking (booking-based billing path).

- `com.unboggling.util.CleaningFeeCalculator`
  - Computes the cleaning fee based only on the room size (square meters).
  - Signature: `CleaningFeeCalculator.calculate(Integer sizeSqm)` — returns a BigDecimal fee.

- `com.unboggling.external.BillingClient` and `com.unboggling.external.ThirdPartyBillingApi`
  - `BillingClient.createInvoice(Booking)` forwards to a simulated third-party API (`ThirdPartyBillingApi`) which intentionally can fail or return soft failures (used to demonstrate brittle external dependencies).

Key business rules (as implemented)
Booking
- Minimum booking duration: 30 minutes.
- Start and end minutes must be on 15-minute boundaries (quarters: :00, :15, :30, :45).
- Duration must be a multiple of 30 minutes.
- Bookings for the same room cannot overlap (overlap test uses start < end and end > start semantics).
- The booking user must exist.

Cleaning
- Minimum cleaning unit: 15 minutes.
- Start/end must be on 15-minute boundaries and duration multiples of 15 minutes.
- Cleaning sessions cannot overlap bookings or other cleanings for the same room.
- Auto-cleaning: when a booking request has `catering=true`, the booking flow schedules a 15-minute cleaning immediately after the booking end.
- Cleaning fee: the system computes the cleaning fee solely from the room's `size` using `CleaningFeeCalculator.calculate(size)`. Time/duration is not used in that calculation.

Billing / invoice behavior (current)
- Bookings and cleanings are billed synchronously through `BillingClient`, which calls the simulated `ThirdPartyBillingApi`.
- Cleaning billing is implemented by creating a shadow `Booking` record with `userId=0`, setting that shadow booking�s `price` to the cleaning fee, and calling `Booking.billNow()` on the shadow booking. The invoice id is copied back to the `CleaningSession` for visibility.
- The third-party billing API is intentionally flaky (exceptions and soft failures) to allow teaching exercises about resilience.

Data model highlights
- `Booking` entity contains several cleaning-related fields (cleaningSessionId, cleaningStart, cleaningEnd, cleaningIncluded, cleaningInvoiceId) — this is an intentional mixing of domains present in the code.
- `Room` has `pricePer30Min` and `size` (sqm). Cleaning fee uses `size` only; booking price uses `pricePer30Min`.

Useful DTOs
- `BookingRequest` — used to create bookings. Fields: userId, roomId, start, end, catering.
- `CleaningRequest` — schedule cleaning.
- `UserBookingDto` — returned to users via GET /api/users/{userId}/bookings; it contains bookingPrice, cleaningPrice (if included) and totalPrice.

Where to look in code (important files)
- Application entry & seed: `UnbogglingComplexityApplication.java`
- Booking logic: `com.unboggling.service.BookingService` and `com.unboggling.controller.BookingController`
- Cleaning logic: `com.unboggling.service.CleaningService` and `com.unboggling.controller.CleaningController`
- Billing simulator: `com.unboggling.external.BillingClient`, `com.unboggling.external.ThirdPartyBillingApi`, `com.unboggling.external.ExternalBillingException`
- Cleaning fee: `com.unboggling.util.CleaningFeeCalculator`
- User bookings view: `com.unboggling.controller.UserBookingController` and `com.unboggling.dto.UserBookingDto`
- Repositories: `com.unboggling.repositories.*` (BookingRepository includes `findByUserId`)

Teaching notes / suggested next steps
- The code intentionally mixes concerns to create refactoring opportunities. Good exercises:
  - Extract a single billing ownership and remove the shadow booking duplication.
  - Make cleaning billing asynchronous (outbox) to avoid brittle synchronous external calls.
  - Enforce `Room.size` as required to avoid fallback defaults.

If you want I can now:
- (A) replace the current README file with this content (I will save it to `README.md`), or
- (B) add short example curl commands for each endpoint into the README,
- (C) run the application and demonstrate the booking+catering flow live.

Tell me which of (A/B/C) you'd like next.
