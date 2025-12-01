package com.Plateful.Plateful.modules.waiter.application;

import com.Plateful.Plateful.dto.OrderResponseDTO;
import com.Plateful.Plateful.dto.UpdateOrderStatusRequest;
import com.Plateful.Plateful.modules.order.application.OrderApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WaiterApplicationServiceImpl implements WaiterApplicationService {

    @Autowired
    private OrderApplicationService orderService;

    @Override
    public List<OrderResponseDTO> getOrders(Long branchId) {
        // Get all PREPARED_WAITING orders for the branch
        return orderService.getOrdersByBranchIdAndStatus(branchId, "PREPARED_WAITING");
    }

    @Override
    public OrderResponseDTO serveOrder(Long orderId) {
        // Change status from PREPARED_WAITING to SERVED
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("SERVED");
        request.setNotes("Order served to table");
        return orderService.updateOrderStatus(orderId, request);
    }
}

