import { useEffect, useState } from 'react';
import { getKitchenOrders, acceptOrder, markOrderReady, type OrderResponse } from '../services/kitchenApi';
import './KitchenOrdersList.css';

interface KitchenOrdersListProps {
  branchId: number;
  onError?: (error: any) => void;
}

export default function KitchenOrdersList({ branchId, onError }: KitchenOrdersListProps) {
  const [orders, setOrders] = useState<OrderResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchOrders();
    // Poll for new orders every 5 seconds
    const interval = setInterval(fetchOrders, 5000);
    return () => clearInterval(interval);
  }, [branchId]);

  const fetchOrders = async () => {
    try {
      setError(null);
      const data = await getKitchenOrders(branchId);
      setOrders(data);
    } catch (err: any) {
      console.error('Failed to fetch orders:', err);
      setError('Failed to load orders');
      
      // If 401, notify parent to show PIN form
      if (err.response?.status === 401 && onError) {
        onError(err);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleAcceptOrder = async (orderId: number) => {
    try {
      await acceptOrder(branchId, orderId);
      await fetchOrders();
    } catch (err: any) {
      console.error('Failed to accept order:', err);
      if (err.response?.status === 401 && onError) {
        onError(err);
      }
    }
  };

  const handleMarkReady = async (orderId: number) => {
    try {
      await markOrderReady(branchId, orderId);
      await fetchOrders();
    } catch (err: any) {
      console.error('Failed to mark order ready:', err);
      if (err.response?.status === 401 && onError) {
        onError(err);
      }
    }
  };

  if (loading) {
    return (
      <div className="kitchen-orders-list">
        <div className="loading">Loading orders...</div>
      </div>
    );
  }

  if (error && !orders.length) {
    return (
      <div className="kitchen-orders-list">
        <div className="error">{error}</div>
        <button onClick={fetchOrders} className="retry-button">
          Retry
        </button>
      </div>
    );
  }

  const orderedOrders = orders.filter((o) => o.status === 'ORDERED');
  const preparingOrders = orders.filter((o) => o.status === 'PREPARING');

  return (
    <div className="kitchen-orders-list">
      <header className="orders-header">
        <h1>Kitchen Display System</h1>
        <p>Branch #{branchId}</p>
      </header>

      {error && <div className="error-banner">{error}</div>}

      <div className="orders-container">
        <section className="orders-section">
          <h2>New Orders ({orderedOrders.length})</h2>
          {orderedOrders.length === 0 ? (
            <div className="empty-state">No new orders</div>
          ) : (
            <div className="orders-grid">
              {orderedOrders.map((order) => (
                <OrderCard
                  key={order.id}
                  order={order}
                  onAccept={() => handleAcceptOrder(order.id)}
                />
              ))}
            </div>
          )}
        </section>

        <section className="orders-section">
          <h2>Preparing ({preparingOrders.length})</h2>
          {preparingOrders.length === 0 ? (
            <div className="empty-state">No orders being prepared</div>
          ) : (
            <div className="orders-grid">
              {preparingOrders.map((order) => (
                <OrderCard
                  key={order.id}
                  order={order}
                  onMarkReady={() => handleMarkReady(order.id)}
                  isPreparing
                />
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}

interface OrderCardProps {
  order: OrderResponse;
  onAccept?: () => void;
  onMarkReady?: () => void;
  isPreparing?: boolean;
}

function OrderCard({ order, onAccept, onMarkReady, isPreparing }: OrderCardProps) {
  const totalCents = order.items.reduce((sum, item) => sum + item.priceCents * item.quantity, 0);
  const total = (totalCents / 100).toFixed(2);

  return (
    <div className={`order-card ${isPreparing ? 'preparing' : ''}`}>
      <div className="order-header">
        <div className="order-id">Order #{order.id}</div>
        <div className="order-status">{order.status}</div>
      </div>
      <div className="order-info">
        <div>Table: {order.tableId}</div>
        <div className="order-total">Total: ${total}</div>
      </div>
      <div className="order-items">
        {order.items.map((item) => (
          <div key={item.id} className="order-item">
            <span className="item-quantity">{item.quantity}x</span>
            <span className="item-name">Item #{item.menuItemId}</span>
            {item.notes && <span className="item-notes">({item.notes})</span>}
          </div>
        ))}
      </div>
      <div className="order-actions">
        {!isPreparing && onAccept && (
          <button onClick={onAccept} className="action-button accept-button">
            Accept Order
          </button>
        )}
        {isPreparing && onMarkReady && (
          <button onClick={onMarkReady} className="action-button ready-button">
            Mark Ready
          </button>
        )}
      </div>
    </div>
  );
}

