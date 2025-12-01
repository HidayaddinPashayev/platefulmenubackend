# 📋 Staff Creation API - Complete Backend Specification

## Endpoint

```
POST /api/users
```

**Authorization:** `@PreAuthorize("hasAnyRole('SUPERADMIN', 'ADMIN')")`

---

## ✅ Exact Backend JSON Request Body

```json
{
  "email": "waiter@example.com",
  "password": null,
  "role": "ROLE_WAITER",
  "restaurantId": 1,
  "branchId": 5,
  "phoneNumber": "+1234567890",
  "salaryAmount": 1000.00,
  "salaryPeriod": "MONTHLY"
}
```

---

## 📊 Complete Field Specification

### Required Fields (All Staff Roles)

| Field | Type | Validation | Required | Notes |
|-------|------|------------|----------|-------|
| `email` | String | `@NotBlank`, `@Email` | ✅ **YES** | **MUST be valid email format** |
| `role` | String | `@NotBlank` | ✅ **YES** | Must be `"ROLE_WAITER"` or `"ROLE_KITCHEN"` |
| `restaurantId` | Long | `@NotNull` | ✅ **YES** | Restaurant ID |
| `branchId` | Long | - | ✅ **YES** | Branch ID (required for staff) |
| `phoneNumber` | String | - | ✅ **YES** | Phone number for staff |
| `salaryAmount` | Double | `@Positive` | ✅ **YES** | Must be > 0 |
| `salaryPeriod` | SalaryPeriod (Enum) | - | ✅ **YES** | Must be `"DAILY"`, `"WEEKLY"`, or `"MONTHLY"` |

### Optional/Forbidden Fields

| Field | Type | Required | Notes |
|-------|------|----------|-------|
| `password` | String | ❌ **NO** | **MUST be null or omitted** for staff (staff cannot log in) |

### ❌ Fields NOT in Backend

| Field | Status | Notes |
|-------|--------|-------|
| `firstName` | ❌ **NOT SUPPORTED** | Backend does not have firstName field |
| `lastName` | ❌ **NOT SUPPORTED** | Backend does not have lastName field |
| `username` | ❌ **NOT SUPPORTED** | Backend uses email instead of username |

---

## 🔍 Valid Staff Roles

Based on backend code analysis:

### ✅ Valid Roles:
- `"ROLE_WAITER"` - For waiters/servers
- `"ROLE_KITCHEN"` - For kitchen staff (including cleaners)
- `"ROLE_CASHIER"` - For cashiers

### ❌ Invalid Roles:
- `"ROLE_CLEANER"` - **DOES NOT EXIST** in backend
- `"ROLE_POS_STAFF"` - This is an alias, resolves to `ROLE_WAITER` server-side

### Role Mapping (Frontend → Backend):

| Frontend Value | Backend Value | Notes |
|----------------|---------------|-------|
| `"Waiter"` | `"ROLE_WAITER"` | ✅ Direct mapping |
| `"Cleaner"` | `"ROLE_KITCHEN"` | ✅ Use ROLE_KITCHEN (no ROLE_CLEANER exists) |
| `"Cashier"` | `"ROLE_CASHIER"` | ✅ If supported in frontend |

---

## 💰 Salary Period Format

**Backend expects:** Uppercase enum values

| Frontend Value | Backend Value | Conversion |
|----------------|---------------|------------|
| `"Daily"` | `"DAILY"` | `.toUpperCase()` |
| `"Weekly"` | `"WEEKLY"` | `.toUpperCase()` |
| `"Monthly"` | `"MONTHLY"` | `.toUpperCase()` |

**Enum Type:** `SalaryPeriod` (Java enum)
- Values: `DAILY`, `WEEKLY`, `MONTHLY`
- Case-sensitive: Must be uppercase

---

## 🔐 Password Rules for Staff

**IMPORTANT:** Staff members **CANNOT log in**, so password must be:

- ✅ `null` (preferred)
- ✅ Omitted from JSON (also acceptable)
- ❌ **NOT** provided (will cause validation error if provided)

**Backend Business Rule:**
> "All other roles (ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER, etc.): password MUST be null/not provided (STAFF cannot log in)"

---

## 📧 Email Field - Critical Requirement

### Why Email is Required:
1. **Backend uses email as the primary key** in Firebase
2. **Email is used for user identification** (not username)
3. **Multi-tenant architecture** relies on email
4. **Validation:** `@NotBlank` and `@Email` annotations enforce it

### Solutions for Missing Email:

#### Option A: Add Email Input to Form (Recommended)
```jsx
<TextField
  label="Email"
  type="email"
  required
  value={formData.email}
  onChange={(e) => setFormData({...formData, email: e.target.value})}
/>
```

#### Option B: Generate Email from Name
```javascript
const generateEmail = (firstName, lastName, restaurantDomain) => {
  const base = `${firstName.toLowerCase()}.${lastName.toLowerCase()}`;
  return `${base}@${restaurantDomain || 'restaurant.com'}`;
};
```

**Recommendation:** Use Option A (collect email explicitly) for better data quality.

---

## 📝 Complete Frontend → Backend Mapping

### Form Data Structure:
```javascript
{
  staffType: "Waiter",           // Frontend form field
  firstName: "John",             // Frontend form field (not in backend)
  lastName: "Doe",               // Frontend form field (not in backend)
  phoneNumber: "+1234567890",    // Direct mapping
  salary: "1500",                // Convert to Double
  salaryCycle: "Monthly"         // Convert to uppercase
}
```

### Backend Payload:
```javascript
{
  email: "john.doe@restaurant.com",  // ⚠️ MUST be provided (generate or collect)
  password: null,                     // ⚠️ MUST be null for staff
  role: "ROLE_WAITER",                // Convert: "Waiter" → "ROLE_WAITER"
  restaurantId: user.restaurantId,   // From auth context
  branchId: user.branchId,            // From auth context or form selection
  phoneNumber: "+1234567890",         // Direct mapping
  salaryAmount: 1500.00,              // Convert string to Double
  salaryPeriod: "MONTHLY"              // Convert: "Monthly" → "MONTHLY"
}
```

---

## 🔄 Conversion Logic

### JavaScript/TypeScript Implementation:

```typescript
interface StaffFormData {
  staffType: string;
  firstName: string;
  lastName: string;
  phoneNumber: string;
  salary: string;
  salaryCycle: string;
  email?: string; // Add this field
}

interface CreateUserRequest {
  email: string;
  password: null;
  role: string;
  restaurantId: number;
  branchId: number;
  phoneNumber: string;
  salaryAmount: number; // Double
  salaryPeriod: "DAILY" | "WEEKLY" | "MONTHLY";
}

function mapStaffFormToBackend(
  formData: StaffFormData,
  user: AuthUser
): CreateUserRequest {
  // 1. Map role
  const roleMap: Record<string, string> = {
    "Waiter": "ROLE_WAITER",
    "Cleaner": "ROLE_KITCHEN",
    "Cashier": "ROLE_CASHIER"
  };
  const role = roleMap[formData.staffType] || "ROLE_WAITER";

  // 2. Generate or use email
  const email = formData.email || 
    generateEmail(formData.firstName, formData.lastName, user.restaurantDomain);

  // 3. Convert salary cycle to uppercase
  const salaryPeriod = formData.salaryCycle.toUpperCase() as "DAILY" | "WEEKLY" | "MONTHLY";

  // 4. Convert salary to number
  const salaryAmount = parseFloat(formData.salary);

  return {
    email,
    password: null, // ⚠️ MUST be null for staff
    role,
    restaurantId: user.restaurantId,
    branchId: user.branchId || formData.branchId,
    phoneNumber: formData.phoneNumber,
    salaryAmount,
    salaryPeriod
  };
}

function generateEmail(firstName: string, lastName: string, domain?: string): string {
  const base = `${firstName.toLowerCase()}.${lastName.toLowerCase()}`;
  const emailDomain = domain || 'restaurant.com';
  return `${base}@${emailDomain}`;
}
```

---

## ✅ Validation Checklist

Before sending request, ensure:

- [ ] `email` is provided and valid format
- [ ] `role` is exactly `"ROLE_WAITER"` or `"ROLE_KITCHEN"`
- [ ] `password` is `null` or omitted (NOT provided)
- [ ] `restaurantId` is provided (from user context)
- [ ] `branchId` is provided (from user context or form)
- [ ] `phoneNumber` is provided
- [ ] `salaryAmount` is a positive number (Double)
- [ ] `salaryPeriod` is uppercase: `"DAILY"`, `"WEEKLY"`, or `"MONTHLY"`

---

## 🚨 Common Errors to Avoid

### ❌ Error 1: Providing Password for Staff
```json
{
  "password": "somepassword"  // ❌ WRONG - staff cannot have passwords
}
```

**Fix:**
```json
{
  "password": null  // ✅ CORRECT
}
```

### ❌ Error 2: Wrong Role Format
```json
{
  "role": "WAITER"  // ❌ WRONG - missing ROLE_ prefix
}
```

**Fix:**
```json
{
  "role": "ROLE_WAITER"  // ✅ CORRECT
}
```

### ❌ Error 3: Wrong Salary Period Case
```json
{
  "salaryPeriod": "Monthly"  // ❌ WRONG - must be uppercase
}
```

**Fix:**
```json
{
  "salaryPeriod": "MONTHLY"  // ✅ CORRECT
}
```

### ❌ Error 4: Missing Email
```json
{
  // email field missing  // ❌ WRONG - email is required
}
```

**Fix:**
```json
{
  "email": "staff@example.com"  // ✅ CORRECT
}
```

### ❌ Error 5: Using ROLE_CLEANER
```json
{
  "role": "ROLE_CLEANER"  // ❌ WRONG - this role doesn't exist
}
```

**Fix:**
```json
{
  "role": "ROLE_KITCHEN"  // ✅ CORRECT - use ROLE_KITCHEN for cleaners
}
```

---

## 📋 Complete Example Request

### Frontend Form Input:
```
Staff Type: Waiter
First Name: John
Last Name: Doe
Phone: +1234567890
Salary: 1500
Salary Cycle: Monthly
Email: john.doe@restaurant.com
```

### Backend JSON Payload:
```json
{
  "email": "john.doe@restaurant.com",
  "password": null,
  "role": "ROLE_WAITER",
  "restaurantId": 1,
  "branchId": 5,
  "phoneNumber": "+1234567890",
  "salaryAmount": 1500.00,
  "salaryPeriod": "MONTHLY"
}
```

### cURL Example:
```bash
curl -X POST "http://localhost:8080/api/users" \
  -H "Authorization: Bearer {jwt_token}" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@restaurant.com",
    "password": null,
    "role": "ROLE_WAITER",
    "restaurantId": 1,
    "branchId": 5,
    "phoneNumber": "+1234567890",
    "salaryAmount": 1500.00,
    "salaryPeriod": "MONTHLY"
  }'
```

---

## 🎯 Recommended Frontend Changes

1. **Add Email Field to Form** ✅
   - Make it required
   - Validate email format
   - Optionally auto-generate from firstName + lastName

2. **Remove or Hide firstName/lastName** (if not needed)
   - Backend doesn't store these
   - Or store them separately if needed for display

3. **Implement Role Mapping:**
   ```typescript
   const roleMap = {
     "Waiter": "ROLE_WAITER",
     "Cleaner": "ROLE_KITCHEN",
     "Cashier": "ROLE_CASHIER"
   };
   ```

4. **Convert Salary Cycle:**
   ```typescript
   const salaryPeriod = formData.salaryCycle.toUpperCase();
   ```

5. **Ensure Password is Null:**
   ```typescript
   const payload = {
     ...otherFields,
     password: null  // Explicitly set to null
   };
   ```

---

## 📚 Backend DTO Reference

**File:** `src/main/java/com/Plateful/Plateful/dto/CreateUserRequest.java`

**Key Annotations:**
- `email`: `@NotBlank`, `@Email`
- `role`: `@NotBlank`
- `restaurantId`: `@NotNull`
- `salaryAmount`: `@Positive`
- `password`: No validation (but business rule: must be null for staff)

**Business Rules (from DTO comments):**
- Staff roles (ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER): password MUST be null
- Staff requires: restaurantId, branchId, phoneNumber, salaryAmount, salaryPeriod

---

**Documentation Complete** ✅

All field requirements, validations, and mappings have been documented.

