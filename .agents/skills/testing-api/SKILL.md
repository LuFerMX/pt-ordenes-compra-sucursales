---
name: testing-spring-boot-api
description: Test the Spring Boot REST API end-to-end. Use when verifying API endpoint changes, JWT auth, or order workflow.
---

# Testing the Spring Boot REST API

## Prerequisites
- Java 17+ and Maven installed
- No external services needed (uses H2 in-memory DB)

## Starting the Server
```bash
cd /home/ubuntu/repos/pt-ordenes-compra-sucursales
nohup mvn spring-boot:run > /tmp/spring-boot.log 2>&1 &
# Wait ~15 seconds for startup, then verify:
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/auth/login
# Should return 401 (endpoint reachable but no credentials provided)
```

## Authentication
The app uses JWT with an in-memory user. Get a token first:
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])")
```
Then pass `-H "Authorization: Bearer $TOKEN"` on all protected endpoints.

## Key Endpoints
| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | /api/auth/login | No | Get JWT token |
| POST | /api/ordenes | Yes | Create order |
| GET | /api/ordenes/{id} | Yes | Get order by ID |
| GET | /api/ordenes | Yes | List all orders |
| PUT | /api/ordenes/productos/{codigo}/precio | Yes | Update product price |

## Testing the Core Workflow
1. Login to get JWT token
2. Create an order with products (POST /api/ordenes)
3. Retrieve it (GET /api/ordenes/{id})
4. Update a product price (PUT /api/ordenes/productos/{codigo}/precio)
5. Verify the order total was recalculated (GET /api/ordenes/{id} again)

## Running Unit Tests
```bash
mvn test
```
JaCoCo coverage report is generated at `target/site/jacoco/index.html`.

## Common Issues
- Server might take 15-20 seconds to start on first run (Maven dependency resolution)
- H2 database is in-memory; data resets on server restart
- The `@Lazy` annotation on `JwtAuthenticationFilter`'s `UserDetailsService` parameter is needed to break a circular dependency with `SecurityConfig`
- Spring Boot 3.2.x uses `org.springframework.boot.test.mock.mockito.MockBean` (not `mock.bean`)

## Devin Secrets Needed
None - the app uses hardcoded in-memory credentials for local development (admin/admin123).
