# Dev Mode Implementation - Complete Backend-Only Solution

## Overview

This document describes the complete **backend-only Developer Mode (Dev Mode)** implementation for the Plateful Spring Boot project. Dev Mode provides instant authentication, demo data seeding, mock order creation, and logging capabilities for faster development and testing.

**⚠️ IMPORTANT: Dev Mode is COMPLETELY DISABLED in production. All services and controllers are annotated with `@Profile("dev")` and will not be loaded when `spring.profiles.active` is NOT `dev`.**

---

## Architecture

### Module Structure

```
src/main/java/com/Plateful/Plateful/modules/dev/
├── config/
│   └── DevConfig.java                 # Dev Mode configuration
├── dto/
│   ├── DevTokenResponse.java          # Token generation response
│   ├── DevSeedResponse.java           # Data seeding response
│   ├── DevOrderMockResponse.java      # Mock order response
│   └── DevLogEntry.java               # Log entry DTO
├── service/
│   ├── DevAuthService.java            # Authentication & token generation
│   ├── DevDataSeederService.java      # Demo data seeding
│   ├── DevOrderMockService.java       # Mock order creation
│   └── DevLoggingService.java         # Development logging
└── web/
    ├── DevAuthController.java         # Auth endpoints
    ├── DevDataController.java         # Data management endpoints
    ├── DevOrdersController.java       # Mock order endpoints
    └── DevLogsController.java         # Logging endpoints
```

---

## Features

### 1. Quick Authentication & Role Impersonation

**Endpoints:**
- `GET /dev/auth/token?role={ROLE}&branchId={ID}&restaurantId={ID}` - Generate instant JWT token
- `GET /dev/auth/impersonate?username={USERNAME}` - Impersonate existing user
- `GET /dev/auth/switch-role?currentUsername={USER}&newRole={ROLE}&branchId={ID}` - Switch role

**Example:**
```bash
# Get token for ADMIN role with branchId=1
GET /dev/auth/token?role=ADMIN&branchId=1

# Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "dev-admin-branch1",
  "userId": 1234567890,
  "role": "ROLE_ADMIN",
  "restaurantId": 1,
  "branchId": 1,
  "message": "Dev Mode: Token generated successfully"
}
```

**Features:**
- Instant token generation without manual login
- Auto-creates mock users if they don't exist
- Supports all roles: `ROLE_SUPERADMIN`, `ROLE_ADMIN`, `ROLE_KITCHEN`, `ROLE_WAITER`
- Includes branch/restaurant context in token

---

### 2. Demo Data Management

**Endpoints:**
- `POST /dev/data/seed` - Create full demo setup
- `DELETE /dev/data/clear` - Remove all demo data
- `POST /dev/data/reset` - Reset to default demo state

**Example:**
```bash
# Seed demo data
POST /dev/data/seed

# Response:
{
  "message": "Dev Mode: Demo data seeded successfully. Use the credentials below to login.",
  "createdData": {
    "restaurant": {"id": 1, "name": "Dev Mode Restaurant"},
    "branches": [
      {"id": 1, "name": "Main Branch"},
      {"id": 2, "name": "Downtown Branch"}
    ],
    "tables": [...],
    "menuItems": [...],
    "users": [...]
  },
  "credentials": {
    "dev-superadmin": "dev123",
    "dev-admin-branch1": "dev123",
    "dev-kitchen-branch1": "dev123",
    "dev-waiter-branch1": "dev123"
  }
}
```

**What Gets Created:**
- 1 Restaurant (ID: 1)
- 2 Branches (ID: 1, 2)
- 5 Tables (ID: 1-5)
- 10 Menu Items (ID: 1-10)
- 4 Users (all roles: SUPERADMIN, ADMIN, KITCHEN, WAITER)
- All users have password: `dev123`

---

### 3. Mock Orders

**Endpoints:**
- `POST /dev/orders/mock?status={STATUS}&tableId={ID}` - Create mock order with specific status
- `POST /dev/orders/transition/{orderId}?toStatus={STATUS}` - Force order status transition (bypasses business rules)
- `POST /dev/orders/scenario/{scenario}` - Create test scenario orders

**Example:**
```bash
# Create mock order in ORDERED status
POST /dev/orders/mock?status=ORDERED&tableId=1

# Response:
{
  "message": "Dev Mode: Mock order created successfully",
  "order": {
    "id": 1234567890,
    "restaurantId": 1,
    "branchId": 1,
    "tableId": 1,
    "status": "ORDERED",
    "totalCents": 2997,
    "items": [...],
    "notes": "Dev Mode: Mock order"
  },
  "devToken": null
}
```

**Force Status Transition:**
```bash
# Force order to PREPARING status (bypasses validation)
POST /dev/orders/transition/1234567890?toStatus=PREPARING
```

**Test Scenarios:**
- `POST /dev/orders/scenario/kitchen-test` - Creates orders in ORDERED and PREPARING status
- `POST /dev/orders/scenario/waiter-test` - Creates order in PREPARED_WAITING status
- `POST /dev/orders/scenario/payment-test` - Creates order in SERVED status (ready for payment)

---

### 4. Development Logging

**Endpoints:**
- `GET /dev/logs/requests?limit={N}` - Get API request/response logs
- `GET /dev/logs/firebase?limit={N}` - Get Firebase operation logs
- `GET /dev/logs/errors?limit={N}` - Get error logs
- `GET /dev/logs/auth?limit={N}` - Get authentication logs
- `DELETE /dev/logs` - Clear all logs

**Example:**
```bash
# Get recent request logs
GET /dev/logs/requests?limit=50

# Response:
[
  {
    "timestamp": "2025-01-15T10:30:00",
    "level": "INFO",
    "category": "REQUEST",
    "message": "POST /api/orders (Duration: 45ms)",
    "data": {
      "method": "POST",
      "path": "/api/orders",
      "requestBody": "...",
      "responseBody": "...",
      "durationMs": 45
    }
  },
  ...
]
```

**Features:**
- In-memory log storage (max 1000 entries per category)
- Thread-safe using `ConcurrentLinkedQueue`
- Logs requests, Firebase operations, errors, and auth events
- Automatically maintains max size

---

## Security

### Profile-Based Activation

**All Dev Mode components are protected by `@Profile("dev")`:**

```java
@Service
@Profile("dev")  // Only active when spring.profiles.active=dev
public class DevAuthService { ... }
```

**This means:**
- Dev Mode is **completely disabled** in production
- Controllers and services won't even be loaded if profile is not `dev`
- No security risk in production deployments

### Security Configuration

Dev Mode endpoints are configured in `SecurityConfig.java`:

```java
// Dev Mode endpoints (DEV-ONLY: Only available when spring.profiles.active=dev)
// Controllers are marked with @Profile("dev"), so they won't exist in production
.requestMatchers("/dev/**").permitAll()
```

### Optional Additional Security

For additional security in dev environments, you can:
1. **IP Whitelist**: Add `@PreAuthorize` with IP check
2. **Header Check**: Require `X-Dev-Mode-Key` header with secret
3. **Localhost Only**: Restrict to `127.0.0.1` or `localhost`

---

## Usage Examples

### Complete Testing Workflow

```bash
# 1. Seed demo data
POST /dev/data/seed
# Save the token from response or use /dev/auth/token

# 2. Get token for ADMIN role
GET /dev/auth/token?role=ADMIN&branchId=1
# Copy the token

# 3. Use token in API calls
GET /api/menu
Authorization: Bearer <token>

# 4. Create mock order
POST /dev/orders/mock?status=ORDERED&tableId=1

# 5. Force status transition
POST /dev/orders/transition/{orderId}?toStatus=PREPARING

# 6. Check logs
GET /dev/logs/requests?limit=10
```

### Switching Roles

```bash
# Start as ADMIN
GET /dev/auth/token?role=ADMIN&branchId=1
# Token1: <admin-token>

# Switch to KITCHEN role
GET /dev/auth/switch-role?currentUsername=dev-admin-branch1&newRole=KITCHEN&branchId=1
# Token2: <kitchen-token>

# Use different token for different operations
```

---

## Configuration

### Enable Dev Mode

Set active profile to `dev`:

**application.yml:**
```yaml
spring:
  profiles:
    active: dev
```

**Environment Variable:**
```bash
export SPRING_PROFILES_ACTIVE=dev
```

**Command Line:**
```bash
java -jar app.jar --spring.profiles.active=dev
```

### Disable Dev Mode in Production

**application-prod.yml:**
```yaml
spring:
  profiles:
    active: prod  # Dev Mode will NOT be loaded
```

---

## Files Created

### Configuration
- `src/main/java/com/Plateful/Plateful/modules/dev/config/DevConfig.java`

### DTOs
- `src/main/java/com/Plateful/Plateful/modules/dev/dto/DevTokenResponse.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/dto/DevSeedResponse.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/dto/DevOrderMockResponse.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/dto/DevLogEntry.java`

### Services
- `src/main/java/com/Plateful/Plateful/modules/dev/service/DevAuthService.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/service/DevDataSeederService.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/service/DevOrderMockService.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/service/DevLoggingService.java`

### Controllers
- `src/main/java/com/Plateful/Plateful/modules/dev/web/DevAuthController.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/web/DevDataController.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/web/DevOrdersController.java`
- `src/main/java/com/Plateful/Plateful/modules/dev/web/DevLogsController.java`

### Security Updates
- Updated `src/main/java/com/Plateful/Plateful/config/SecurityConfig.java` to allow `/dev/**` endpoints

---

## API Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/dev/auth/token` | Generate instant JWT token for role |
| GET | `/dev/auth/impersonate` | Impersonate existing user |
| GET | `/dev/auth/switch-role` | Switch role for current user |
| POST | `/dev/data/seed` | Seed demo data |
| DELETE | `/dev/data/clear` | Clear demo data |
| POST | `/dev/data/reset` | Reset demo data |
| POST | `/dev/orders/mock` | Create mock order |
| POST | `/dev/orders/transition/{orderId}` | Force order status transition |
| POST | `/dev/orders/scenario/{scenario}` | Create test scenario |
| GET | `/dev/logs/requests` | Get request logs |
| GET | `/dev/logs/firebase` | Get Firebase logs |
| GET | `/dev/logs/errors` | Get error logs |
| GET | `/dev/logs/auth` | Get auth logs |
| DELETE | `/dev/logs` | Clear all logs |

---

## Testing

### Test Dev Mode is Working

```bash
# 1. Verify Dev Mode endpoints are available (only in dev profile)
curl http://localhost:8080/dev/auth/token?role=ADMIN&branchId=1

# 2. If you get 404, Dev Mode is not active (check spring.profiles.active)
# 3. If you get response with token, Dev Mode is working!
```

### Test Production Safety

```bash
# 1. Run with prod profile
export SPRING_PROFILES_ACTIVE=prod
java -jar app.jar

# 2. Try to access Dev Mode endpoint
curl http://localhost:8080/dev/auth/token?role=ADMIN

# 3. Should get 404 (controllers don't exist in prod)
```

---

## Notes

1. **Mock Users**: Dev Mode creates users with username pattern: `dev-{role}-branch{id}` (e.g., `dev-admin-branch1`)
2. **Default Password**: All seeded users have password `dev123`
3. **Deterministic IDs**: Demo data uses fixed IDs (restaurant=1, branch=1,2, etc.) for consistent testing
4. **Firebase Data**: Uses same Firebase database with demo data. Consider using separate dev Firebase project for isolation.
5. **Logging**: In-memory logs are lost on restart. For persistent logs, integrate with external logging service.

---

## Troubleshooting

### Dev Mode endpoints return 404
- **Check**: `spring.profiles.active=dev` in `application.yml` or environment variable
- **Solution**: Set `spring.profiles.active=dev` and restart application

### Token generation fails
- **Check**: User repository is accessible
- **Solution**: Ensure Firebase is configured correctly

### Mock order creation fails
- **Check**: Demo data is seeded first (`POST /dev/data/seed`)
- **Solution**: Seed demo data before creating mock orders

---

## Future Enhancements

1. **Persistent Logging**: Store logs in database/file
2. **Export/Import Snapshots**: Save/restore Firebase data snapshots
3. **Performance Testing**: Load testing tools
4. **Data Validator**: Verify Firebase structure matches entities
5. **Scenario Playback**: Record and replay API call sequences

---

**✅ Implementation Complete**

All Dev Mode features are fully implemented and ready for use. Remember to:
- Enable Dev Mode only in development (`spring.profiles.active=dev`)
- Never deploy with Dev Mode enabled in production
- Use Dev Mode to accelerate development and testing workflows

