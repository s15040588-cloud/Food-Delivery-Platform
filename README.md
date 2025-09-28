# Food Delivery Platform

A comprehensive microservices-based food delivery platform built with Java 17, Spring Boot 3.2.x, and following Domain-Driven Design principles.

## 🏗️ Architecture

This platform consists of 4 main services:

- **User Service** (Port 8081) - User registration, authentication, profile management
- **Restaurant Service** (Port 8082) - Restaurant and dish management
- **Order Service** (Port 8083) - Order processing, payment simulation, PDF receipts
- **API Gateway** (Port 8080) - Request routing and load balancing

### Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.4, Spring Security, Spring Data JPA
- **Database**: PostgreSQL (separate DB per service)
- **Message Broker**: Apache Kafka
- **Build Tool**: Gradle with Kotlin DSL
- **Testing**: JUnit 5, Mockito, Testcontainers
- **Documentation**: OpenAPI 3 (Swagger)
- **Containerization**: Docker, Docker Compose
- **CI/CD**: GitHub Actions

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Docker & Docker Compose
- Git

### Local Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd food-delivery-platform
   ```

2. **Start infrastructure services**
   ```bash
   docker-compose up -d user-postgres restaurant-postgres order-postgres kafka zookeeper
   ```

3. **Build all services**
   ```bash
   # Build each service
   cd user_service && ./gradlew clean build
   cd ../restaurant_service && ./gradlew clean build
   cd ../order_service && ./gradlew clean build
   cd ../api_gateway && ./gradlew clean build
   ```

4. **Run services locally**
   ```bash
   # Terminal 1 - User Service
   cd user_service && ./gradlew bootRun

   # Terminal 2 - Restaurant Service
   cd restaurant_service && ./gradlew bootRun

   # Terminal 3 - Order Service
   cd order_service && ./gradlew bootRun

   # Terminal 4 - API Gateway
   cd api_gateway && ./gradlew bootRun
   ```

### Docker Compose Setup

Run the entire platform with Docker:

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down
```

## 📋 Environment Variables

### Required Environment Variables

| Variable | Description | Default | Example |
|----------|-------------|---------|---------|
| `JWT_SECRET` | Secret key for JWT token signing | `mySecretKey` | `your-secret-key-here` |
| `WEBHOOK_URL` | URL for order status webhooks | - | `https://your-app.com/webhooks` |
| `WEBHOOK_SECRET` | Secret for HMAC webhook signing | `webhook-secret-key` | `your-webhook-secret` |

### Service-Specific Variables

**User Service:**
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/userdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
JWT_SECRET=mySecretKey
```

**Restaurant Service:**
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5434/restaurantdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
```

**Order Service:**
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5435/orderdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092
APP_RESTAURANT_URL=http://localhost:8082
WEBHOOK_URL=https://your-webhook-endpoint.com
WEBHOOK_SECRET=your-webhook-secret
```

## 🔧 API Documentation

Once services are running, access API documentation:

- **API Gateway**: http://localhost:8080/swagger-ui.html
- **User Service**: http://localhost:8081/swagger-ui.html
- **Restaurant Service**: http://localhost:8082/swagger-ui.html
- **Order Service**: http://localhost:8083/swagger-ui.html

## 📡 API Examples

### Authentication

```bash
# Register a new user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

### Restaurants

```bash
# List all restaurants
curl http://localhost:8080/api/restaurants

# Get restaurant details
curl http://localhost:8080/api/restaurants/1

# Search restaurants by cuisine
curl "http://localhost:8080/api/restaurants?cuisine=Italian"
```

### Orders

```bash
# Create an order (requires authentication headers)
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -H "X-User-Id: <user-uuid>" \
  -H "X-User-Roles: USER" \
  -d '{
    "restaurantId": "<restaurant-uuid>",
    "items": [
      {
        "dishId": "<dish-uuid>",
        "dishName": "Pizza Margherita",
        "price": 18.99,
        "quantity": 2
      }
    ],
    "paymentMethod": "CREDIT_CARD"
  }'

# Get order details
curl http://localhost:8080/api/orders/<order-id> \
  -H "X-User-Id: <user-uuid>" \
  -H "X-User-Roles: USER"

# Update order status (admin only)
curl -X PUT http://localhost:8080/api/orders/<order-id>/status \
  -H "Content-Type: application/json" \
  -H "X-User-Id: <admin-uuid>" \
  -H "X-User-Roles: ADMIN" \
  -d '{"status": "CONFIRMED"}'

# Download PDF receipt
curl http://localhost:8080/api/orders/<order-id>/receipt \
  -H "X-User-Id: <user-uuid>" \
  -H "X-User-Roles: USER" \
  -o receipt.pdf
```

## 🧪 Testing

### Running Unit Tests

```bash
# Run tests for all services
./gradlew test

# Run tests for specific service
cd order_service && ./gradlew test
```

### Running Integration Tests

```bash
# Run integration tests (requires Docker)
./gradlew integrationTest

# Run integration tests for specific service
cd order_service && ./gradlew integrationTest
```

### Test Coverage

```bash
# Generate coverage reports
./gradlew jacocoTestReport

# View coverage reports
open order_service/build/reports/jacoco/test/html/index.html
```

## 🔄 Kafka Events

The platform publishes the following events:

### Order Events (Topic: `orders`)

- `OrderCreated` - When a new order is placed
- `OrderConfirmed` - When restaurant confirms the order
- `OrderOutForDelivery` - When order is out for delivery
- `OrderCompleted` - When order is delivered
- `OrderCancelled` - When order is cancelled
- `OrderReminder` - Reminder for pending orders

### Event Schema Example

```json
{
  "eventType": "OrderCreated",
  "orderId": "uuid",
  "userId": "uuid",
  "restaurantId": "uuid",
  "status": "PLACED",
  "total": 29.98,
  "timestamp": "2024-01-01T12:00:00Z",
  "items": [
    {
      "id": "uuid",
      "dishId": "uuid",
      "dishName": "Pizza Margherita",
      "price": 14.99,
      "quantity": 2
    }
  ]
}
```

## 📦 Webhooks

The Order Service sends webhook notifications for order status changes.

### Webhook Configuration

Set the following environment variables:
- `WEBHOOK_URL`: Your webhook endpoint
- `WEBHOOK_SECRET`: Secret for HMAC-SHA256 signature

### Webhook Payload

```json
{
  "orderId": "uuid",
  "userId": "uuid",
  "restaurantId": "uuid",
  "status": "CONFIRMED",
  "event": "OrderConfirmed",
  "total": 29.98,
  "timestamp": "2024-01-01T12:00:00Z"
}
```

### Webhook Security

Webhooks are signed with HMAC-SHA256. Verify the signature using the `X-Signature-256` header:

```bash
# Header format: sha256=<signature>
X-Signature-256: sha256=a1b2c3d4e5f6...
X-Event-Type: OrderConfirmed
```

## 🔧 Database Migrations

### User Service (Liquibase)

```bash
# Run migrations
cd user_service && ./gradlew update

# Rollback migrations
cd user_service && ./gradlew rollbackCount -PliquibaseCommandValue=1
```

### Restaurant Service (Flyway)

```bash
# Run migrations
cd restaurant_service && ./gradlew flywayMigrate

# Migration info
cd restaurant_service && ./gradlew flywayInfo
```

### Order Service (Liquibase)

```bash
# Run migrations
cd order_service && ./gradlew update
```

## 📊 Monitoring & Health Checks

All services expose actuator endpoints:

- Health: `http://localhost:808X/actuator/health`
- Metrics: `http://localhost:808X/actuator/metrics`
- Info: `http://localhost:808X/actuator/info`

## 🔐 Security

### Authentication

The platform uses JWT tokens for authentication with header-based mock authentication for development:

- `X-User-Id`: User UUID
- `X-User-Roles`: Comma-separated roles (USER, ADMIN, DELIVERY)

### Authorization

- **USER**: Can create orders, view own orders, download own receipts
- **ADMIN**: Can manage restaurants, view all orders, update order status
- **DELIVERY**: Can update order status to OUT_FOR_DELIVERY

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Issues**
   ```bash
   # Check if PostgreSQL containers are running
   docker-compose ps
   
   # View database logs
   docker-compose logs user-postgres
   ```

2. **Kafka Connection Issues**
   ```bash
   # Check Kafka health
   docker-compose logs kafka
   
   # List Kafka topics
   docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092
   ```

3. **Service Not Starting**
   ```bash
   # Check service logs
   docker-compose logs order-service
   
   # Check port conflicts
   netstat -tulpn | grep :8083
   ```

### Debug Mode

Enable debug logging by setting:
```bash
LOGGING_LEVEL_COM_FOOD_DELIVERY=DEBUG
```

## 🚀 Deployment

### Production Considerations

1. **Environment Variables**: Set all required environment variables
2. **Database**: Use managed PostgreSQL instances
3. **Kafka**: Use managed Kafka service (AWS MSK, Confluent Cloud)
4. **Secrets**: Use proper secret management (AWS Secrets Manager, Vault)
5. **Monitoring**: Add proper monitoring and alerting
6. **Load Balancing**: Use proper load balancers for high availability

### Docker Production Build

```bash
# Build production images
docker-compose -f docker-compose.prod.yml build

# Deploy to production
docker-compose -f docker-compose.prod.yml up -d
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/new-feature`
3. Make changes and add tests
4. Commit changes: `git commit -am 'Add new feature'`
5. Push to branch: `git push origin feature/new-feature`
6. Submit a Pull Request

### Code Style

- Follow Google Java Style Guide
- Use Spotless for code formatting: `./gradlew spotlessApply`
- Maintain test coverage above 80%

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.
