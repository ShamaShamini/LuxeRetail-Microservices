# LuxeRetail Global Flash Sale Microservices

A learning/demo microservices system built with Java 21, Spring Boot, Spring Cloud Netflix Eureka,
Spring Cloud Gateway, PostgreSQL, Docker and Maven.

## Applications

| Application | Port | Purpose |
|---|---:|---|
| discovery-server | 8761 | Eureka service registry |
| api-gateway | 8080 | Single API entry point |
| inventory-service | 8081 | Inventory CRUD and stock reservation |
| order-service | 8082 | Order creation, lookup and cancellation |

The order service calls the inventory service through Eureka service discovery (`INVENTORY-SERVICE`).
Inventory and order data are stored in separate PostgreSQL databases.

## Requirements

- JDK 21
- Maven 3.9+
- PostgreSQL 16 (or Docker Desktop)
- Postman (optional)

## Version compatibility

This starter uses Spring Boot 3.5.16 and Spring Cloud 2025.0.3, a compatible pair.
For a production project, review the current Spring support policy and upgrade to a currently
supported compatible Spring Boot / Spring Cloud pair before deployment.

## Option A: Run locally with a local PostgreSQL server

Create two databases in PostgreSQL:

```sql
CREATE DATABASE inventory_db;
CREATE DATABASE order_db;
```

Default local credentials in `application.yml` are `postgres` / `postgres`.
Change them with environment variables if your local PostgreSQL password differs:

PowerShell example:

```powershell
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="YOUR_POSTGRES_PASSWORD"
```

Build every module from the project root:

```powershell
mvn clean package -DskipTests
```

Start the apps in separate terminals, in this order:

```powershell
mvn -pl discovery-server spring-boot:run
mvn -pl inventory-service spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

Open the Eureka dashboard: http://localhost:8761

## Option B: Run with Docker Compose

First build all application JAR files from the root:

```powershell
mvn clean package -DskipTests
```

Then build and start the containers:

```powershell
docker compose up --build
```

Stop:

```powershell
docker compose down
```

Stop and remove the database volume (this deletes local demo data):

```powershell
docker compose down -v
```

## Postman tests

All requests below use the API Gateway at `http://localhost:8080`.

### 1. Create inventory

POST `http://localhost:8080/api/inventory`

Body -> raw -> JSON:

```json
{
  "sku": "LUXE-PHONE-001",
  "productName": "Luxe Smart Phone",
  "availableQuantity": 25,
  "price": 499.99
}
```

Copy the returned `id`.

### 2. List inventory

GET `http://localhost:8080/api/inventory`

### 3. Get one inventory item

GET `http://localhost:8080/api/inventory/PASTE-INVENTORY-UUID`

### 4. Place an order

POST `http://localhost:8080/api/orders`

```json
{
  "inventoryId": "PASTE-INVENTORY-UUID",
  "quantity": 2
}
```

The Order Service discovers Inventory Service through Eureka, reserves stock and stores the order.

### 5. List orders

GET `http://localhost:8080/api/orders`

### 6. Cancel an order

PUT `http://localhost:8080/api/orders/PASTE-ORDER-UUID/cancel`

This releases the reserved quantity back to available stock.

### 7. Check stock after order/cancellation

GET `http://localhost:8080/api/inventory/PASTE-INVENTORY-UUID`

## Notes and limitations

- `ddl-auto: update` is convenient for a student demo. Use database migrations (Flyway/Liquibase)
  and controlled schema changes in production.
- The demo uses a synchronous REST call and best-effort compensation when order persistence fails.
  It is not a fully distributed ACID transaction. Production flash-sale systems should consider
  idempotency keys, an outbox/event pattern, retry policies, circuit breakers, and a durable
  reservation/expiry workflow.
- `@Version` is included on the inventory entity for optimistic locking. Under heavy contention,
  handle optimistic-lock retries and load-test the reservation endpoint.
- For AWS, build and push each image to ECR, then deploy separate ECS services. Configure health
  checks, secrets, IAM task roles, private subnets, security groups and autoscaling.
- Eureka is included because it is part of the course demonstration. In AWS, evaluate ECS Service
  Connect / Cloud Map as native discovery options as well.
- The included Docker Compose file is for local learning/testing, not a production deployment.
