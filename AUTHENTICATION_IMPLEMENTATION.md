# Authentication Flow Implementation

This document provides the complete authentication implementation with test instructions.

## Overview

The authentication flow has been fully implemented with:
- BCrypt password encoding (always enabled, no profile limitations)
- JWT token generation and validation with proper secret handling
- Register and login endpoints
- JWT authentication filter for protected endpoints

## Files Created/Modified

### Core Files

1. **JwtService** (`src/main/java/com/Plateful/Plateful/service/JwtService.java`)
   - Handles JWT token generation and validation
   - Auto-extends secret for dev environment if < 32 bytes (with warning)
   - Fails fast in production if secret < 32 bytes
   - Uses `Keys.hmacShaKeyFor()` for signing key generation

2. **SecurityConfig** (`src/main/java/com/Plateful/Plateful/config/SecurityConfig.java`)
   - Always provides BCryptPasswordEncoder bean (removed @Profile limitation)
   - Configures SecurityFilterChain with JWT authentication
   - Public endpoints: `/api/auth/**`, `GET /api/menu`, `GET /api/qr/**`
   - Protected endpoints require JWT token

3. **JwtAuthenticationFilter** (`src/main/java/com/Plateful/Plateful/config/JwtAuthenticationFilter.java`)
   - Updated to use JwtService
   - Validates token from `Authorization: Bearer <token>` header
   - Sets Authentication in SecurityContext

4. **AuthWebController** (`src/main/java/com/Plateful/Plateful/modules/auth/web/AuthWebController.java`)
   - `/api/auth/register` - Register new user with BCrypt encoding
   - `/api/auth/login` - Login and receive JWT token
   - `/api/auth/logout` - Logout (blacklist token)

5. **AuthApplicationServiceImpl** (`src/main/java/com/Plateful/Plateful/modules/auth/application/AuthApplicationServiceImpl.java`)
   - Updated to use PasswordEncoder.matches() for password verification
   - Returns 401 with "Invalid username or password" on failure

6. **UserApplicationServiceImpl** (`src/main/java/com/Plateful/Plateful/modules/user/application/UserApplicationServiceImpl.java`)
   - Fixed to encode passwords with BCrypt before storing
   - Added console logging for successful registration

7. **FirebaseSeedData** (`src/main/java/com/Plateful/Plateful/config/FirebaseSeedData.java`)
   - Updated to use BCrypt encoding for seeded users

### DTOs

8. **RegisterRequest** (`src/main/java/com/Plateful/Plateful/dto/RegisterRequest.java`)
   - DTO for registration: username, password, role

9. **TokenResponse** (`src/main/java/com/Plateful/Plateful/dto/TokenResponse.java`)
   - Simple response: `{ "token": "<JWT>" }`

10. **AuthResponse** (`src/main/java/com/Plateful/Plateful/dto/AuthResponse.java`)
    - Optional response with token, username, role

### Configuration

11. **application.yml** - Added JWT configuration:
```yaml
jwt:
  secret: ${JWT_SECRET:dev-secret-change-me}
  expiration: ${JWT_EXPIRATION:86400000} # 24 hours
```

12. **application-dev.yml** - Added JWT configuration for dev profile

### Removed

13. **DevPasswordEncoderConfig** - Deleted (replaced by always-on BCrypt)

## Secret Handling

- **Dev Environment**: If secret length < 32 bytes and is the default "dev-secret-change-me", it will be auto-extended with a warning logged
- **Production**: If secret length < 32 bytes, application will fail to start with clear error message
- **Recommendation**: Set `JWT_SECRET` environment variable to at least 32 characters for production

## Testing Instructions

### Prerequisites

1. Start the Spring Boot application
2. Ensure Firebase is configured (or use your database)
3. Check application logs for:
   - PasswordEncoder bean creation
   - JWT secret processing (may show warning if auto-extended)
   - Successful user registration/login messages

### 1. Register a User

**Postman:**
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "password": "testpass123",
  "role": "ROLE_USER"
}
```

**cURL:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "testpass123",
    "role": "ROLE_USER"
  }'
```

**Expected Response (201 Created):**
```json
{
  "username": "testuser",
  "role": "ROLE_USER",
  "restaurantId": 1
}
```

**Console Output:**
```
User registered successfully: testuser with role: ROLE_USER
```

### 2. Login and Receive Token

**Postman:**
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "testpass123"
}
```

**cURL:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "testpass123"
  }'
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Console Output:**
```
User logged in successfully: testuser with role: ROLE_USER
```

**Invalid Credentials (401 Unauthorized):**
```json
{
  "error": "Invalid username or password",
  "message": "Invalid username or password"
}
```

### 3. Call Protected Endpoint with Token

**Postman:**
```
GET http://localhost:8080/api/users
Authorization: Bearer <your-token-here>
```

**cURL:**
```bash
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer <your-token-here>"
```

Replace `<your-token-here>` with the token received from login.

**Expected Response:** List of users (if authorized) or 401/403 if unauthorized

### 4. Test with Existing Seeded User

If you have seeded data, try logging in with:
- Username: `superadmin`
- Password: `superadmin123`

The password is now BCrypt encoded in the database.

## Troubleshooting Checklist

If login fails, check the following:

### 1. Password Hash in Database
- ✅ Verify password is stored as BCrypt hash (starts with `$2a$10$` or similar)
- ✅ Check that password is NOT stored as plain text
- **Fix**: Re-register the user or update password to ensure BCrypt encoding

### 2. PasswordEncoder Bean
- ✅ Check application logs for PasswordEncoder bean creation
- ✅ Verify `SecurityConfig.passwordEncoder()` is not profile-limited
- **Fix**: Ensure `DevPasswordEncoderConfig` is deleted and `SecurityConfig` provides BCryptPasswordEncoder

### 3. JWT Secret Length
- ✅ Check application logs for secret length warnings
- ✅ Verify secret is at least 32 characters for production
- ✅ In dev, secret will be auto-extended with warning
- **Fix**: Set `JWT_SECRET` environment variable to at least 32 characters

### 4. Check Logs
- ✅ Enable DEBUG logging: `org.springframework.security: DEBUG`
- ✅ Check for JWT validation errors
- ✅ Verify BCrypt encoding/decoding messages
- ✅ Look for "User registered successfully" and "User logged in successfully" messages

### 5. Token Validation
- ✅ Verify token is included in `Authorization: Bearer <token>` header
- ✅ Check token expiration (default: 24 hours)
- ✅ Verify token format (should be a valid JWT string)

### 6. Endpoint Security
- ✅ Verify `/api/auth/register` and `/api/auth/login` are public (no auth required)
- ✅ Check that protected endpoints require authentication
- ✅ Verify JwtAuthenticationFilter is in the filter chain before UsernamePasswordAuthenticationFilter

### 7. Password Matching
- ✅ Ensure `PasswordEncoder.matches(plainPassword, encodedPassword)` is used
- ✅ Verify the same PasswordEncoder instance is used for encoding and matching
- ✅ Check that password comparison is case-sensitive

## Configuration Examples

### Production JWT Secret (Environment Variable)

**Linux/Mac:**
```bash
export JWT_SECRET=$(openssl rand -base64 32)
```

**Windows (PowerShell):**
```powershell
$env:JWT_SECRET = [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))
```

**Docker:**
```yaml
environment:
  - JWT_SECRET=your-32-plus-character-secret-here
```

### Enable Debug Logging

Add to `application.yml` or `application-dev.yml`:
```yaml
logging:
  level:
    org.springframework.security: DEBUG
    com.Plateful.Plateful: DEBUG
```

## Security Notes

1. **Never log raw passwords** - Implementation ensures passwords are never logged
2. **BCrypt encoding** - Always enabled, no plain text storage
3. **JWT expiration** - Tokens expire after configured time (default: 24 hours)
4. **Token blacklist** - Logout functionality blacklists tokens
5. **Secret management** - Production requires secure secret management via environment variables

## Next Steps

1. Test all endpoints with Postman/curl
2. Verify password encoding in database
3. Test token expiration
4. Test protected endpoints with valid/invalid tokens
5. Set production JWT_SECRET environment variable
6. Review security configuration for your specific requirements

