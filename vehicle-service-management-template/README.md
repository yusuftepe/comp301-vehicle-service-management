# Vehicle Service Management

COMP 301 assignment implementation using Java 21, Spring Boot 4.2.0, Spring Web, Spring Data JPA, H2 and synchronous Spring `RestClient` calls.

## Run locally

Run the instructor-provided inventory service first, from `parts-inventory-service`:

```bash
mvn spring-boot:run
```

Then run this application from `vehicle-service-management-template`:

```bash
mvn spring-boot:run
```

The vehicle service listens on `http://localhost:8080`; inventory listens on `http://localhost:8081`. H2 retains data for the lifetime of the application process. Console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:vehiclesdb`, user `sa`, blank password).

## API overview

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/customers` | Register customer (`fullName`, `email`, optional `phone`) |
| POST | `/api/customers/{id}/vehicles` | Register vehicle (`plateNumber`, `brand`, `model`, `productionYear`) |
| GET | `/api/customers/{id}/vehicles` | List a customer's vehicles |
| POST | `/api/appointments` | Synchronously validate parts and create appointment |
| GET | `/api/appointments/{id}` | Appointment and its items |
| GET | `/api/customers/{id}/appointments` | Customer appointment list |
| GET | `/api/vehicles/{id}/appointments` | Vehicle appointment list, date ordered |
| GET | `/api/customers/{id}/appointments/total` | Customer estimated appointment value |
| GET | `/api/appointments?status=REQUESTED&after=2026-01-01` | Appointments by status/date |

Appointment request example (prices and totals are always obtained/calculated by the server):

```json
{
  "customerId": 1,
  "vehicleId": 1,
  "appointmentDate": "2026-12-15",
  "items": [
    { "description": "Oil filter replacement", "partId": 101, "quantity": 2 },
    { "description": "Air filter replacement", "partId": 102, "quantity": 1 }
  ]
}
```

## Quick end-to-end test with curl

Use separate terminal requests. Save the returned customer and vehicle IDs for the appointment body.

```bash
curl -i -X POST http://localhost:8080/api/customers -H 'Content-Type: application/json' -d '{"fullName":"Ada Lovelace","email":"ada@example.com","phone":"555-0100"}'
curl -i -X POST http://localhost:8080/api/customers/1/vehicles -H 'Content-Type: application/json' -d '{"plateNumber":"34 ABC 123","brand":"Toyota","model":"Corolla","productionYear":2022}'
curl -i http://localhost:8080/api/customers/1/vehicles
curl -i -X POST http://localhost:8080/api/appointments -H 'Content-Type: application/json' -d '{"customerId":1,"vehicleId":1,"appointmentDate":"2026-12-15","items":[{"description":"Oil filter replacement","partId":101,"quantity":2},{"description":"Air filter replacement","partId":102,"quantity":1}]}'
curl -i -X POST http://localhost:8080/api/appointments -H 'Content-Type: application/json' -d '{"customerId":1,"vehicleId":1,"appointmentDate":"2026-12-15","items":[{"description":"Belt replacement","partId":105,"quantity":1}]}'
curl -i -X POST http://localhost:8080/api/appointments -H 'Content-Type: application/json' -d '{"customerId":1,"vehicleId":1,"appointmentDate":"2026-12-15","items":[{"description":"Unknown part","partId":999,"quantity":1}]}'
curl -i 'http://localhost:8080/api/customers/1/appointments'
curl -i 'http://localhost:8080/api/vehicles/1/appointments'
curl -i 'http://localhost:8080/api/customers/1/appointments/total'
curl -i 'http://localhost:8080/api/appointments?status=REQUESTED&after=2026-01-01'
```

Expected outcomes: normal appointment returns `201`; unavailable stock returns `409`; unknown customer, vehicle, appointment, or part returns `404`; invalid body returns `400`; unreachable inventory service returns `503`. For the outage check, stop the inventory service and send a valid appointment request.

## Repository queries

The appointment repository includes entity-based JPQL for appointments by customer and status/date, and entity Named Queries for vehicle appointments ordered by date and the customer's aggregate estimated total.
