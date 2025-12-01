import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { checkKdsAuthStatus, verifyPin, getKitchenOrders, type VerifyPinRequest } from '../services/kitchenApi';
import KitchenOrdersList from '../components/KitchenOrdersList';
import './KitchenOrdersPage.css';

type AuthState = 'checking' | 'unauthorized' | 'authorized';

export default function KitchenOrdersPage() {
  const { branchId } = useParams<{ branchId: string }>();
  const [authState, setAuthState] = useState<AuthState>('checking');
  const [pin, setPin] = useState('');
  const [error, setError] = useState('');
  const [isVerifying, setIsVerifying] = useState(false);

  const branchIdNum = branchId ? parseInt(branchId, 10) : null;

  useEffect(() => {
    if (!branchIdNum) {
      setError('Invalid branch ID');
      setAuthState('unauthorized');
      return;
    }

    // Check auth status on mount
    checkAuthStatus();
  }, [branchIdNum]);

  const checkAuthStatus = async () => {
    if (!branchIdNum) return;

    try {
      setAuthState('checking');
      setError('');
      const status = await checkKdsAuthStatus(branchIdNum);
      
      if (status.authorized) {
        setAuthState('authorized');
      } else {
        setAuthState('unauthorized');
      }
    } catch (err: any) {
      console.error('Failed to check auth status:', err);
      setAuthState('unauthorized');
    }
  };

  const handleVerifyPin = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!branchIdNum) {
      setError('Invalid branch ID');
      return;
    }

    if (pin.length !== 6) {
      setError('PIN must be 6 digits');
      return;
    }

    setIsVerifying(true);
    setError('');

    try {
      const request: VerifyPinRequest = {
        branchId: branchIdNum,
        pin: pin,
      };

      const response = await verifyPin(request);

      if (response.authorized) {
        setAuthState('authorized');
        setPin('');
        setError('');
      } else {
        setError(response.message || 'Wrong PIN');
        setAuthState('unauthorized');
      }
    } catch (err: any) {
      console.error('PIN verification failed:', err);
      setError(err.response?.data?.message || 'Failed to verify PIN. Please try again.');
      setAuthState('unauthorized');
    } finally {
      setIsVerifying(false);
    }
  };

  const handlePinChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value.replace(/\D/g, '').slice(0, 6);
    setPin(value);
    setError('');
  };

  // Handle 401 errors from orders list (token expired)
  const handleOrdersError = (err: any) => {
    if (err.response?.status === 401) {
      setAuthState('unauthorized');
      setError('Session expired. Please enter PIN again.');
    }
  };

  if (!branchIdNum) {
    return (
      <div className="kitchen-orders-page">
        <div className="error-message">Invalid branch ID</div>
      </div>
    );
  }

  if (authState === 'checking') {
    return (
      <div className="kitchen-orders-page">
        <div className="loading-container">
          <div className="loading-spinner"></div>
          <p>Checking PIN...</p>
        </div>
      </div>
    );
  }

  if (authState === 'unauthorized') {
    return (
      <div className="kitchen-orders-page">
        <div className="pin-form-container">
          <h1 className="pin-form-title">Kitchen – Enter PIN</h1>
          <form onSubmit={handleVerifyPin} className="pin-form">
            <div className="pin-input-wrapper">
              <input
                type="password"
                inputMode="numeric"
                value={pin}
                onChange={handlePinChange}
                placeholder="Enter 6-digit PIN"
                className="pin-input"
                maxLength={6}
                autoFocus
                disabled={isVerifying}
              />
            </div>
            {error && <div className="error-message">{error}</div>}
            <button
              type="submit"
              className="verify-button"
              disabled={isVerifying || pin.length !== 6}
            >
              {isVerifying ? 'Verifying...' : 'Verify'}
            </button>
          </form>
        </div>
      </div>
    );
  }

  // authState === 'authorized'
  return (
    <div className="kitchen-orders-page">
      <KitchenOrdersList branchId={branchIdNum} onError={handleOrdersError} />
    </div>
  );
}

