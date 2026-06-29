# Order Processing System

A backend REST API for e-commerce order processing built with Spring Boot 4.1.0.

## Tech Stack

- Java 17
- Spring Boot 4.1.0
- Spring Data JPA
- H2 Database (file-based)
- Lombok
- Bean Validation

## Features

- Create orders with multiple items
- Retrieve order details by ID
- List all orders with optional status filtering
- Update order status with validated transitions
- Cancel orders (only in PENDING status)
- Scheduled job to auto-transition PENDING → PROCESSING every 5 minutes

## Order Status Flow

```
PENDING → PROCESSING → SHIPPED → DELIVERED
   ↓
CANCELLED
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create a new order |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders?status=PENDING` | List orders (optional status filter) |
| PATCH | `/api/orders/{id}/status?status=SHIPPED` | Update order status |
| POST | `/api/orders/{id}/cancel` | Cancel a pending order |

## Running the Application

```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8080`.

## H2 Console

Available at `http://localhost:8080/h2-console` with:
- JDBC URL: `jdbc:h2:file:./data/orderprocessingdb`
- Username: `sa`
- Password: *(empty)*

## Sample Requests

### Create Order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "items": [
      {"productName": "Laptop", "quantity": 1, "price": 999.99},
      {"productName": "Mouse", "quantity": 2, "price": 29.99}
    ]
  }'
```

### Get Order

```bash
curl http://localhost:8080/api/orders/{orderId}
```

### List Orders by Status

```bash
curl http://localhost:8080/api/orders?status=PENDING
```

### Update Order Status

```bash
curl -X PATCH "http://localhost:8080/api/orders/{orderId}/status?status=SHIPPED"
```

### Cancel Order

```bash
curl -X POST http://localhost:8080/api/orders/{orderId}/cancel
```

## Project Structure

```
src/main/java/com/peersland/orderprocessing/
├── controller/       # REST controllers
├── dto/              # Request/Response DTOs
├── entity/           # JPA entities
├── exception/        # Custom exceptions & global handler
├── mapper/           # Entity ↔ DTO mappers
├── repository/       # Spring Data repositories
├── service/          # Business logic & scheduled jobs
└── OrderprocessingApplication.java
```
