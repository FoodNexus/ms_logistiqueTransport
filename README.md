# Transport Management Service

Spring Boot microservice for transport in your donation workflow.

## Implemented now

- Donator **creates** a `DeliveryRequest` (links a static `batchId` + target `companyDeliveryId`)
- Delivery company **lists** requests for its id
- Company **accepts** or **declines** (decline requires a reason)
- Delivery company **CRUD transporters** scoped by `companyDeliveryId`
- Delivery company **CRUD vehicles** scoped by `companyDeliveryId` (unique plate per company)

## Run

1. Update MySQL credentials in `src/main/resources/application.properties`
2. Ensure MySQL is running
3. Run:

```bash
mvn spring-boot:run
```

Service runs on `http://localhost:8082`.

## API (Postman)

Base URL: `http://localhost:8082/api/delivery-requests`

### 1) Donator — create delivery request

`POST /api/delivery-requests`

```json
{
  "batchId": 1,
  "companyDeliveryId": 100,
  "donorId": 10,
  "receiverId": 900,
  "title": "50kg Meat Donation",
  "description": "Frozen meat boxes",
  "weightKg": 50.0,
  "pickupAddress": "Warehouse A, City",
  "deliveryAddress": "Receiver Center B, City",
  "requestedPickupStart": "2026-04-08T08:00:00",
  "requestedPickupEnd": "2026-04-08T12:00:00",
  "requestedDeliveryStart": "2026-04-08T12:00:00",
  "requestedDeliveryEnd": "2026-04-08T18:00:00",
  "urgency": "NORMAL"
}
```

`requestedDeliveryStart` may be omitted (`null`). Donors supply **time windows** and **urgency**; the company sets `plannedPickupTime` / `plannedDeliveryTime`, `assignedTransporterId`, and `assignedVehicleId` when scheduling (manual or automatic assignment).

Use a fixed `batchId` until the batch service exists. `companyDeliveryId` is how the request is routed to the right delivery company.

### 2) Delivery company — list its requests

`GET /api/delivery-requests/company/{companyDeliveryId}`

### 3) Company — accept

`POST /api/delivery-requests/{deliveryRequestId}/company/accept?companyDeliveryId=100`

### 4) Company — decline

`POST /api/delivery-requests/{deliveryRequestId}/company/decline?companyDeliveryId=100`

```json
{
  "reason": "No capacity available today"
}
```

### 5) Company — assign transporter (sets planned schedule)

`POST /api/delivery-requests/{deliveryRequestId}/company/assign-transporter?companyDeliveryId=100`

```json
{
  "transporterId": 5,
  "vehicleId": 2,
  "plannedPickupTime": "2026-04-08T09:30:00",
  "plannedDeliveryTime": "2026-04-08T15:00:00"
}
```

`vehicleId` is optional. The transporter must be **AVAILABLE**; if a vehicle is given it must be **AVAILABLE**, active, and have `maxWeightKg` ≥ the delivery weight. `plannedPickupTime` must fall within the donor’s requested pickup window; `plannedDeliveryTime` must be strictly after `plannedPickupTime`. Overlapping active deliveries block the same transporter or vehicle.

### 5b) Company — automatic transporter + vehicle assignment

`POST /api/delivery-requests/{deliveryRequestId}/company/auto-assign?companyDeliveryId=100`

Picks the best **(transporter, vehicle)** pair among active **AVAILABLE** transporters and active **AVAILABLE** vehicles with enough capacity, using score `distanceKmToPickup + 2 * activeDeliveryCount` (lower is better). Distance uses each vehicle’s `currentLatitude` / `currentLongitude` vs the pickup coordinates in the body (vehicles without coordinates get a large distance penalty). After assignment, the transporter is set to **BUSY** and the vehicle to **IN_USE**.

```json
{
  "plannedPickupTime": "2026-04-08T09:30:00",
  "plannedDeliveryTime": "2026-04-08T15:00:00",
  "pickupLatitude": 48.8566,
  "pickupLongitude": 2.3522
}
```

Returns `400` with a message if no valid pair exists.

### 6) Transporters (company CRUD)

Persists to MySQL table `transporters` (local to this service until user microservice owns profiles).

`availabilityStatus` values: **AVAILABLE**, **BUSY**, **OFFLINE** (legacy DB rows may still store old enum strings until migrated).

| Action | Request |
|--------|---------|
| Create | `POST /api/transporters` — body includes `companyDeliveryId` |
| List | `GET /api/transporters?companyDeliveryId=1` |
| Get one | `GET /api/transporters/{id}?companyDeliveryId=1` |
| Update | `PUT /api/transporters/{id}` — body includes `companyDeliveryId` |
| Delete | `DELETE /api/transporters/{id}?companyDeliveryId=1` |

Example create:

```json
{
  "companyDeliveryId": 1,
  "fullName": "Jean Dupont",
  "phone": "+33600000000",
  "email": "jean@example.com",
  "notes": "Available weekdays",
  "active": true
}
```

### 7) Vehicles (company CRUD)

Base: `http://localhost:8082/api/companies/{companyDeliveryId}/vehicles`

| Action | Method |
|--------|--------|
| Create | `POST` body: `registrationPlate`, `label`, `maxWeightKg`, `vehicleType`, `notes`, `active`, optional `status` (`AVAILABLE`, `IN_USE`, `MAINTENANCE`, `OUT_OF_SERVICE`), optional `currentLatitude` / `currentLongitude` |
| List | `GET` |
| Get one | `GET /{vehicleId}` |
| Update | `PUT /{vehicleId}` same body as create |
| Delete | `DELETE /{vehicleId}` |

Example create:

```json
{
  "registrationPlate": "AB-123-CD",
  "label": "Van 1",
  "maxWeightKg": 1500.0,
  "vehicleType": "VAN",
  "notes": null,
  "active": true,
  "status": "AVAILABLE",
  "currentLatitude": 48.8566,
  "currentLongitude": 2.3522
}
```

`registrationPlate` is unique per company (HTTP 409 if duplicate).

## Note on auth

For now, IDs are plain values in the body or query (as agreed). Later, replace with claims from your auth microservice.
