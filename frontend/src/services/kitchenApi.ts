import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

// Configure axios to send cookies with requests
axios.defaults.withCredentials = true;

export interface KdsAuthStatus {
  authorized: boolean;
  branchId: number;
}

export interface VerifyPinRequest {
  branchId: number;
  pin: string;
}

export interface VerifyPinResponse {
  authorized: boolean;
  message: string;
  branchId: number;
}

export interface OrderResponse {
  id: number;
  restaurantId: number;
  branchId: number;
  tableId: number;
  status: string;
  items: OrderItem[];
  createdAt: string;
  updatedAt: string;
}

export interface OrderItem {
  id: number;
  menuItemId: number;
  quantity: number;
  priceCents: number;
  notes?: string;
}

/**
 * Check KDS authentication status for a branch.
 */
export async function checkKdsAuthStatus(branchId: number): Promise<KdsAuthStatus> {
  const response = await axios.get<KdsAuthStatus>(
    `${API_BASE_URL}/kitchen/auth/status`,
    {
      params: { branchId },
      withCredentials: true,
    }
  );
  return response.data;
}

/**
 * Verify PIN and create KDS session.
 */
export async function verifyPin(request: VerifyPinRequest): Promise<VerifyPinResponse> {
  try {
    const response = await axios.post<VerifyPinResponse>(
      `${API_BASE_URL}/kitchen/pin/verify`,
      request,
      {
        withCredentials: true,
      }
    );
    return response.data;
  } catch (error: any) {
    if (error.response?.status === 401) {
      return error.response.data;
    }
    throw error;
  }
}

/**
 * Get orders for a branch.
 */
export async function getKitchenOrders(branchId: number): Promise<OrderResponse[]> {
  const response = await axios.get<OrderResponse[]>(
    `${API_BASE_URL}/branches/${branchId}/kitchen/orders`,
    {
      withCredentials: true,
    }
  );
  return response.data;
}

/**
 * Accept an order (change status to PREPARING).
 */
export async function acceptOrder(branchId: number, orderId: number): Promise<OrderResponse> {
  const response = await axios.post<OrderResponse>(
    `${API_BASE_URL}/branches/${branchId}/kitchen/orders/${orderId}/accept`,
    {},
    {
      withCredentials: true,
    }
  );
  return response.data;
}

/**
 * Mark order as ready (change status to PREPARED_WAITING).
 */
export async function markOrderReady(branchId: number, orderId: number): Promise<OrderResponse> {
  const response = await axios.post<OrderResponse>(
    `${API_BASE_URL}/branches/${branchId}/kitchen/orders/${orderId}/ready`,
    {},
    {
      withCredentials: true,
    }
  );
  return response.data;
}

