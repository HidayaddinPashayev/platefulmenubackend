package com.Plateful.Plateful.modules.table.application;

import com.Plateful.Plateful.dto.CreateTableRequest;
import com.Plateful.Plateful.dto.TableDTO;

import java.util.List;

public interface TableApplicationService {
    List<TableDTO> getTablesByRestaurantId(Long restaurantId);

    TableDTO getTableById(Long tableId);
    
    TableDTO createTable(CreateTableRequest request);
    
    TableDTO updateTable(Long tableId, CreateTableRequest request);
    
    void deleteTable(Long tableId);
}
