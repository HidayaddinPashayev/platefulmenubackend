package com.Plateful.Plateful.modules.order.application;

import com.Plateful.Plateful.dto.OrderLogResponseDTO;
import com.Plateful.Plateful.entity.OrderLog;
import com.Plateful.Plateful.modules.order.domain.port.OrderLogRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderLogQueryApplicationServiceImpl implements OrderLogApplicationService {

    @Autowired
    private OrderLogRepositoryPort orderLogRepository;

    @Override
    public List<OrderLogResponseDTO> getOrderLogs(Long orderId) {
        List<OrderLog> logs = orderLogRepository.findByOrderId(orderId);
        return logs.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    private OrderLogResponseDTO convertToResponseDTO(OrderLog log) {
        OrderLogResponseDTO dto = new OrderLogResponseDTO();
        dto.setId(log.getId());
        dto.setOrderId(log.getOrderId());
        dto.setChangedBy(log.getChangedBy());
        dto.setPreviousStatus(log.getPreviousStatus());
        dto.setNewStatus(log.getNewStatus());
        dto.setTimestamp(log.getTimestamp());
        dto.setNotes(log.getNotes());
        return dto;
    }
}

