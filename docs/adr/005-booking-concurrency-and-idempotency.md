# ADR-005: Consultation Slot Booking Concurrency & Idempotency

**Status:** Accepted  
**Date:** 2026-12-03  
**Context:** Both Oro's `book_call` LLM tool and the Android Booking screen reserve real designer consultation slots (`availability_slots`). Concurrent requests or network/LLM retries must never create double-bookings or duplicate notifications.

## Decision
1. **Database Constraints:**
   - `bookings.slot_id` has a **partial unique index**: `CREATE UNIQUE INDEX uq_active_booking_slot ON bookings (slot_id) WHERE status != 'cancelled'`.
   - `bookings.idempotency_key` has a **unique constraint** (`VARCHAR(128)`), supplied by the Android client or generated deterministically per `(session_id, tool_call_id)` inside Oro's `book_call` handler.
2. **Transactional Row Locking (`BookingService.book_slot`):**
   - Execute inside `async with session.begin():`
   - First check if `idempotency_key` already exists for `(customer_id, slot_id)` — if so, return the existing `Booking` (`200`/`201` idempotent replay without re-sending FCM).
   - Lock the target slot row with `SELECT * FROM availability_slots WHERE id = :slot_id FOR UPDATE`.
   - Verify `slot.status == "open"` and `slot.starts_at > now(UTC)`; otherwise raise `409 Conflict` (`SLOT_UNAVAILABLE`).
   - Update `slot.status = "booked"`, insert `Booking(status="confirmed")`, and commit.
3. **Post-Commit Notification:** Dispatch FCM push via `NotificationService` **after** transaction commit (using `asyncio.create_task` / background task with retry logging) so FCM latency or failure never rolls back a valid booking.

## Consequences
- **Positive:** Mathematically impossible to double-book a slot even under parallel race conditions or retry storms; safe for LLM tool retries.
- **Negative:** Cancelled slots reopen (`slot.status = "open"`) while keeping historical cancelled `Booking` rows, requiring the partial unique index (`WHERE status != 'cancelled'`) rather than a plain `UNIQUE(slot_id)`.
