# KDS Authentication Flow Refactor Summary

## Overview

This refactor eliminates redirects in the KDS (Kitchen Display System) flow by consolidating the PIN entry and orders display into a single route that handles both states based on authentication status.

## Backend Changes

### New Files Created

1. **`src/main/java/com/Plateful/Plateful/dto/KdsAuthStatusDTO.java`**
   - DTO for authentication status responses
   - Fields: `authorized` (boolean), `branchId` (Long)

2. **`src/main/java/com/Plateful/Plateful/dto/VerifyPinRequestWithBranch.java`**
   - DTO for PIN verification with branchId in request body
   - Fields: `branchId` (Long), `pin` (String)

3. **`src/main/java/com/Plateful/Plateful/dto/VerifyPinResponseDTO.java`**
   - DTO for PIN verification response
   - Fields: `authorized` (boolean), `message` (String), `branchId` (Long)

4. **`src/main/java/com/Plateful/Plateful/modules/kitchen/web/KitchenAuthController.java`**
   - New controller for KDS authentication status checks
   - Endpoint: `GET /api/kitchen/auth/status?branchId={id}`
   - Returns 200 OK with `{ "authorized": true/false, "branchId": ... }`

5. **`src/main/java/com/Plateful/Plateful/modules/kitchen/web/KitchenPinVerifyController.java`**
   - New controller for PIN verification with branchId in body
   - Endpoint: `POST /api/kitchen/pin/verify`
   - Accepts: `{ "branchId": number, "pin": string }`
   - Returns: `200 { "authorized": true }` on success, `401 { "authorized": false }` on failure
   - Sets HttpOnly cookie `kdsToken` on success

### Modified Files

1. **`src/main/java/com/Plateful/Plateful/modules/kitchen/application/KitchenAccessService.java`**
   - Added method: `KdsAuthStatusDTO checkKdsAuthStatus(Long branchId, String kdsToken)`

2. **`src/main/java/com/Plateful/Plateful/modules/kitchen/application/KitchenAccessServiceImpl.java`**
   - Implemented `checkKdsAuthStatus()` method
   - Non-throwing version that returns auth status without exceptions

3. **`src/main/java/com/Plateful/Plateful/config/SecurityConfig.java`**
   - Added permitAll for `/api/kitchen/auth/status`
   - Added permitAll for `/api/kitchen/pin/verify`

## Frontend Changes

### New Files Created

1. **`frontend/src/services/kitchenApi.ts`**
   - API service for all kitchen-related endpoints
   - Functions:
     - `checkKdsAuthStatus(branchId)` - Check auth status
     - `verifyPin(request)` - Verify PIN
     - `getKitchenOrders(branchId)` - Fetch orders
     - `acceptOrder(branchId, orderId)` - Accept order
     - `markOrderReady(branchId, orderId)` - Mark order ready
   - Configured with `withCredentials: true` for cookie handling

2. **`frontend/src/pages/KitchenOrdersPage.tsx`**
   - Main page component that handles both PIN entry and orders display
   - State machine: `'checking' | 'unauthorized' | 'authorized'`
   - On mount: Checks auth status via API
   - Renders:
     - Loading state while checking
     - PIN form if unauthorized
     - Orders list if authorized
   - **No redirects** - only state changes

3. **`frontend/src/pages/KitchenOrdersPage.css`**
   - Styling for PIN form and loading states
   - Modern gradient design

4. **`frontend/src/components/KitchenOrdersList.tsx`**
   - Component for displaying and managing kitchen orders
   - Fetches orders every 5 seconds (polling)
   - Handles order acceptance and marking as ready
   - Calls `onError` callback if 401 received (to show PIN form again)

5. **`frontend/src/components/KitchenOrdersList.css`**
   - Styling for orders list and order cards
   - Responsive grid layout

6. **`frontend/src/routes/kitchenRoutes.tsx`**
   - Route configuration example

7. **`frontend/src/App.example.tsx`**
   - Example App.tsx showing route setup

## API Endpoints

### New Endpoints

1. **GET `/api/kitchen/auth/status?branchId={id}`**
   - Checks if kdsToken cookie is valid for the branch
   - Returns: `200 OK { "authorized": true/false, "branchId": ... }`
   - No authentication required

2. **POST `/api/kitchen/pin/verify`**
   - Verifies PIN and creates KDS session
   - Request body: `{ "branchId": number, "pin": string }`
   - Success: `200 OK { "authorized": true, "message": "...", "branchId": ... }` + sets cookie
   - Failure: `401 Unauthorized { "authorized": false, "message": "Wrong PIN", "branchId": ... }`
   - No authentication required

### Existing Endpoints (Still Work)

- `GET /api/branches/{branchId}/kitchen/orders` - Get orders (requires KDS token cookie)
- `POST /api/branches/{branchId}/kitchen/orders/{orderId}/accept` - Accept order
- `POST /api/branches/{branchId}/kitchen/orders/{orderId}/ready` - Mark ready

## User Experience Flow

1. **First Visit**: User navigates to `/kitchen/restaurant/123/orders`
   - Page checks auth status
   - No cookie found → shows PIN form
   - User enters PIN → submits
   - Cookie is set → orders list appears
   - **URL never changes**

2. **Refresh**: User refreshes the page
   - Page checks auth status
   - Valid cookie found → orders list appears directly
   - **No PIN form shown**

3. **Expired Session**: Cookie expires
   - Orders API returns 401
   - Page automatically shows PIN form again
   - User re-enters PIN → continues

## Key Features

✅ **No Redirects**: URL stays `/kitchen/restaurant/:branchId/orders` at all times
✅ **State-Based UI**: UI changes based on `authState`, not route changes
✅ **Cookie-Based Auth**: HttpOnly cookie for security
✅ **Auto-Refresh**: Orders list polls every 5 seconds
✅ **Error Handling**: 401 errors automatically show PIN form
✅ **Clean UX**: Smooth transitions between states

## Migration Notes

1. **Remove Old PIN Route**: If you have a separate `/kitchen/pin` route, remove it
2. **Update Router**: Add the new route `/kitchen/restaurant/:branchId/orders`
3. **Remove Route Guards**: Remove any route guards that redirect to PIN page
4. **Environment Variable**: Set `VITE_API_BASE_URL` in your `.env` file (defaults to `http://localhost:8080/api`)

## Testing Checklist

- [ ] Navigate to `/kitchen/restaurant/123/orders` → PIN form appears
- [ ] Enter correct PIN → Orders list appears (no redirect)
- [ ] Refresh page → Orders list appears directly (cookie works)
- [ ] Enter wrong PIN → Error message shown
- [ ] Wait for cookie to expire → PIN form appears again
- [ ] Accept order → Order moves to "Preparing" section
- [ ] Mark order ready → Order disappears from list

