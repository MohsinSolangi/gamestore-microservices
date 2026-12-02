# Design Note: Preventing Overselling

**Status:** Draft (Wed 2 Dec 2026) | **Services:** Order Service (8084), Product Service (8082, 8092)

## 1. Problem

Order Service fetches price from Product Service but never touches stock. Even once stock is checked, a naive check-then-act breaks under concurrency:

```
stock = 1
User A: read stock (1) -> ok          User B: read stock (1) -> ok
User A: stock = 1 - 1 = 0             User B: stock = 1 - 1 = 0   (or -1)
Result: 2 orders confirmed for 1 item (oversold)
```

An in-memory lock (`synchronized`) does not help: Product Service runs as **2 instances** (8082, 8092). The only shared point is the database, so the database must decide.

## 2. Decision: atomic conditional UPDATE

```sql
UPDATE product SET stock = stock - :qty
WHERE id = :id AND stock >= :qty
```

- Rows affected = 1 -> reserved. Rows affected = 0 -> not enough stock (or no such product).
- Postgres takes a row lock, so concurrent updates run one after another and the `stock >= :qty` check is re-evaluated against the latest value.
- Implemented as a `@Modifying` repository query. After it runs, evict the product from the Redis cache.

| Option | Verdict |
|---|---|
| `synchronized` / in-memory lock | Rejected: breaks with 2 instances |
| `SELECT ... FOR UPDATE` | Works, but holds the lock longer than needed |
| `@Version` optimistic lock | Works, but needs retry logic on conflicts |
| **Atomic UPDATE** | **Chosen:** one statement, no retries, no extra lock code |

## 3. Reserve / release API (internal)

Not exposed through the Gateway. Path is `/internal/**`, so the Gateway route (`/api/product/**`) never matches it. Order Service calls it by name through Feign.

| Endpoint | Body | Success | Failure |
|---|---|---|---|
| `POST /internal/products/{id}/reserve` | `{"quantity": 2}` | 200 `{id, stock}` | 409 insufficient stock, 404 unknown product, 400 quantity < 1 |
| `POST /internal/products/{id}/release` | `{"quantity": 2}` | 200 `{id, stock}` | 404, 400 |

`release` is `UPDATE ... SET stock = stock + :qty`, used on cancel and compensation.

## 4. Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant O as Order Service
    participant P as Product Service
    participant DB as Product DB

    C->>G: POST /api/orders (JWT)
    G->>O: forward + X-User-Name, X-User-Roles
    O->>P: GET /api/product/{id}/summary (Feign, price)
    O->>O: save order = PENDING
    O->>P: POST /internal/products/{id}/reserve {qty}
    P->>DB: UPDATE ... WHERE stock >= qty
    alt rows = 1
        P-->>O: 200
        O->>O: order = CONFIRMED
        O-->>C: 201 Created
    else rows = 0
        P-->>O: 409 Insufficient stock
        O->>O: order = REJECTED
        O-->>C: 409
    end
    Note over C,O: Cancel: PUT /api/orders/{id}/cancel -> release -> CANCELED
```

Multi-item orders: reserve item by item. If item N fails, **release items 1..N-1** (compensation), then reject the order.

## 5. Known gaps (planned for Week 3)

- **Order crashes after reserve, before CONFIRMED:** stock stays reserved. Fix: PENDING cleanup job that releases stale PENDING orders.
- **Client retry creates a duplicate order:** Fix: `Idempotency-Key` header.
- **Retried `release` inflates stock:** Fix: a reservation record keyed by order id, so release runs once.
- **Product Service down:** Fix: Resilience4j circuit breaker, fail fast with 503.

## 6. Done when

Stock = 10, 50 parallel order requests -> exactly 10 succeed, 40 get 409, final stock = 0.
