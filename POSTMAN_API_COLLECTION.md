# 📮 Complete Postman API Collection for Plateful

This document contains all API endpoints with request/response examples ready for Postman testing.

## 🔐 Base Configuration

**Base URL:** `http://localhost:8080` (or your server URL)

**Authentication:** JWT Bearer Token (for protected endpoints)
```
Header: Authorization: Bearer <token>
```

---

## 1️⃣ AUTHENTICATION APIs

### 🔑 POST /api/auth/register
**Description:** Register a new SUPERADMIN or ADMIN user  
**Auth Required:** ❌ No  
**Request Body:**
```json
{
  "username": "superadmin",
  "email": "superadmin@example.com",
  "password": "password123",
  "role": "SUPERADMIN"
}
```
**Response (201 Created):**
```json
{
  "id": 1234567890,
  "username": "superadmin",
  "email": "superadmin@example.com",
  "role": "SUPERADMIN",
  "restaurantId": 1,
  "branchId": null
}
```

---

### 🔑 POST /api/auth/login
**Description:** Login and receive JWT token  
**Auth Required:** ❌ No  
**Request Body:**
```json
{
  "email": "superadmin@example.com",
  "password": "password123"
}
```
**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "superadmin",
  "email": "superadmin@example.com",
  "role": "SUPERADMIN",
  "restaurantId": 1,
  "branchId": null,
  "restaurantName": "My Restaurant"
}
```

**⚠️ Save the `token` for use in Authorization header for subsequent requests!**

---

### 🔑 POST /api/auth/logout
**Description:** Logout and blacklist current token  
**Auth Required:** ✅ Yes (Bearer Token)  
**Headers:**
```
Authorization: Bearer <your_token_here>
```
**Response (204 No Content):** Empty body

---

## 2️⃣ RESTAURANT APIs

### 🏢 POST /api/restaurants
**Description:** Create a new restaurant  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Request Body:**
```json
{
  "name": "Pizza Palace",
  "ownerSuperAdminId": 1234567890,
  "timezone": "America/New_York",
  "currency": "USD",
  "settingsJson": "{}"
}
```
**Response (201 Created):**
```json
{
  "id": 1,
  "name": "Pizza Palace",
  "timezone": "America/New_York",
  "currency": "USD",
  "settingsJson": "{}"
}
```

---

### 🏢 GET /api/restaurants/{id}
**Description:** Get restaurant by ID  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
{
  "id": 1,
  "name": "Pizza Palace",
  "timezone": "America/New_York",
  "currency": "USD",
  "settingsJson": "{}"
}
```

---

### 🏢 GET /api/restaurants
**Description:** List all restaurants  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "Pizza Palace",
    "timezone": "America/New_York",
    "currency": "USD",
    "settingsJson": "{}"
  }
]
```

---

### 🏢 PUT /api/restaurants/{id}
**Description:** Update restaurant  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Request Body:**
```json
{
  "name": "Updated Pizza Palace",
  "timezone": "America/Chicago",
  "currency": "USD",
  "settingsJson": "{\"theme\":\"dark\"}"
}
```
**Response (200 OK):** Same as GET response

---

### 🏢 DELETE /api/restaurants/{id}
**Description:** Delete restaurant  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Response (204 No Content):** Empty body

---

## 3️⃣ BRANCH APIs

### 🏪 POST /api/restaurants/{restaurantId}/branches
**Description:** Create a new branch  
**Auth Required:** ✅ Yes (SUPERADMIN only)
**Request Body:**
```json
{
  "name": "Downtown Branch",
  "adminUserId": 1234567891
}
```
**Response (201 Created):**
```json
{
  "id": 1,
  "name": "Downtown Branch",
  "restaurantId": 1,
  "adminUserId": 1234567891
}
```

---

### 🏪 GET /api/branches/{branchId}
**Description:** Get branch by ID  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
{
  "id": 1,
  "name": "Downtown Branch",
  "restaurantId": 1,
  "adminUserId": 1234567891
}
```

---

### 🏪 GET /api/restaurants/{restaurantId}/branches
**Description:** List all branches for a restaurant  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "Downtown Branch",
    "restaurantId": 1,
    "adminUserId": 1234567891
  }
]
```

---

### 🏪 PUT /api/branches/{branchId}
**Description:** Update branch  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Request Body:**
```json
{
  "name": "Updated Downtown Branch",
  "adminUserId": 1234567892
}
```
**Response (200 OK):** Same as GET response

---

### 🏪 DELETE /api/branches/{branchId}
**Description:** Delete branch  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Response (204 No Content):** Empty body

---

### 🏪 POST /api/branches/{branchId}/assign-admin
**Description:** Assign admin to branch  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Request Body:**
```json
{
  "adminUserId": 1234567891
}
```
**Response (200 OK):** Branch DTO with updated adminUserId

---

## 4️⃣ USER APIs

### 👤 POST /api/users
**Description:** Create a new user  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Request Body (for ADMIN/SUPERADMIN role):**
```json
{
  "username": "admin1",
  "email": "admin1@example.com",
  "password": "password123",
  "role": "ROLE_ADMIN",
  "restaurantId": 1,
  "branchId": 1
}
```
**Request Body (for WAITER/KITCHEN role - no password):**
```json
{
  "username": "waiter1",
  "email": "waiter1@example.com",
  "role": "ROLE_WAITER",
  "restaurantId": 1,
  "branchId": 1
}
```
**Response (200 OK):**
```json
{
  "id": 1234567893,
  "username": "waiter1",
  "email": "waiter1@example.com",
  "role": "WAITER",
  "restaurantId": 1,
  "branchId": 1
}
```

---

### 👤 GET /api/users/{username}
**Description:** Get user by username  
**Auth Required:** ✅ Yes  
**Response (200 OK):**
```json
{
  "id": 1234567893,
  "username": "waiter1",
  "email": "waiter1@example.com",
  "role": "WAITER",
  "restaurantId": 1,
  "branchId": 1
}
```

---

### 👤 GET /api/users
**Description:** List all users (filtered by role)  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (200 OK):**
```json
[
  {
    "id": 1234567890,
    "username": "superadmin",
    "email": "superadmin@example.com",
    "role": "SUPERADMIN",
    "restaurantId": 1,
    "branchId": null
  },
  {
    "id": 1234567893,
    "username": "waiter1",
    "email": "waiter1@example.com",
    "role": "WAITER",
    "restaurantId": 1,
    "branchId": 1
  }
]
```

---

### 👤 PATCH /api/users/{username}
**Description:** Update user  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Request Body:**
```json
{
  "password": "newpassword123",
  "role": "ROLE_ADMIN",
  "branchId": 2
}
```
**Response (200 OK):** Updated UserDTO

---

### 👤 DELETE /api/users/{username}
**Description:** Delete user  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (204 No Content):** Empty body

---

### 👤 GET /api/users/me
**Description:** Get current authenticated user  
**Auth Required:** ✅ Yes  
**Response (200 OK):**
```json
{
  "id": 1234567890,
  "username": "superadmin",
  "email": "superadmin@example.com",
  "role": "SUPERADMIN",
  "restaurantId": 1,
  "branchId": null
}
```

---

### 👤 PUT /api/users/me
**Description:** Update current user profile  
**Auth Required:** ✅ Yes  
**Request Body:**
```json
{
  "password": "newpassword123"
}
```
**Response (200 OK):** Updated UserDTO

---

### 👤 GET /api/users/branches/{branchId}/waiters
**Description:** List waiters by branch  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (200 OK):**
```json
[
  {
    "id": 1234567893,
    "username": "waiter1",
    "email": "waiter1@example.com",
    "role": "WAITER",
    "restaurantId": 1,
    "branchId": 1
  }
]
```

---

## 5️⃣ MENU APIs

### 📋 GET /api/menu?restId={restaurantId}
**Description:** Get available menu items for a restaurant (public)  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "restaurantId": 1,
    "name": "Margherita Pizza",
    "description": "Classic tomato and mozzarella",
    "priceCents": 1299,
    "category": "Pizza",
    "isAvailable": true
  }
]
```

---

### 📋 GET /api/menu/{menuItemId}
**Description:** Get menu item by ID (public)  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
{
  "id": 1,
  "restaurantId": 1,
  "name": "Margherita Pizza",
  "description": "Classic tomato and mozzarella",
  "priceCents": 1299,
  "category": "Pizza",
  "isAvailable": true
}
```

---

### 📋 GET /api/menu/admin/all?restId={restaurantId}
**Description:** Get all menu items including unavailable (admin)  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (200 OK):** Same as public menu, but includes unavailable items

---

### 📋 POST /api/menu
**Description:** Create menu item  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Request Body:**
```json
{
  "restaurantId": 1,
  "name": "Pepperoni Pizza",
  "description": "Pepperoni and cheese",
  "priceCents": 1499,
  "category": "Pizza",
  "isAvailable": true
}
```
**Response (201 Created):**
```json
{
  "id": 2,
  "restaurantId": 1,
  "name": "Pepperoni Pizza",
  "description": "Pepperoni and cheese",
  "priceCents": 1499,
  "category": "Pizza",
  "isAvailable": true
}
```

---

### 📋 PUT /api/menu/{menuItemId}
**Description:** Update menu item  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Request Body:**
```json
{
  "name": "Updated Pepperoni Pizza",
  "description": "Updated description",
  "priceCents": 1599,
  "category": "Pizza",
  "isAvailable": false
}
```
**Response (200 OK):** Updated MenuItemDTO

---

### 📋 DELETE /api/menu/{menuItemId}
**Description:** Delete (mark as unavailable) menu item  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (204 No Content):** Empty body

---

## 6️⃣ TABLE APIs

### 🪑 GET /api/tables?restId={restaurantId}
**Description:** List tables for a restaurant (public)  
**Auth Required:** ❌ No  
**Response (200 OK):**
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
  }
]
```

---

### 🪑 GET /api/tables/{tableId}
**Description:** Get table by ID (public)  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
{
  "id": 1,
  "restaurantId": 1,
  "branchId": 1,
  "name": "Table 1",
  "tableNumber": 1,
  "seatCount": 4,
  "isActive": true
}
```

---

### 🪑 POST /api/tables
**Description:** Create table  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Request Body:**
```json
{
  "restaurantId": 1,
  "branchId": 1,
  "name": "Table 5",
  "tableNumber": 5,
  "seatCount": 6,
  "isActive": true
}
```
**Response (201 Created):** TableDTO

---

### 🪑 PUT /api/tables/{tableId}
**Description:** Update table  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Request Body:**
```json
{
  "name": "Updated Table 5",
  "seatCount": 8,
  "isActive": false
}
```
**Response (200 OK):** Updated TableDTO

---

### 🪑 DELETE /api/tables/{tableId}
**Description:** Delete table  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (204 No Content):** Empty body

---

## 7️⃣ SESSION APIs

### 🎫 POST /api/tables/{tableId}/session/start
**Description:** Start a new table session  
**Auth Required:** ❌ No  
**Request Body:**
```json
{
  "branchId": 1,
  "tableId": 1
}
```
**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "branchId": 1,
  "tableId": 1,
  "restaurantId": 1,
  "active": true
}
```

---

### 🎫 GET /api/tables/{tableId}/session/status
**Description:** Get current session status for a table  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
{
  "sessionId": "550e8400-e29b-41d4-a716-446655440000",
  "active": true,
  "tableId": 1,
  "branchId": 1,
  "restaurantId": 1
}
```

---

### 🎫 POST /api/tables/{tableId}/session/end
**Description:** End a table session  
**Auth Required:** ❌ No  
**Request Body:**
```json
{
  "sessionId": "550e8400-e29b-41d4-a716-446655440000"
}
```
**Response (200 OK):** Session ended confirmation

---

## 8️⃣ ORDER APIs

### 🍽️ POST /api/orders
**Description:** Create a new order  
**Auth Required:** ❌ No  
**Request Body:**
```json
{
  "restaurantId": 1,
  "tableId": 1,
  "branchId": 1,
  "guestSessionId": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "customer123",
  "items": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "specialInstructions": "Extra cheese"
    },
    {
      "menuItemId": 2,
      "quantity": 1
    }
  ],
  "notes": "Please make it spicy"
}
```
**Response (201 Created):**
```json
{
  "id": 1,
  "restaurantId": 1,
  "tableId": 1,
  "tableName": "Table 1",
  "branchId": 1,
  "status": "ORDERED",
  "items": [
    {
      "menuItemId": 1,
      "menuItemName": "Margherita Pizza",
      "quantity": 2,
      "priceCents": 1299,
      "specialInstructions": "Extra cheese"
    }
  ],
  "totalCents": 4097,
  "guestSessionId": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "customer123",
  "notes": "Please make it spicy",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

---

### 🍽️ GET /api/orders/{orderId}
**Description:** Get order by ID  
**Auth Required:** ❌ No (or guestSessionId query param)  
**Query Params:** `?guestSessionId={sessionId}` (optional)  
**Response (200 OK):** OrderResponseDTO (same as POST response)

---

### 🍽️ PUT /api/orders/{orderId}
**Description:** Update order (customers can only update ORDERED status)  
**Auth Required:** ❌ No  
**Request Body:** Same as POST /api/orders  
**Response (200 OK):** Updated OrderResponseDTO

---

### 🍽️ PATCH /api/orders/{orderId}/status
**Description:** Update order status (admin only)  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Request Body:**
```json
{
  "status": "PREPARING"
}
```
**Status Values:** `ORDERED`, `PREPARING`, `PREPARED_WAITING`, `SERVED`, `COMPLETED`, `CANCELLED`  
**Response (200 OK):** Updated OrderResponseDTO

---

### 🍽️ GET /api/orders/session/{sessionId}
**Description:** Get all orders for a session  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "restaurantId": 1,
    "tableId": 1,
    "status": "ORDERED",
    ...
  }
]
```

---

### 🍽️ GET /api/orders/list?sessionId={sessionId}
**Description:** Get orders by session (query param version)  
**Auth Required:** ❌ No  
**Response (200 OK):** Same as above

---

### 🍽️ GET /api/orders/{orderId}/logs
**Description:** Get order history/audit trail  
**Auth Required:** ❌ No  
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "orderId": 1,
    "changedBy": "system",
    "previousStatus": "ORDERED",
    "newStatus": "PREPARING",
    "changedAt": "2024-01-15T10:35:00Z"
  }
]
```

---

### 🍽️ POST /api/orders/{orderId}/cancel
**Description:** Cancel an order  
**Auth Required:** ❌ No  
**Request Body:**
```json
{
  "customerId": "customer123",
  "guestSessionId": "550e8400-e29b-41d4-a716-446655440000"
}
```
**Response (200 OK):** Updated OrderResponseDTO with status CANCELLED

---

## 9️⃣ KITCHEN APIs

### 👨‍🍳 GET /api/kitchen/orders
**Description:** Get active kitchen orders  
**Auth Required:** ✅ Yes (KITCHEN/ADMIN/SUPERADMIN)  
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "restaurantId": 1,
    "tableId": 1,
    "status": "ORDERED",
    "items": [...],
    ...
  }
]
```

---

### 👨‍🍳 POST /api/kitchen/orders/{orderId}/accept
**Description:** Accept order (change status to PREPARING)  
**Auth Required:** ✅ Yes (KITCHEN/ADMIN/SUPERADMIN)  
**Response (200 OK):** Updated OrderResponseDTO with status PREPARING

---

### 👨‍🍳 POST /api/kitchen/orders/{orderId}/ready
**Description:** Mark order as ready (change status to PREPARED_WAITING)  
**Auth Required:** ✅ Yes (KITCHEN/ADMIN/SUPERADMIN)  
**Response (200 OK):** Updated OrderResponseDTO with status PREPARED_WAITING

---

## 🔟 WAITER APIs

### 🧑‍🍳 GET /api/waiter/orders
**Description:** List branch orders  
**Auth Required:** ✅ Yes (WAITER/ADMIN/SUPERADMIN)  
**Response (200 OK):** List of OrderResponseDTO

---

### 🧑‍🍳 POST /api/waiter/orders/{orderId}/serve
**Description:** Mark order as served (change status to SERVED)  
**Auth Required:** ✅ Yes (WAITER/ADMIN/SUPERADMIN)  
**Response (200 OK):** Updated OrderResponseDTO with status SERVED

---

## 1️⃣1️⃣ PAYMENT APIs

### 💳 POST /api/payments
**Description:** Process payment for an order  
**Auth Required:** ✅ Yes (WAITER/ADMIN/SUPERADMIN)  
**Request Body:**
```json
{
  "orderId": 1,
  "paymentMethod": "CASH",
  "amountPaidCents": 4097,
  "transactionId": "TXN123456",
  "notes": "Customer paid in full"
}
```
**Payment Methods:** `CASH`, `CARD`, `MOBILE_PAYMENT`, `OTHER`  
**Response (201 Created):**
```json
{
  "orderId": 1,
  "paymentMethod": "CASH",
  "amountPaidCents": 4097,
  "transactionId": "TXN123456",
  "paidAt": "2024-01-15T11:00:00Z"
}
```

---

## 1️⃣2️⃣ ADMIN DASHBOARD APIs

### 📊 GET /api/admin/dashboard/branch
**Description:** Get admin branch data  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (200 OK):**
```json
{
  "branchId": 1,
  "name": "Downtown Branch",
  "restaurantId": 1,
  "adminUserId": 1234567891
}
```

---

### 📊 GET /api/admin/dashboard/tables
**Description:** Get admin tables  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (200 OK):** List of TableSummaryDTO

---

### 📊 GET /api/admin/dashboard/waiters
**Description:** Get admin waiters  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (200 OK):** List of WaiterSummaryDTO

---

### 📊 GET /api/admin/dashboard/menu
**Description:** Get admin menu  
**Auth Required:** ✅ Yes (ADMIN/SUPERADMIN)  
**Response (200 OK):** List of MenuItemSummaryDTO

---

## 1️⃣3️⃣ SUPERADMIN APIs

### 👑 GET /api/superadmin/dashboard/branches
**Description:** List all branches (superadmin)  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Response (200 OK):** List of branch summaries

---

### 👑 GET /api/superadmin/dashboard/restaurants
**Description:** List all restaurants (superadmin)  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Response (200 OK):** List of restaurant summaries

---

### 👑 GET /api/superadmin/dashboard/users
**Description:** List all users (superadmin)  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Response (200 OK):** List of admin summaries

---

### 👑 POST /api/superadmin/users
**Description:** Create user (superadmin)  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Request Body:** Similar to POST /api/users  
**Response (201 Created):** SuperAdminUserResponse

---

### 👑 PUT /api/superadmin/users/{username}
**Description:** Update user (superadmin)  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Response (200 OK):** Updated user

---

### 👑 DELETE /api/superadmin/users/{username}
**Description:** Delete user (superadmin)  
**Auth Required:** ✅ Yes (SUPERADMIN only)  
**Response (204 No Content):** Empty body

---

## 📝 Postman Collection Setup

### Environment Variables
Create a Postman environment with these variables:

```
base_url: http://localhost:8080
token: (leave empty, will be set after login)
restaurant_id: 1
branch_id: 1
table_id: 1
menu_item_id: 1
order_id: 1
session_id: (will be set after creating session)
```

### Test Scripts

**For Login Request (POST /api/auth/login):**
```javascript
if (pm.response.code === 200) {
    const response = pm.response.json();
    pm.environment.set("token", response.token);
    pm.environment.set("restaurant_id", response.restaurantId);
    pm.environment.set("branch_id", response.branchId || 1);
}
```

**For Create Order Request (POST /api/orders):**
```javascript
if (pm.response.code === 201) {
    const response = pm.response.json();
    pm.environment.set("order_id", response.id);
    pm.environment.set("session_id", response.guestSessionId);
}
```

---

## 🔄 Complete Test Flow

1. **Register** → `POST /api/auth/register`
2. **Login** → `POST /api/auth/login` (save token)
3. **Create Restaurant** → `POST /api/restaurants` (SUPERADMIN)
4. **Create Branch** → `POST /api/restaurants/{id}/branches` (SUPERADMIN)
5. **Create User (ADMIN)** → `POST /api/users` (SUPERADMIN)
6. **Create User (WAITER)** → `POST /api/users` (ADMIN/SUPERADMIN)
7. **Create Menu Item** → `POST /api/menu` (ADMIN/SUPERADMIN)
8. **Create Table** → `POST /api/tables` (ADMIN/SUPERADMIN)
9. **Start Session** → `POST /api/tables/{id}/session/start`
10. **Create Order** → `POST /api/orders`
11. **Kitchen Accept** → `POST /api/kitchen/orders/{id}/accept`
12. **Kitchen Ready** → `POST /api/kitchen/orders/{id}/ready`
13. **Waiter Serve** → `POST /api/waiter/orders/{id}/serve`
14. **Process Payment** → `POST /api/payments`
15. **End Session** → `POST /api/tables/{id}/session/end`

---

## 🚨 Common Error Responses

### 401 Unauthorized
```json
{
  "error": "Invalid email or password",
  "message": "Invalid email or password"
}
```

### 403 Forbidden
```json
{
  "error": "Access denied",
  "message": "You don't have permission to access this resource"
}
```

### 400 Bad Request
```json
{
  "error": "Validation failed",
  "message": "Username is required"
}
```

### 404 Not Found
```json
{
  "error": "Resource not found",
  "message": "User not found"
}
```

---

**🎯 Ready to test! Import this collection into Postman and start testing all endpoints!**

