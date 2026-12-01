# GameStore Microservices

A game store backend migrated from a Spring Boot monolith into independent microservices.

## Services
| Service | Port | Responsibility |
|---|---|---|
| API Gateway | 8080 | Routing, JWT verification, CORS |
| Auth Service | 8081 | Registration, login, JWT issuing |
| Product Service | 8082 | Catalog, search, stock, Redis caching |
| Order Service | 8084 | Orders, price lookup via Feign |
| Eureka Server | 8761 | Service discovery |

Each service owns its own PostgreSQL database.
