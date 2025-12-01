package com.Plateful.Plateful.modules.orderlog.application;

import com.Plateful.Plateful.entity.OrderLog;
import com.Plateful.Plateful.modules.order.domain.OrderStatus;
import com.Plateful.Plateful.modules.order.domain.port.OrderLogRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class OrderLogApplicationServiceImpl implements OrderLogApplicationService {

    @Autowired
    private OrderLogRepositoryPort orderLogRepository;

    @Override
    public void logStatusChange(Long orderId,
            OrderStatus previousStatus,
            OrderStatus newStatus,
            String changedBy,
            String notes) {
        OrderLog log = new OrderLog();
        log.setOrderId(orderId);
        log.setPreviousStatus(previousStatus != null ? previousStatus.name() : null);
        log.setNewStatus(newStatus != null ? newStatus.name() : null);
        log.setChangedBy(changedBy);
        log.setNotes(notes);
        log.setTimestamp(Instant.now());
        orderLogRepository.save(log);
    }
}
