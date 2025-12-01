# Frontend-Backend Compatibility Fixes

This document summarizes all the fixes applied to ensure perfect compatibility between the frontend and backend of the Plateful project.

## Overview

All mismatches, inconsistencies, missing fields, incorrect API shapes, incorrect DTOs, authentication mismatches, and discrepancies between frontend expectations and backend implementation have been identified and fixed.

---

## ✅ 1. LOGIN SYSTEM CONSISTENCY - FIXED

### Frontend Expectation
```typescript
POST /api/auth/login
Request: { email: string, password: string }
Response: {
  token: string,
  username: string,
  email?: string,
  role: string,  // WITHOUT ROLE_ prefix (e.g., "SUPERADMIN", "ADMIN")
  restaurantId: number,
  branchId: number,
  restaurantName: string
}
```

### Backend Status: ✅ FIXED
- ✅ `LoginRequest` already uses `email` (not `username`)
- ✅ `AuthApplicationServiceImpl` already uses `findByEmail()` for authentication
- ✅ `LoginResponse` updated to:
  - Remove `userId` field (not expected by frontend)
  - Strip `ROLE_` prefix from role when returning to frontend
- ✅ All required fields present: `token`, `username`, `email`, `role`, `restaurantId`, `branchId`, `restaurantName`

### Changes Made
1. **LoginResponse.java** - Removed `userId` field, added documentation
2. **AuthApplicationServiceImpl.java** - Added role prefix stripping using `RoleUtils.stripRolePrefix()`

---

## ✅ 2. REGISTER SYSTEM CONSISTENCY - FIXED

### Frontend Expectation
```typescript
POST /api/auth/register
Request: { username: string, email: string, password: string, role: string }
Response: UserDTO with role WITHOUT ROLE_ prefix
```

### Backend Status: ✅ FIXED
- ✅ `RegisterRequest` already uses `email`
- ✅ Register endpoint accepts roles with or without `ROLE_` prefix
- ✅ Roles are normalized internally to `ROLE_` format for storage
- ✅ Response returns role without `ROLE_` prefix for frontend compatibility

### Changes Made
1. **AuthWebController.java** - Added role normalization using `RoleUtils.ensureRolePrefix()` before validation
2. **RegisterRequest.java** - Updated documentation to clarify role format acceptance

---

## ✅ 3. ROLE FORMAT UNIFICATION - FIXED

### Frontend Expectation
Roles WITHOUT `ROLE_` prefix: `"SUPERADMIN"`, `"ADMIN"`, `"WAITER"`, etc.

### Backend Strategy: ✅ IMPLEMENTED
- **Internal Storage**: Uses `ROLE_` prefix (`ROLE_SUPERADMIN`, `ROLE_ADMIN`)
- **JWT Tokens**: Store roles with `ROLE_` prefix for security checks
- **Frontend Responses**: Strip `ROLE_` prefix before returning
- **Spring Security**: Uses `ROLE_` prefix internally (handled by JWT filter normalization)

### Utility Created
**RoleUtils.java** - New utility class with two methods:
- `stripRolePrefix(String role)` - Removes `ROLE_` prefix for frontend responses
- `ensureRolePrefix(String role)` - Ensures `ROLE_` prefix for internal storage/validation

### DTOs Fixed
All DTOs that expose roles to frontend now strip the prefix:
- ✅ `LoginResponse` - Strips prefix in `AuthApplicationServiceImpl`
- ✅ `UserDTO` - Strips prefix in all `UserApplicationServiceImpl` methods
- ✅ `AdminSummaryDTO` - Strips prefix in `SuperAdminDashboardServiceImpl.toAdminSummary()`
- ✅ `WaiterSummaryDTO` - Strips prefix in `AdminDashboardDataServiceImpl.toWaiterSummary()`
- ✅ `SuperAdminUserResponse` - Already uses `resolveExposedRole()` which strips prefix

---

## ✅ 4. JWT TOKEN HANDLING - VERIFIED

### Status: ✅ WORKING CORRECTLY

**Token Generation:**
- Tokens are generated with roles containing `ROLE_` prefix (from `user.getRole()`)
- JWT claims include: `role` (with `ROLE_` prefix), `userId`, `restaurantId`, `branchId`

**Token Validation:**
- `JwtAuthenticationFilter` extracts role from token
- `normalizeRole()` method ensures `ROLE_` prefix for Spring Security compatibility
- Normalized role is used for authorization checks
- Spring Security `@PreAuthorize` annotations work correctly:
  - `hasRole('SUPERADMIN')` automatically checks for `ROLE_SUPERADMIN`
  - `hasAuthority('ROLE_SUPERADMIN')` checks exact authority string

**Frontend Compatibility:**
- Frontend receives clean roles without `ROLE_` prefix in login/register responses
- Frontend can send roles with or without prefix (handled by normalization)
- JWT tokens internally maintain `ROLE_` prefix for security

---

## ✅ 5. EMAIL-BASED AUTHENTICATION - VERIFIED

### Status: ✅ WORKING CORRECTLY

**Login:**
- ✅ `LoginRequest` uses `email` field
- ✅ `AuthApplicationServiceImpl.login()` uses `userRepository.findByEmail()`
- ✅ `FirebaseUserRepositoryAdapter.findByEmail()` searches by email (case-insensitive)

**Register:**
- ✅ `RegisterRequest` includes `email` field
- ✅ Email is passed to `CreateUserRequest` and stored in `User` entity
- ✅ Email is returned in `UserDTO` responses

---

## 📋 SUMMARY OF CHANGES

### Files Created
1. **RoleUtils.java** - Utility for role format conversion

### Files Modified
1. **LoginResponse.java** - Removed `userId` field, updated documentation
2. **UserDTO.java** - Updated documentation about role format
3. **RegisterRequest.java** - Updated documentation about role format acceptance
4. **AuthWebController.java** - Added role normalization in register endpoint
5. **AuthApplicationServiceImpl.java** - Added role prefix stripping in login response
6. **UserApplicationServiceImpl.java** - Added role prefix stripping in all UserDTO creation points
7. **SuperAdminDashboardServiceImpl.java** - Added role prefix stripping in `toAdminSummary()`
8. **AdminDashboardDataServiceImpl.java** - Added role prefix stripping in `toWaiterSummary()`

---

## 🎯 API CONTRACT (Unified)

### POST /api/auth/login
**Request:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "user@example.com",
  "email": "user@example.com",
  "role": "SUPERADMIN",  // Without ROLE_ prefix
  "restaurantId": 1,
  "branchId": null,
  "restaurantName": "My Restaurant"
}
```

### POST /api/auth/register
**Request:**
```json
{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123",
  "role": "SUPERADMIN"  // Can be "SUPERADMIN" or "ROLE_SUPERADMIN"
}
```

**Response (201 Created):**
```json
{
  "id": 1234567890,
  "username": "newuser",
  "email": "newuser@example.com",
  "role": "SUPERADMIN",  // Without ROLE_ prefix
  "restaurantId": 1,
  "branchId": null
}
```

### GET /api/users/me
**Response (200 OK):**
```json
{
  "id": 1234567890,
  "username": "user",
  "email": "user@example.com",
  "role": "ADMIN",  // Without ROLE_ prefix
  "restaurantId": 1,
  "branchId": 2
}
```

---

## ✅ VERIFICATION CHECKLIST

- [x] Login uses email (not username)
- [x] LoginResponse returns all required fields
- [x] LoginResponse role is WITHOUT ROLE_ prefix
- [x] Register accepts email
- [x] Register accepts roles with or without ROLE_ prefix
- [x] Register response returns role WITHOUT ROLE_ prefix
- [x] JWT tokens store roles WITH ROLE_ prefix internally
- [x] JWT validation normalizes roles for Spring Security
- [x] All UserDTO responses strip ROLE_ prefix
- [x] All summary DTOs strip ROLE_ prefix
- [x] Spring Security authorization works with ROLE_ prefix
- [x] Frontend receives clean roles without ROLE_ prefix

---

## 🔒 SECURITY NOTES

1. **Internal Storage**: All roles are stored with `ROLE_` prefix in the database
2. **JWT Tokens**: Roles in JWT tokens maintain `ROLE_` prefix for Spring Security compatibility
3. **Authorization**: Spring Security checks use `ROLE_` prefix (handled by JWT filter normalization)
4. **Frontend**: Frontend never sees `ROLE_` prefix, ensuring clean API contract

---

## 🚀 NEXT STEPS

The backend is now fully compatible with the frontend expectations. The system:
- ✅ Accepts email-based login
- ✅ Returns clean role names without `ROLE_` prefix
- ✅ Maintains security by using `ROLE_` prefix internally
- ✅ Handles role normalization transparently

All endpoints are ready for frontend integration!

