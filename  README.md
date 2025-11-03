# 💼 Bulk Transaction Processing Service

A secure Spring Boot REST API for submitting and processing bulk financial transactions. Each transaction is routed to a downstream service with retry and fallback logic, and the system supports role-based access via JWT authentication.

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven

### Run the Application
```bash
./mvnw spring-boot:run
```

---

## 🔐 Authentication

Use the utility endpoint to generate JWT tokens for testing:

**POST** `/api/auth/token`
```json
{
  "username": "user1",
  "roles": ["USER"]
}
```

Include the token in your request headers:
```
Authorization: Bearer <JWT_TOKEN>
```

---

## 📮 API Endpoints

| Method | Endpoint | Role Required | Description |
|--------|----------|----------------|-------------|
| POST   | `/api/v1/bulk-transactions` | USER, ADMIN | Submit a batch of transactions |
| GET    | `/api/v1/bulk-transactions/{batchId}` | ADMIN | Retrieve results for a batch |
| POST   | `/api/auth/token` | Public | Generate JWT token for testing |

---

## 🧪 Testing

Run all tests:
```bash
./mvnw test
```

### Test Coverage Includes:
- ✅ Unit tests for service and security layers
- ✅ Integration tests for controller, fallback, and role-based access
- ✅ Validation, caching, metrics, and retry logic

---

## 📊 Metrics

Micrometer counters are exposed for monitoring:
- `transactions.success`
- `transactions.failure`

Optional: enable `/actuator/metrics` for observability.

---

## 📝 Design Notes

- Downstream communication via Feign client
- Retry and fallback handled using Resilience4j
- Batch results cached in-memory by `batchId`
- Validation enforced via Jakarta Bean Validation
- Role-based access controlled with Spring Security

---

## 📁 Project Structure

```
src/
├── main/
│   ├── controller/
│   ├── service/
│   ├── client/
│   ├── dto/
│   └── security/
├── test/
│   ├── unit/
│   └── integration/
```

---

## 📦 Technologies Used

- Spring Boot
- Spring Security
- Feign Client
- Resilience4j
- Micrometer
- JWT
- JUnit & Mockito
