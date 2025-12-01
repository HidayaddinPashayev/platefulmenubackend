# ✅ Salary Field Refactoring: BigDecimal → Double

## 🔍 Root Cause

The backend was using `BigDecimal` for the `salaryAmount` field, but Firebase and JSON serialization work better with primitive types like `Double`. The frontend also expects numeric types that are natively supported in JSON.

## ✅ Changes Applied

### 1. Entity: `User.java`
**File**: `src/main/java/com/Plateful/Plateful/entity/User.java`

**Before:**
```java
import java.math.BigDecimal;
private BigDecimal salaryAmount; // Required for staff members
```

**After:**
```java
// BigDecimal import removed
private Double salaryAmount; // Required for staff members
```

---

### 2. DTO: `CreateUserRequest.java`
**File**: `src/main/java/com/Plateful/Plateful/dto/CreateUserRequest.java`

**Before:**
```java
import java.math.BigDecimal;
@Positive(message = "Salary amount must be greater than 0")
private BigDecimal salaryAmount; // Required for staff members
```

**After:**
```java
// BigDecimal import removed
@Positive(message = "Salary amount must be greater than 0")
private Double salaryAmount; // Required for staff members
```

---

### 3. DTO: `UpdateUserRequest.java`
**File**: `src/main/java/com/Plateful/Plateful/dto/UpdateUserRequest.java`

**Before:**
```java
import java.math.BigDecimal;
@Positive(message = "Salary amount must be greater than 0")
private BigDecimal salaryAmount; // Can be updated for staff members
```

**After:**
```java
// BigDecimal import removed
@Positive(message = "Salary amount must be greater than 0")
private Double salaryAmount; // Can be updated for staff members
```

---

### 4. DTO: `UserDTO.java`
**File**: `src/main/java/com/Plateful/Plateful/dto/UserDTO.java`

**Before:**
```java
import java.math.BigDecimal;
private BigDecimal salaryAmount;
```

**After:**
```java
// BigDecimal import removed
private Double salaryAmount;
```

---

### 5. Service: `UserApplicationServiceImpl.java`
**File**: `src/main/java/com/Plateful/Plateful/modules/user/application/UserApplicationServiceImpl.java`

**Changes:**

#### Removed Import:
```java
// Removed: import java.math.BigDecimal;
```

#### Updated Comparisons:
**Before:**
```java
if (request.getSalaryAmount() != null && request.getSalaryAmount().compareTo(BigDecimal.ZERO) <= 0) {
    throw new BadRequestException("Salary amount must be greater than 0");
}
```

**After:**
```java
if (request.getSalaryAmount() != null && request.getSalaryAmount() <= 0) {
    throw new BadRequestException("Salary amount must be greater than 0");
}
```

**All occurrences updated:**
- Line 137 (commented code): `request.getSalaryAmount() <= 0`
- Line 365: `request.getSalaryAmount() <= 0`
- Line 458: `user.getSalaryAmount() <= 0`

---

## 📊 Impact Analysis

### Files Modified:
1. ✅ `User.java` - Entity class
2. ✅ `CreateUserRequest.java` - Request DTO
3. ✅ `UpdateUserRequest.java` - Update DTO
4. ✅ `UserDTO.java` - Response DTO
5. ✅ `UserApplicationServiceImpl.java` - Service implementation

### Files NOT Modified (No salaryAmount):
- `SuperAdminUserRequest.java` - Doesn't have salaryAmount
- `SuperAdminUserUpdateRequest.java` - Doesn't have salaryAmount

---

## 🔧 Firebase Compatibility

**Firebase Storage:**
- ✅ `Double` is natively supported by Firebase Realtime Database
- ✅ JSON serialization works seamlessly with `Double`
- ✅ No conversion needed when reading/writing to Firebase

**Before (BigDecimal):**
```json
{
  "salaryAmount": {
    // BigDecimal serialization might be complex
  }
}
```

**After (Double):**
```json
{
  "salaryAmount": 1500.00
}
```

---

## 📋 API Request/Response Examples

### Request (Create User):
```json
{
  "email": "waiter@example.com",
  "password": null,
  "role": "ROLE_WAITER",
  "restaurantId": 1,
  "branchId": 5,
  "phoneNumber": "+1234567890",
  "salaryAmount": 1500.00,
  "salaryPeriod": "MONTHLY"
}
```

**Type:** `salaryAmount` is now `Double` (number in JSON)

### Response (UserDTO):
```json
{
  "id": 1234567890,
  "email": "waiter@example.com",
  "role": "ROLE_WAITER",
  "restaurantId": 1,
  "branchId": 5,
  "phoneNumber": "+1234567890",
  "salaryAmount": 1500.00,
  "salaryPeriod": "MONTHLY"
}
```

**Type:** `salaryAmount` is now `Double` (number in JSON)

---

## ✅ Validation

### Validation Annotations:
- ✅ `@Positive` annotation still works with `Double`
- ✅ Validation: `salaryAmount > 0` (using simple comparison)
- ✅ No changes needed to validation logic

### Comparison Logic:
**Before (BigDecimal):**
```java
salaryAmount.compareTo(BigDecimal.ZERO) <= 0
```

**After (Double):**
```java
salaryAmount <= 0
```

---

## 🚀 Frontend Compatibility

### JSON Format:
**Before:**
```json
{
  "salaryAmount": 1500.00  // Could be complex BigDecimal serialization
}
```

**After:**
```json
{
  "salaryAmount": 1500.00  // Simple number (Double)
}
```

### TypeScript/JavaScript:
```typescript
interface CreateUserRequest {
  salaryAmount: number; // Now maps directly to Double
}

// Frontend can send:
{
  salaryAmount: 1500.00  // Direct number, no conversion needed
}
```

---

## ✅ Compilation Status

**Build Status:** ✅ **SUCCESS**

```
[INFO] BUILD SUCCESS
[INFO] Total time:  01:11 min
```

All files compile successfully with `Double` type.

---

## 📝 Summary

### What Changed:
- ✅ `salaryAmount` field type: `BigDecimal` → `Double`
- ✅ All DTOs updated
- ✅ Entity updated
- ✅ Service comparisons updated
- ✅ All BigDecimal imports removed

### What Stayed the Same:
- ✅ Validation: `@Positive` annotation
- ✅ Business logic: Salary must be > 0
- ✅ Field name: `salaryAmount`
- ✅ Required/optional rules unchanged

### Benefits:
- ✅ Better JSON serialization
- ✅ Firebase native support
- ✅ Simpler comparisons (no `.compareTo()`)
- ✅ Frontend-friendly (direct number type)
- ✅ Reduced complexity

---

## 🔍 Verification Checklist

- [x] User entity updated
- [x] CreateUserRequest DTO updated
- [x] UpdateUserRequest DTO updated
- [x] UserDTO updated
- [x] UserApplicationServiceImpl updated
- [x] All BigDecimal imports removed
- [x] All comparisons updated
- [x] Code compiles successfully
- [x] Validation annotations still work
- [x] Documentation updated

---

**Refactoring Complete** ✅

The `salaryAmount` field now uses `Double` throughout the entire backend, ensuring compatibility with Firebase and frontend JSON serialization.

