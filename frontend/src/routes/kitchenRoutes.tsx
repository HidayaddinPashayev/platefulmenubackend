import { Route } from 'react-router-dom';
import KitchenOrdersPage from '../pages/KitchenOrdersPage';

/**
 * Kitchen routes configuration.
 * 
 * Usage in your main router (e.g., App.tsx or router.tsx):
 * 
 * import { kitchenRoutes } from './routes/kitchenRoutes';
 * 
 * <Routes>
 *   {kitchenRoutes}
 *   {/* other routes */}
 * </Routes>
 * 
 * Or directly:
 * 
 * <Route path="/kitchen/restaurant/:branchId/orders" element={<KitchenOrdersPage />} />
 */
export const kitchenRoutes = (
  <Route
    path="/kitchen/restaurant/:branchId/orders"
    element={<KitchenOrdersPage />}
  />
);

