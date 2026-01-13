# Architectural & Design Decisions

This document explains the key architectural and design decisions taken while building the Ticketing System backend.

---

## 1. Why I chose this database structure

I chose a **PostgreSQL-backed relational data model** with a single authoritative
table for ticket inventory (`events`) containing:

- `total_tickets`
- `tickets_available`

### Reasons

- **Strong consistency requirements**  
  Ticket booking is a correctness-critical domain where overselling must never
  happen. PostgreSQL provides ACID guarantees, which are essential for this use case.

- **Single source of truth**  
  Keeping `tickets_available` in the same row as the event avoids cross-table
  synchronization issues and simplifies reasoning about correctness.

- **Row-level locking support**  
  PostgreSQL supports row-level pessimistic locks (`SELECT ... FOR UPDATE`), which
  is ideal for preventing race conditions when multiple users attempt to book
  tickets concurrently.

- **Simplicity over premature optimization**  
  For an initial version and evaluation-focused system, a normalized,
  transaction-safe schema is easier to reason about and debug than distributed or
  eventually consistent alternatives.

This structure intentionally optimizes for **correctness first**, which is
critical in ticketing systems.

---

## 2. Race-condition handling approaches considered (and rejected)

### a) Application-level synchronization (`synchronized`, in-memory locks)

**Rejected because:**
- Works only within a single JVM instance.
- Fails immediately when the application is horizontally scaled.
- Does not protect against concurrent requests handled by different servers.

---

### b) Optimistic locking (version columns / CAS updates)

**Considered but rejected for now because:**
- High contention events would cause frequent retries.
- Increases latency due to repeated failed transactions.
- Adds retry complexity without improving correctness guarantees.

Optimistic locking is better suited for low-contention workloads, not hot ticket
inventory rows.

---

### c) Distributed locks (Redis / Zookeeper)

**Rejected because:**
- Adds operational and infrastructure complexity.
- Introduces new failure modes (lock expiry, fencing, split-brain).
- Unnecessary when a transactional database already guarantees correctness.

---

### d) Message-queue-based serialization

**Rejected because:**
- Introduces eventual consistency.
- Makes booking confirmation asynchronous.
- Increases system complexity and user-perceived latency.

---

### Chosen approach: Database-level pessimistic locking

The final design uses:
- **Pessimistic row-level locking on the event row**
- **Single transactional boundary for validation and update**

This guarantees:
- No overselling
- Deterministic behavior under concurrency
- Correctness across multiple application instances

---

## 3. Booking model design

- A **single booking record exists per user per event**
- If a user books additional tickets for the same event, the existing booking is
  updated instead of creating a new row
- This simplifies validation, prevents duplication, and keeps booking state easy
  to reason about

The maximum number of tickets a user can book per event is **configurable via
application properties**, allowing business rules to evolve without code changes.

---

## 4. Bottlenecks at very high scale (e.g. ~1M RPS)

At extremely high request volumes, the current design would face the following
limitations:

### a) Database contention on hot rows
- Popular events would cause heavy contention on the same event rows.
- Pessimistic locking would serialize access, limiting throughput.

### b) Single-database write throughput
- Each booking requires a transactional write.
- A single primary database cannot sustain millions of writes per second.

### c) Connection pool and network limits
- Database connection pools would saturate.
- Increased latency while waiting for available connections.

---

## 5. How this design would evolve at scale

To handle very high traffic, the system would require architectural evolution,
not incremental tuning, such as:

- Sharding events across multiple databases
- Using in-memory atomic counters (e.g. Redis) with reconciliation
- Queue-based booking pipelines for extremely high-demand events
- Pre-allocation of ticket blocks per server to reduce contention

The current design is **intentionally optimized for correctness, clarity, and
predictability**, with a clear and realistic path to scale when required.

---

## Summary

- The database structure prioritizes correctness and simplicity.
- Race conditions are handled using proven database-level transactional guarantees.
- Pessimistic locking is a deliberate trade-off favoring correctness over raw throughput.
- The system is designed to be evaluation-ready and production-aligned, with a
  clear evolution path for large-scale workloads.
