# Vehicle Service Management — study reference

Java 21 / Spring Boot 4.2.0 / Maven. Customer, vehicle and appointment management with H2 and synchronous HTTP calls to
the instructor's Parts Inventory Service. No Docker.

## Run

1. Open the two Maven projects in IntelliJ, using JDK 21.
2. Run `PartsInventoryApplication` (8081) first.
3. Run `VehicleServiceApplication` (8080). Alternatively, run `mvn spring-boot:run` in each directory.
4. Health: http://localhost:8080/api/health
5. H2: http://localhost:8080/h2-console — JDBC URL `jdbc:h2:mem:vehiclesdb`, user `sa`, blank password. Data lasts for
   the application lifetime.

## Test

Open `requests.http` in IntelliJ HTTP Client and execute in order. Use returned IDs if not 1. Expected HTTP statuses
appear above each request. With a fresh database, two oil filters and one air filter cost 950.00. Stop only the
inventory service before the 503 test. The final total should remain 950.00 after failed requests. Requests are provided
for local verification; they were not executed in the generation environment (Maven and network access unavailable).

## Design

- Existing JPA relationships and four JPQL/named queries are preserved.
- Response records prevent recursive JSON and include appointment items.
- The service checks ownership, calls inventory synchronously, checks cumulative quantity for repeated part IDs,
  calculates prices and persists all items only on success.
- `CONFIRMED` is the chosen initial status. This assignment checks stock only, it does not decrement or reserve
  inventory remotely.
- Additional GET `/api/appointments?status=CONFIRMED&afterDate=2026-12-01` exposes the fourth required query for
  testing.
- Inventory errors map to 404/503; unavailable stock to 409; invalid input to 400. POST success is 201.

Academic note: the handout prohibits AI-generated implementation for submission. This copy is a study reference, not an
independently produced assignment submission.
