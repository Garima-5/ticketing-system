# decisions.md

## 1. Why I chose this database structure

I chose a relational database–backed structure with a single authoritative table
for ticket inventory (e.g. `events`) containing:

- `total_tickets`
- `tickets_available`

### Reasons:
- **Strong consistency requirements**: Ticket booking is a classic case where
  overselling must never happen. A relational database provides ACID guarantees,
  which are essential here.
- **Single source of truth**: Keeping `tickets_available` in the same row as the
  event avoids cross-table synchronization issues and simplifies correctness.
- **Row-level locking support**: Relational databases allow row-level locks
  (`SELECT ... FOR UPDATE`), which is ideal for preventing race conditions when
  multiple users try to book simultaneously.
- **Simplicity over premature optimization**: For an initial version, a normalized,
  transaction-safe schema is easier to reason about and debug than distributed
  or eventually consistent alternatives.

This structure optimizes for correctness first, which is critical in ticketing
systems.

---

## 2. Other race-condition handling approaches considered (and rejected)

### a) Application-level synchronization (e.g. `synchronized` blocks or locks)
**Rejected because:**
- Works only within a single JVM instance.
- Breaks immediately when the application is scaled horizontally.
- Does not protect against concurrent requests handled by different servers.

### b) Optimistic locking (version column / CAS updates)
**Considered but rejected for now because:**
- Under high contention (popular events), retries become frequent.
- Leads to higher latency and wasted compute due to repeated failures.
- Adds complexity in retry handling logic.

Optimistic locking can work well for low-contention systems but is not ideal for
hot rows like ticket inventory.

### c) Distributed locks (Redis / Zookeeper)
**Rejected because:**
- Adds operational complexity and an additional failure point.
- Requires careful handling of lock expiry and fencing tokens.
- Overkill for a system that already relies on a transactional database.

### d) Message queue–based serialization
**Rejected because:**
- Introduces eventual consistency.
- Booking confirmation becomes asynchronous.
- Increases system complexity and user-facing latency.

### Chosen approach: **Database-level row locking**
Using a transaction with row-level locking ensures:
- No overselling
- Simple correctness model
- Works across multiple application instances

---

## 3. Bottlenecks at 1 million requests per second (RPS)

At very high scale, the current design would face the following bottlenecks:

### a) Database contention on hot rows
- Popular events would cause heavy contention on the same database rows.
- Row-level locking would serialize access, limiting throughput.

### b) Single database write throughput
- Each booking requires a transactional write.
- A single primary database cannot handle 1M write transactions/sec.

### c) Network and connection pool limits
- Database connection pools would saturate.
- Increased latency due to waiting for available connections.

---

## How this design would evolve at scale

To handle ~1M RPS, the system would need architectural changes such as:
- **Sharding events** across multiple databases
- **In-memory counters** (e.g. Redis atomic operations) with periodic reconciliation
- **Queue-based booking pipelines** for high-demand events
- **Pre-allocation of ticket blocks** per server to reduce contention

The current design is intentionally optimized for **correctness and clarity**
rather than extreme scale, with a clear path to evolve when needed.

---

## Summary

- The database structure prioritizes correctness and simplicity.
- Race conditions are handled at the database level using proven transactional guarantees.
- The main bottleneck at massive scale is database contention, which would require
  architectural evolution rather than incremental tuning.
