package com.Plateful.Plateful.modules.table.application;

import com.Plateful.Plateful.dto.CreateTableRequest;
import com.Plateful.Plateful.dto.TableDTO;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.exception.UnauthorizedException;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.util.RequestContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TableApplicationServiceImpl implements TableApplicationService {

    private final TableRepositoryPort tableRepository;

    @Override
    public List<TableDTO> getTablesByRestaurantId(Long restaurantId) {
        Long tokenRestaurantId = RequestContext.getRestaurantId();
        String role = RequestContext.getRole();
        if (role != null && !"ROLE_SUPERADMIN".equals(role) && tokenRestaurantId != null
                && !restaurantId.equals(tokenRestaurantId)) {
            return List.of();
        }
        List<TableEntity> tables = tableRepository.findByRestaurantId(restaurantId);
        return tables.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TableDTO getTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
    }

    @Override
    public TableDTO createTable(CreateTableRequest request) {
        String role = RequestContext.getRole();
        if (role == null || (!"ROLE_SUPERADMIN".equals(role) && !"ROLE_ADMIN".equals(role))) {
            throw new UnauthorizedException("Only ADMIN and SUPERADMIN can create tables");
        }

        Long requesterRestaurantId = RequestContext.getRestaurantId();
        if (requesterRestaurantId != null && !requesterRestaurantId.equals(request.getRestaurantId())) {
            throw new BadRequestException("Cannot create table for different restaurant");
        }

        TableEntity table = new TableEntity();
        table.setRestaurantId(request.getRestaurantId());
        table.setBranchId(request.getBranchId());
        table.setName(request.getName());
        table.setSeatCount(request.getSeatCount());
        table.setTableNumber(request.getTableNumber());
        table.setIsActive(true);
        
        // Generate QR code: branchId_tableId (will be set after save)
        table = tableRepository.save(table);
        String qrCode = request.getBranchId() + "_" + table.getId();
        table.setQrCode(qrCode);
        table = tableRepository.save(table);

        return toDTO(table);
    }

    @Override
    public TableDTO updateTable(Long tableId, CreateTableRequest request) {
        String role = RequestContext.getRole();
        if (role == null || (!"ROLE_SUPERADMIN".equals(role) && !"ROLE_ADMIN".equals(role))) {
            throw new UnauthorizedException("Only ADMIN and SUPERADMIN can update tables");
        }

        TableEntity table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));

        Long requesterRestaurantId = RequestContext.getRestaurantId();
        if (requesterRestaurantId != null && !requesterRestaurantId.equals(table.getRestaurantId())) {
            throw new BadRequestException("Cannot update table from different restaurant");
        }

        table.setName(request.getName());
        table.setSeatCount(request.getSeatCount());
        if (request.getTableNumber() != null) {
            table.setTableNumber(request.getTableNumber());
        }
        table = tableRepository.save(table);

        return toDTO(table);
    }

    @Override
    public void deleteTable(Long tableId) {
        String role = RequestContext.getRole();
        if (role == null || (!"ROLE_SUPERADMIN".equals(role) && !"ROLE_ADMIN".equals(role))) {
            throw new UnauthorizedException("Only ADMIN and SUPERADMIN can delete tables");
        }

        TableEntity table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));

        Long requesterRestaurantId = RequestContext.getRestaurantId();
        if (requesterRestaurantId != null && !requesterRestaurantId.equals(table.getRestaurantId())) {
            throw new BadRequestException("Cannot delete table from different restaurant");
        }

        // Soft delete - mark as inactive
        table.setIsActive(false);
        tableRepository.save(table);
    }

    private TableDTO toDTO(TableEntity table) {
        return new TableDTO(
                table.getId(),
                table.getRestaurantId(),
                table.getBranchId(),
                table.getName(),
                table.getTableNumber(),
                table.getQrCode(),
                table.getIsActive(),
                table.getSeatCount());
    }
}
