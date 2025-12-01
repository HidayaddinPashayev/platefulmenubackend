import { BrowserRouter, Routes, Route } from 'react-router-dom';
import KitchenOrdersPage from './pages/KitchenOrdersPage';

/**
 * Example App.tsx showing how to configure the kitchen route.
 * 
 * IMPORTANT: Remove any separate /kitchen/pin route if it exists.
 * The PIN form is now integrated into /kitchen/restaurant/:branchId/orders.
 */
function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Kitchen Display System - Single route handles both PIN and orders */}
        <Route
          path="/kitchen/restaurant/:branchId/orders"
          element={<KitchenOrdersPage />}
        />
        
        {/* Add your other routes here */}
        {/* <Route path="/" element={<HomePage />} /> */}
        {/* <Route path="/admin" element={<AdminPage />} /> */}
      </Routes>
    </BrowserRouter>
  );
}

export default App;

