# Dev Mode - Complete Usage & Structure Guide

## Table of Contents

1. [Directory & Module Structure](#directory--module-structure)
2. [Endpoint Reference](#endpoint-reference)
3. [Quick Start](#quick-start)
4. [Scenario-Based Testing Guide](#scenario-based-testing-guide)
5. [Debugging & Troubleshooting](#debugging--troubleshooting)
6. [Module Interactions](#module-interactions)

---

## Directory & Module Structure

### Complete File Structure

```
src/main/java/com/Plateful/Plateful/modules/dev/
│
├── config/
│   └── DevConfig.java                    # Dev Mode configuration (profile-based activation)
│
├── dto/
│   ├── DevTokenResponse.java             # Response for token generation
│   ├── DevSeedResponse.java              # Response for data seeding operations
│   ├── DevOrderMockResponse.java         # Response for mock order creation
│   └── DevLogEntry.java                  # Log entry structure
│
├── service/
│   ├── DevAuthService.java               # Authentication & token generation logic
│   ├── DevDataSeederService.java         # Demo data seeding logic
│   ├── DevOrderMockService.java          # Mock order creation & status transitions
│   └── DevLoggingService.java            # In-memory logging service
│
└── web/
    ├── DevAuthController.java            # Authentication endpoints (/dev/auth/**)
    ├── DevDataController.java            # Data management endpoints (/dev/data/**)
    ├── DevOrdersController.java          # Mock order endpoints (/dev/orders/**)
    └── DevLogsController.java            # Logging endpoints (/dev/logs/**)
```

### Module Responsibilities

| Module        | Responsibility | Key Methods |
|--------       |---------------|-------------|
| **DevConfig** | Profile-based activation | `@Profile("dev")` annotation |
| **DevAuthService** | Token generation, user impersonation | `generateTokenForRole()`, `impersonateUser()`, `switchRole()` |
| **DevDataSeederService** | Demo data creation | `seedDemoData()`, `clearDemoData()`, `resetDemoData()` |
| **DevOrderMockService** | Mock orders, status transitions | `createMockOrder()`, `forceStatusTransition()`, `createTestScenario()` |
| **DevLoggingService** | Request/error/Firebase logging | `logRequest()`, `logError()`, `logFirebaseOperation()`, `logAuth()` |
| **DevAuthController** | Auth API endpoints | `/dev/auth/token`, `/dev/auth/impersonate`, `/dev/auth/switch-role` |
| **DevDataController** | Data management API | `/dev/data/seed`, `/dev/data/clear`, `/dev/data/reset` |
| **DevOrdersController** | Mock order API | `/dev/orders/mock`, `/dev/orders/transition/{id}`, `/dev/orders/scenario/{name}` |
| **DevLogsController** | Logging API | `/dev/logs/requests`, `/dev/logs/firebase`, `/dev/logs/errors`, `/dev/logs/auth` |

---

## Endpoint Reference

### Authentication Endpoints (`/dev/auth/**`)

#### 1. Generate Token
```http
GET /dev/auth/token?role={ROLE}&branchId={ID}&restaurantId={ID}
```

**Parameters:**
- `role` (required): `SUPERADMIN`, `ADMIN`, `KITCHEN`, `WAITER`
- `branchId` (optional): Branch ID for role-specific users
- `restaurantId` (optional): Restaurant ID (defaults to 1)

**Response:**
```json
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

---

#### 2. Impersonate User
```http
GET /dev/auth/impersonate?username={USERNAME}
```

**Parameters:**
- `username` (required): Existing username to impersonate

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "superadmin",
  "userId": 1,
  "role": "ROLE_SUPERADMIN",
  "restaurantId": 1,
  "branchId": null,
  "message": "Dev Mode: Impersonation token generated successfully"
}
```

---

#### 3. Switch Role
```http
GET /dev/auth/switch-role?currentUsername={USER}&newRole={ROLE}&branchId={ID}
```

**Parameters:**
- `currentUsername` (required): Current username
- `newRole` (required): New role to switch to
- `branchId` (optional): Branch ID for the new role

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "dev-kitchen-branch1",
  "userId": 1234567891,
  "role": "ROLE_KITCHEN",
  "restaurantId": 1,
  "branchId": 1,
  "message": "Dev Mode: Role switch token generated successfully"
}
```

---

### Data Management Endpoints (`/dev/data/**`)

#### 1. Seed Demo Data
```http
POST /dev/data/seed
```

**Response:**
```json
{
  "message": "Dev Mode: Demo data seeded successfully. Use the credentials below to login.",
  "createdData": {
    "restaurant": {
      "id": 1,
      "name": "Dev Mode Restaurant"
    },
    "branches": [
      {"id": 1, "name": "Main Branch"},
      {"id": 2, "name": "Downtown Branch"}
    ],
    "tables": [
      {"id": 1, "name": "Table 1", "tableNumber": 1},
      {"id": 2, "name": "Table 2", "tableNumber": 2},
      ...
    ],
    "menuItems": [
      {"id": 1, "name": "Classic Burger", "priceCents": 1299},
      {"id": 2, "name": "Margherita Pizza", "priceCents": 1599},
      ...
    ],
    "users": [
      {"username": "dev-superadmin", "role": "ROLE_SUPERADMIN", "branchId": "N/A"},
      {"username": "dev-admin-branch1", "role": "ROLE_ADMIN", "branchId": 1},
      ...
    ]
  },
  "credentials": {
    "dev-superadmin": "dev123",
    "dev-admin-branch1": "dev123",
    "dev-kitchen-branch1": "dev123",
    "dev-waiter-branch1": "dev123"
  }
}
```

**Created Data:**
- 1 Restaurant (ID: 1)
- 2 Branches (ID: 1, 2)
- 5 Tables (ID: 1-5)
- 10 Menu Items (ID: 1-10)
- 4 Users (all roles)

---

#### 2. Clear Demo Data
```http
DELETE /dev/data/clear
```

**Response:**
```json
"Dev Mode: Demo data clear requested. Note: Manual cleanup may be required."
```

---

#### 3. Reset Demo Data
```http
POST /dev/data/reset
```

**Response:** Same as `/dev/data/seed`

---

### Mock Order Endpoints (`/dev/orders/**`)

#### 1. Create Mock Order
```http
POST /dev/orders/mock?status={STATUS}&tableId={ID}
```

**Parameters:**
- `status` (required): `ORDERED`, `PREPARING`, `PREPARED_WAITING`, `SERVED`, `COMPLETED`
- `tableId` (optional): Table ID (defaults to 1)

**Response:**
```json
{
  "message": "Dev Mode: Mock order created successfully",
  "order": {
    "id": 1234567890,
    "restaurantId": 1,
    "branchId": 1,
    "tableId": 1,
    "guestSessionId": "dev-session-1234567890",
    "status": "ORDERED",
    "totalCents": 2997,
    "createdAt": "2025-01-15T10:30:00",
    "updatedAt": "2025-01-15T10:30:00",
    "items": [
      {
        "menuItemId": 1,
        "qty": 2,
        "priceCents": 1299,
        "menuItemName": "Classic Burger"
      },
      ...
    ],
    "notes": "Dev Mode: Mock order"
  },
  "devToken": null
}
```

---

#### 2. Force Status Transition
```http
POST /dev/orders/transition/{orderId}?toStatus={STATUS}
```

**Parameters:**
- `orderId` (path): Order ID to transition
- `toStatus` (required): Target status (bypasses business rules)

**Response:**
```json
{
  "id": 1234567890,
  "restaurantId": 1,
  "branchId": 1,
  "tableId": 1,
  "status": "PREPARING",
  "totalCents": 2997,
  "updatedAt": "2025-01-15T10:35:00",
  ...
}
```

---

#### 3. Create Test Scenario
```http
POST /dev/orders/scenario/{scenario}
```

**Scenarios:**
- `kitchen-test`: Creates orders in ORDERED and PREPARING status
- `waiter-test`: Creates order in PREPARED_WAITING status
- `payment-test`: Creates order in SERVED status (ready for payment)

**Response:**
```json
{
  "message": "Dev Mode: Kitchen test scenario created (2 orders: ORDERED, PREPARING)",
  "order": { ... },
  "devToken": null
}
```

---

### Logging Endpoints (`/dev/logs/**`)

#### 1. Get Request Logs
```http
GET /dev/logs/requests?limit={N}
```

**Parameters:**
- `limit` (optional): Max entries (default: 100, max: 1000)

**Response:**
```json
[
  {
    "timestamp": "2025-01-15T10:30:00",
    "level": "INFO",
    "category": "REQUEST",
    "message": "POST /api/orders (Duration: 45ms)",
    "data": {
      "method": "POST",
      "path": "/api/orders",
      "requestBody": "{...}",
      "responseBody": "{...}",
      "durationMs": 45
    }
  },
  ...
]
```

---

#### 2. Get Firebase Logs
```http
GET /dev/logs/firebase?limit={N}
```

**Response:**
```json
[
  {
    "timestamp": "2025-01-15T10:30:00",
    "level": "INFO",
    "category": "FIREBASE",
    "message": "Firebase SAVE: orders/1234567890",
    "data": {
      "operation": "SAVE",
      "path": "orders/1234567890",
      "data": "{...}"
    }
  },
  ...
]
```

---

#### 3. Get Error Logs
```http
GET /dev/logs/errors?limit={N}
```

**Response:**
```json
[
  {
    "timestamp": "2025-01-15T10:30:00",
    "level": "ERROR",
    "category": "ERROR",
    "message": "Order not found with ID: 999",
    "data": {
      "error": "ResourceNotFoundException: Order not found",
      "stackTrace": "..."
    }
  },
  ...
]
```

---

#### 4. Get Auth Logs
```http
GET /dev/logs/auth?limit={N}
```

**Response:**
```json
[
  {
    "timestamp": "2025-01-15T10:30:00",
    "level": "INFO",
    "category": "AUTH",
    "message": "Auth TOKEN_GENERATED: dev-admin-branch1 (ROLE_ADMIN)",
    "data": {
      "event": "TOKEN_GENERATED",
      "username": "dev-admin-branch1",
      "role": "ROLE_ADMIN",
      "details": "..."
    }
  },
  ...
]
```

---

#### 5. Clear All Logs
```http
DELETE /dev/logs
```

**Response:**
```json
"Dev Mode: All logs cleared successfully"
```

---

## Quick Start

### Step 1: Enable Dev Mode

```bash
# Set active profile to dev
export SPRING_PROFILES_ACTIVE=dev

# Or in application.yml
spring:
  profiles:
    active: dev
```

### Step 2: Start Application

```bash
mvn spring-boot:run
# or
java -jar target/plateful-*.jar
```

### Step 3: Verify Dev Mode is Active

```bash
# Test Dev Mode endpoint (should return token)
curl http://localhost:8080/dev/auth/token?role=ADMIN&branchId=1
```

**Expected:** JSON response with JWT token (not 404)

---

## Scenario-Based Testing Guide

### Scenario 1: Quick Login as ADMIN, Create Branch, Create Tables, Verify Setup

**Objective:** Test basic authentication and branch/table setup

**Prerequisites:** Application running with `spring.profiles.active=dev`

---

#### Step 1.1: Seed Demo Data
```http
POST /dev/data/seed
```

**Expected Response:**
- Status: `200 OK`
- Body: JSON with `createdData` and `credentials`
- Firebase: Restaurant (ID: 1), Branches (ID: 1, 2), Tables (ID: 1-5), Menu Items (ID: 1-10), Users created

**Save for later:**
- Restaurant ID: `1`
- Branch ID: `1`
- Table IDs: `1`, `2`, `3`, `4`, `5`

---

#### Step 1.2: Generate ADMIN Token
```http
GET /dev/auth/token?role=ADMIN&branchId=1&restaurantId=1
```

**Expected Response:**
```json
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

**Save:** Copy the `token` value

**Firebase State:**
- User `dev-admin-branch1` created (if didn't exist)
- User has `ROLE_ADMIN`, `branchId: 1`, `restaurantId: 1`

---

#### Step 1.3: Verify Branch Exists (Optional)
```http
GET /api/branches/1
Authorization: Bearer <token_from_step_1.2>
```

**Expected Response:**
```json
{
  "id": 1,
  "name": "Main Branch",
  "restaurantId": 1,
  "adminUserId": null
}
```

---

#### Step 1.4: Verify Tables Exist (Optional)
```http
GET /api/tables?restaurantId=1
Authorization: Bearer <token_from_step_1.2>
```

**Expected Response:**
```json
[
  {
    "id": 1,
    "restaurantId": 1,
    "branchId": 1,
    "name": "Table 1",
    "tableNumber": 1,
    "seatCount": 4,
    "isActive": true
  },
  ...
]
```

**Verify:** 5 tables returned (ID: 1-5)

---

#### Step 1.5: Check Auth Logs
```http
GET /dev/logs/auth?limit=10
```

**Expected Response:**
```json
[
  {
    "timestamp": "...",
    "category": "AUTH",
    "message": "Auth TOKEN_GENERATED: dev-admin-branch1 (ROLE_ADMIN)",
    ...
  }
]
```

**Verification:**
- ✅ Token generation logged
- ✅ User creation logged (if new user)

---

**Scenario 1 Complete Checklist:**
- ✅ Demo data seeded
- ✅ ADMIN token generated
- ✅ Branch exists in Firebase
- ✅ Tables exist in Firebase
- ✅ Auth logs visible

---

### Scenario 2: Full Order Lifecycle (ORDERED → PREPARING → SERVED → COMPLETED)

**Objective:** Test complete order flow from creation to completion

**Prerequisites:** Demo data seeded (Scenario 1)

---

#### Step 2.1: Generate ADMIN Token
```http
GET /dev/auth/token?role=ADMIN&branchId=1
```

**Save:** Copy the `token` value

---

#### Step 2.2: Create Order in ORDERED Status
```http
POST /dev/orders/mock?status=ORDERED&tableId=1
```

**Expected Response:**
```json
{
  "message": "Dev Mode: Mock order created successfully",
  "order": {
    "id": 1234567890,
    "status": "ORDERED",
    "tableId": 1,
    "branchId": 1,
    "totalCents": 2997,
    "items": [...]
  }
}
```

**Save:** Order ID (e.g., `1234567890`)

**Firebase State:**
- Order created at `orders/{orderId}`
- Order created at `restaurants/1/orders/{orderId}`
- Order created at `branches/1/orders/{orderId}`
- Order status: `ORDERED`

---

#### Step 2.3: Force Transition to PREPARING
```http
POST /dev/orders/transition/1234567890?toStatus=PREPARING
```

**Replace:** `1234567890` with your order ID

**Expected Response:**
```json
{
  "id": 1234567890,
  "status": "PREPARING",
  "updatedAt": "2025-01-15T10:35:00",
  ...
}
```

**Firebase State:**
- Order status updated to `PREPARING`
- `updatedAt` timestamp updated

---

#### Step 2.4: Force Transition to PREPARED_WAITING
```http
POST /dev/orders/transition/1234567890?toStatus=PREPARED_WAITING
```

**Expected Response:**
```json
{
  "id": 1234567890,
  "status": "PREPARED_WAITING",
  ...
}
```

**Firebase State:**
- Order status: `PREPARED_WAITING`

---

#### Step 2.5: Force Transition to SERVED
```http
POST /dev/orders/transition/1234567890?toStatus=SERVED
```

**Expected Response:**
```json
{
  "id": 1234567890,
  "status": "SERVED",
  ...
}
```

**Firebase State:**
- Order status: `SERVED`

---

#### Step 2.6: Force Transition to COMPLETED
```http
POST /dev/orders/transition/1234567890?toStatus=COMPLETED
```

**Expected Response:**
```json
{
  "id": 1234567890,
  "status": "COMPLETED",
  ...
}
```

**Firebase State:**
- Order status: `COMPLETED`
- Session may be closed (depending on implementation)

---

#### Step 2.7: Verify Order Status
```http
GET /api/orders/1234567890
Authorization: Bearer <token_from_step_2.1>
```

**Expected Response:**
```json
{
  "id": 1234567890,
  "status": "COMPLETED",
  ...
}
```

---

#### Step 2.8: Check Request Logs
```http
GET /dev/logs/requests?limit=20
```

**Expected Response:**
```json
[
  {
    "message": "POST /dev/orders/mock (Duration: 23ms)",
    ...
  },
  {
    "message": "POST /dev/orders/transition/1234567890 (Duration: 15ms)",
    ...
  },
  ...
]
```

**Verification:**
- ✅ All transitions logged
- ✅ Status changes visible

---

**Scenario 2 Complete Checklist:**
- ✅ Order created in ORDERED status
- ✅ Status transitioned to PREPARING
- ✅ Status transitioned to PREPARED_WAITING
- ✅ Status transitioned to SERVED
- ✅ Status transitioned to COMPLETED
- ✅ Order verified in final state
- ✅ All operations logged

---

### Scenario 3: Kitchen Testing (Accept and Ready Orders)

**Objective:** Test kitchen workflow: view orders, accept orders, mark as ready

**Prerequisites:** Demo data seeded, orders created

---

#### Step 3.1: Generate KITCHEN Token
```http
GET /dev/auth/token?role=KITCHEN&branchId=1
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "dev-kitchen-branch1",
  "role": "ROLE_KITCHEN",
  "branchId": 1,
  ...
}
```

**Save:** Copy the `token` value

---

#### Step 3.2: Create Test Orders
```http
POST /dev/orders/scenario/kitchen-test
```

**Expected Response:**
```json
{
  "message": "Dev Mode: Kitchen test scenario created (2 orders: ORDERED, PREPARING)",
  "order": {
    "id": 1234567891,
    "status": "ORDERED",
    ...
  }
}
```

**Firebase State:**
- 2 orders created:
  - Order 1: `ORDERED` status
  - Order 2: `PREPARING` status

**Save:** Order IDs (check Firebase or create individually)

---

#### Step 3.3: View Active Orders (Kitchen)
```http
GET /api/kitchen/orders
Authorization: Bearer <token_from_step_3.1>
```

**Expected Response:**
```json
[
  {
    "id": 1234567891,
    "status": "ORDERED",
    "tableId": 1,
    "items": [...],
    ...
  },
  {
    "id": 1234567892,
    "status": "PREPARING",
    "tableId": 2,
    "items": [...],
    ...
  }
]
```

**Verify:** Orders with status `ORDERED`, `PREPARING`, or `PREPARED_WAITING` are returned

---

#### Step 3.4: Accept Order (Transition ORDERED → PREPARING)
```http
POST /dev/orders/transition/1234567891?toStatus=PREPARING
```

**Replace:** `1234567891` with your ORDERED order ID

**Expected Response:**
```json
{
  "id": 1234567891,
  "status": "PREPARING",
  ...
}
```

**Firebase State:**
- Order status: `PREPARING`

---

#### Step 3.5: Mark Order as Ready (Transition PREPARING → PREPARED_WAITING)
```http
POST /dev/orders/transition/1234567891?toStatus=PREPARED_WAITING
```

**Expected Response:**
```json
{
  "id": 1234567891,
  "status": "PREPARED_WAITING",
  ...
}
```

**Firebase State:**
- Order status: `PREPARED_WAITING`
- Order visible to waiter endpoints

---

#### Step 3.6: Verify Kitchen Can See Ready Orders
```http
GET /api/kitchen/orders
Authorization: Bearer <token_from_step_3.1>
```

**Expected Response:**
- Order with `PREPARED_WAITING` status included

---

**Scenario 3 Complete Checklist:**
- ✅ KITCHEN token generated
- ✅ Test orders created (ORDERED, PREPARING)
- ✅ Kitchen can view active orders
- ✅ Order accepted (ORDERED → PREPARING)
- ✅ Order marked ready (PREPARING → PREPARED_WAITING)
- ✅ Ready orders visible to kitchen

---

### Scenario 4: Waiter Testing (Serve Orders, Make Payments)

**Objective:** Test waiter workflow: view ready orders, serve orders, process payments

**Prerequisites:** Orders in PREPARED_WAITING status (from Scenario 3)

---

#### Step 4.1: Generate WAITER Token
```http
GET /dev/auth/token?role=WAITER&branchId=1
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "dev-waiter-branch1",
  "role": "ROLE_WAITER",
  "branchId": 1,
  ...
}
```

**Save:** Copy the `token` value

---

#### Step 4.2: Create Order Ready for Service
```http
POST /dev/orders/scenario/waiter-test
```

**Expected Response:**
```json
{
  "message": "Dev Mode: Waiter test scenario created (order in PREPARED_WAITING status)",
  "order": {
    "id": 1234567893,
    "status": "PREPARED_WAITING",
    ...
  }
}
```

**Save:** Order ID (e.g., `1234567893`)

**Firebase State:**
- Order created in `PREPARED_WAITING` status

---

#### Step 4.3: View Ready Orders (Waiter)
```http
GET /api/waiter/orders
Authorization: Bearer <token_from_step_4.1>
```

**Expected Response:**
```json
[
  {
    "id": 1234567893,
    "status": "PREPARED_WAITING",
    "tableId": 1,
    "items": [...],
    ...
  }
]
```

**Verify:** Orders with `PREPARED_WAITING` status are returned

---

#### Step 4.4: Serve Order (Transition PREPARED_WAITING → SERVED)
```http
POST /dev/orders/transition/1234567893?toStatus=SERVED
```

**Expected Response:**
```json
{
  "id": 1234567893,
  "status": "SERVED",
  ...
}
```

**Firebase State:**
- Order status: `SERVED`
- Order ready for payment

---

#### Step 4.5: Create Order Ready for Payment
```http
POST /dev/orders/scenario/payment-test
```

**Expected Response:**
```json
{
  "message": "Dev Mode: Payment test scenario created (order in SERVED status, ready for payment)",
  "order": {
    "id": 1234567894,
    "status": "SERVED",
    "totalCents": 2997,
    ...
  }
}
```

**Save:** Order ID (e.g., `1234567894`)

---

#### Step 4.6: Process Payment
```http
POST /api/payments
Authorization: Bearer <token_from_step_4.1>
Content-Type: application/json

{
  "orderId": 1234567894,
  "amountCents": 2997,
  "paymentMethod": "CARD",
  "transactionId": "TXN_DEV_12345",
  "notes": "Dev Mode payment"
}
```

**Expected Response:**
```json
{
  "paymentId": 1234567895,
  "orderId": 1234567894,
  "amountCents": 2997,
  "paymentMethod": "CARD",
  "transactionId": "TXN_DEV_12345",
  "status": "SUCCESS",
  "paymentDate": "2025-01-15T10:45:00",
  "notes": "Dev Mode payment"
}
```

**Firebase State:**
- Order status automatically updated to `COMPLETED` (if payment service updates it)
- Payment record created (if payment service persists it)

---

#### Step 4.7: Verify Order Completed
```http
GET /api/orders/1234567894
Authorization: Bearer <token_from_step_4.1>
```

**Expected Response:**
```json
{
  "id": 1234567894,
  "status": "COMPLETED",
  ...
}
```

---

**Scenario 4 Complete Checklist:**
- ✅ WAITER token generated
- ✅ Order created in PREPARED_WAITING status
- ✅ Waiter can view ready orders
- ✅ Order served (PREPARED_WAITING → SERVED)
- ✅ Payment processed
- ✅ Order completed

---

### Scenario 5: Demo Data Reset and Cleanup

**Objective:** Test data cleanup and reset functionality

**Prerequisites:** Any previous scenarios executed

---

#### Step 5.1: View Current Logs (Before Reset)
```http
GET /dev/logs/requests?limit=10
GET /dev/logs/auth?limit=10
```

**Save:** Note the number of log entries

---

#### Step 5.2: Clear All Logs
```http
DELETE /dev/logs
```

**Expected Response:**
```json
"Dev Mode: All logs cleared successfully"
```

**Verification:**
```http
GET /dev/logs/requests?limit=10
```

**Expected:** Empty array `[]`

---

#### Step 5.3: Reset Demo Data
```http
POST /dev/data/reset
```

**Expected Response:**
```json
{
  "message": "Dev Mode: Demo data seeded successfully...",
  "createdData": {
    "restaurant": {...},
    "branches": [...],
    "tables": [...],
    "menuItems": [...],
    "users": [...]
  },
  "credentials": {...}
}
```

**Firebase State:**
- All demo data recreated:
  - Restaurant (ID: 1)
  - Branches (ID: 1, 2)
  - Tables (ID: 1-5)
  - Menu Items (ID: 1-10)
  - Users (dev-superadmin, dev-admin-branch1, dev-kitchen-branch1, dev-waiter-branch1)

**Note:** Existing data (orders, sessions) may remain - manual cleanup may be required

---

#### Step 5.4: Verify Reset Data
```http
GET /dev/auth/token?role=ADMIN&branchId=1
```

**Expected:** Token generated successfully (user exists)

```http
GET /api/tables?restaurantId=1
Authorization: Bearer <token>
```

**Expected:** 5 tables returned

---

#### Step 5.5: Clear Demo Data (Optional)
```http
DELETE /dev/data/clear
```

**Expected Response:**
```json
"Dev Mode: Demo data clear requested. Note: Manual cleanup may be required."
```

**Note:** This is a placeholder - actual cleanup may require Firebase console access

---

**Scenario 5 Complete Checklist:**
- ✅ Logs cleared
- ✅ Demo data reset
- ✅ Reset data verified
- ✅ All endpoints functional after reset

---

## Debugging & Troubleshooting

### How to Check Logs

#### 1. Request Logs
```bash
# View recent API requests
curl http://localhost:8080/dev/logs/requests?limit=50

# Check in Postman
GET http://localhost:8080/dev/logs/requests?limit=50
```

**What to Look For:**
- Duration times (performance issues)
- Request/response bodies (data issues)
- Error patterns

---

#### 2. Firebase Logs
```bash
# View Firebase operations
curl http://localhost:8080/dev/logs/firebase?limit=50
```

**What to Look For:**
- Save/read operations
- Path patterns (verify correct paths)
- Data structures

---

#### 3. Error Logs
```bash
# View errors
curl http://localhost:8080/dev/logs/errors?limit=50
```

**What to Look For:**
- Exception messages
- Stack traces
- Error frequency

---

#### 4. Auth Logs
```bash
# View authentication events
curl http://localhost:8080/dev/logs/auth?limit=50
```

**What to Look For:**
- Token generation events
- User creation events
- Role switches

---

### How to View Firebase Demo Data

#### Option 1: Firebase Console
1. Open Firebase Console: https://console.firebase.google.com/
2. Navigate to your project
3. Go to **Realtime Database**
4. View data structure:
   ```
   /restaurants
     /1
   /branches
     /1
     /2
   /tables
     /1
     /2
     ...
   /orders
     /1234567890
     ...
   /users
     /dev-superadmin
     /dev-admin-branch1
     ...
   /menuItems
     /1
     /2
     ...
   ```

---

#### Option 2: Using API Endpoints
```bash
# Get restaurant
GET /api/restaurants/1
Authorization: Bearer <token>

# Get branches
GET /api/branches
Authorization: Bearer <token>

# Get tables
GET /api/tables?restaurantId=1
Authorization: Bearer <token>

# Get menu items
GET /api/menu?restaurantId=1
Authorization: Bearer <token>

# Get orders
GET /api/orders/1234567890
Authorization: Bearer <token>
```

---

### How to Reset Data If Scenario Fails

#### Method 1: Reset Demo Data
```bash
# Reset all demo data (restaurant, branches, tables, menu items, users)
POST /dev/data/reset
```

**Note:** Orders and sessions may persist - check Firebase console

---

#### Method 2: Clear Logs
```bash
# Clear all logs (if logs are causing issues)
DELETE /dev/logs
```

---

#### Method 3: Manual Firebase Cleanup
1. Open Firebase Console
2. Navigate to Realtime Database
3. Delete nodes manually:
   - `/orders/{orderId}`
   - `/restaurants/1/orders/{orderId}`
   - `/branches/1/orders/{orderId}`
   - `/tableSessions/{sessionId}`

---

#### Method 4: Restart Application
```bash
# Stop application
Ctrl+C

# Clear application logs (if any)
rm -rf logs/

# Restart with fresh state
mvn spring-boot:run
```

---

### Common Issues & Solutions

#### Issue 1: Dev Mode Endpoints Return 404
**Symptoms:** `GET /dev/auth/token` returns 404

**Solution:**
```bash
# Check active profile
echo $SPRING_PROFILES_ACTIVE

# Set dev profile
export SPRING_PROFILES_ACTIVE=dev

# Restart application
mvn spring-boot:run
```

---

#### Issue 2: Token Generation Fails
**Symptoms:** `GET /dev/auth/token` returns error

**Solution:**
1. Check Firebase connection
2. Verify user repository is accessible
3. Check logs: `GET /dev/logs/errors`
4. Seed demo data first: `POST /dev/data/seed`

---

#### Issue 3: Mock Order Creation Fails
**Symptoms:** `POST /dev/orders/mock` returns error

**Solution:**
1. Ensure demo data is seeded: `POST /dev/data/seed`
2. Verify menu items exist: `GET /api/menu?restaurantId=1`
3. Check table exists: `GET /api/tables?restaurantId=1`
4. Review error logs: `GET /dev/logs/errors`

---

#### Issue 4: Status Transition Fails
**Symptoms:** `POST /dev/orders/transition/{id}` doesn't work

**Solution:**
1. Verify order exists: `GET /api/orders/{id}`
2. Check order ID is correct
3. Verify status format (uppercase): `PREPARING` not `preparing`
4. Review Firebase logs: `GET /dev/logs/firebase`

---

## Module Interactions

### Authentication Flow

```
User Request → DevAuthController → DevAuthService → JwtService → Token Response
                                     ↓
                              UserRepositoryPort → Firebase → User Entity
```

**Data Flow:**
1. Controller receives request (`/dev/auth/token?role=ADMIN`)
2. Service generates/retrieves user
3. JWT service creates token with role/branch context
4. Response includes token and user details

---

### Data Seeding Flow

```
User Request → DevDataController → DevDataSeederService → Multiple Repositories → Firebase
                                      ↓
                           RestaurantRepository
                           BranchRepositoryPort
                           TableRepositoryPort
                           MenuItemRepositoryPort
                           UserRepositoryPort
```

**Data Flow:**
1. Controller receives seed request
2. Service creates restaurant, branches, tables, menu items, users
3. Each repository saves to Firebase
4. Response includes created data and credentials

---

### Mock Order Flow

```
User Request → DevOrdersController → DevOrderMockService → OrderRepositoryPort → Firebase
                                         ↓
                                  MenuItemRepositoryPort → Select Items
                                  TableRepositoryPort → Validate Table
```

**Data Flow:**
1. Controller receives mock order request
2. Service validates table and menu items
3. Service creates order with random items
4. Repository saves order to multiple Firebase paths:
   - `/orders/{id}`
   - `/restaurants/{id}/orders/{id}`
   - `/branches/{id}/orders/{id}`
5. Response includes order details

---

### Logging Flow

```
API Request → Interceptor/Aspect → DevLoggingService → In-Memory Queue → Log Response
                                              ↓
                                       ConcurrentLinkedQueue (thread-safe)
```

**Data Flow:**
1. Service receives log entry
2. Entry added to thread-safe queue
3. Queue maintains max size (1000 entries)
4. Old entries removed automatically
5. Logs retrieved via controller

---

### Status Transition Flow

```
User Request → DevOrdersController → DevOrderMockService → OrderRepositoryPort → Firebase
                                         ↓
                                  OrderRepositoryPort.findById()
                                  Order.setStatus()
                                  OrderRepositoryPort.save()
```

**Data Flow:**
1. Controller receives transition request
2. Service finds order by ID
3. Service updates status (bypasses validation)
4. Repository saves to Firebase
5. Response includes updated order

---

## Testing Checklist

### Pre-Testing Setup
- [ ] Application running with `spring.profiles.active=dev`
- [ ] Firebase configured and accessible
- [ ] Postman or curl available

### Authentication Testing
- [ ] Token generation for SUPERADMIN
- [ ] Token generation for ADMIN
- [ ] Token generation for KITCHEN
- [ ] Token generation for WAITER
- [ ] User impersonation works
- [ ] Role switching works

### Data Seeding Testing
- [ ] Demo data seeded successfully
- [ ] Restaurant created (ID: 1)
- [ ] Branches created (ID: 1, 2)
- [ ] Tables created (ID: 1-5)
- [ ] Menu items created (ID: 1-10)
- [ ] Users created (all roles)
- [ ] Credentials returned correctly

### Mock Order Testing
- [ ] Mock order created in ORDERED status
- [ ] Mock order created in PREPARING status
- [ ] Mock order created in SERVED status
- [ ] Status transitions work (force)
- [ ] Test scenarios work (kitchen-test, waiter-test, payment-test)

### Logging Testing
- [ ] Request logs captured
- [ ] Firebase logs captured
- [ ] Error logs captured
- [ ] Auth logs captured
- [ ] Logs can be cleared
- [ ] Log limit works

### Integration Testing
- [ ] Generated tokens work with regular API endpoints
- [ ] Seeded data visible in regular API endpoints
- [ ] Mock orders visible in kitchen/waiter endpoints
- [ ] Status transitions reflect in order queries

---

## Quick Reference

### All Dev Mode Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/dev/auth/token` | Generate instant JWT token |
| GET | `/dev/auth/impersonate` | Impersonate existing user |
| GET | `/dev/auth/switch-role` | Switch role for user |
| POST | `/dev/data/seed` | Seed demo data |
| DELETE | `/dev/data/clear` | Clear demo data |
| POST | `/dev/data/reset` | Reset demo data |
| POST | `/dev/orders/mock` | Create mock order |
| POST | `/dev/orders/transition/{id}` | Force status transition |
| POST | `/dev/orders/scenario/{name}` | Create test scenario |
| GET | `/dev/logs/requests` | Get request logs |
| GET | `/dev/logs/firebase` | Get Firebase logs |
| GET | `/dev/logs/errors` | Get error logs |
| GET | `/dev/logs/auth` | Get auth logs |
| DELETE | `/dev/logs` | Clear all logs |

---

### Default Demo Data IDs

| Entity | ID Range | Count |
|--------|----------|-------|
| Restaurant | 1 | 1 |
| Branches | 1-2 | 2 |
| Tables | 1-5 | 5 |
| Menu Items | 1-10 | 10 |
| Users | Auto-generated | 4 |

---

### Default Credentials

| Username | Password | Role | Branch ID |
|----------|----------|------|-----------|
| `dev-superadmin` | `dev123` | ROLE_SUPERADMIN | N/A |
| `dev-admin-branch1` | `dev123` | ROLE_ADMIN | 1 |
| `dev-kitchen-branch1` | `dev123` | ROLE_KITCHEN | 1 |
| `dev-waiter-branch1` | `dev123` | ROLE_WAITER | 1 |

---

**✅ Guide Complete**

This guide provides comprehensive, step-by-step instructions for testing all Dev Mode features. Follow each scenario sequentially to ensure complete coverage of all functionality.


