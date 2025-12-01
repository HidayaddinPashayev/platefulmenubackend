package com.Plateful.Plateful.modules.table.web;

import com.Plateful.Plateful.dto.CreateTableRequest;
import com.Plateful.Plateful.dto.TableDTO;
import com.Plateful.Plateful.modules.table.application.TableApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TableWebController {

    private final TableApplicationService tableService;

    @GetMapping
    public ResponseEntity<List<TableDTO>> getTables(@RequestParam("restId") Long restaurantId) {
        List<TableDTO> tables = tableService.getTablesByRestaurantId(restaurantId);
        return ResponseEntity.ok(tables);
    }

    @GetMapping("/{tableId}")
    public ResponseEntity<TableDTO> getTable(@PathVariable Long tableId) {
        TableDTO table = tableService.getTableById(tableId);
        return ResponseEntity.ok(table);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<TableDTO> createTable(@Valid @RequestBody CreateTableRequest request) {
        TableDTO table = tableService.createTable(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(table);
    }

    @PutMapping("/{tableId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<TableDTO> updateTable(@PathVariable Long tableId, @Valid @RequestBody CreateTableRequest request) {
        TableDTO table = tableService.updateTable(tableId, request);
        return ResponseEntity.ok(table);
    }

    @DeleteMapping("/{tableId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<Void> deleteTable(@PathVariable Long tableId) {
        tableService.deleteTable(tableId);
        return ResponseEntity.noContent().build();
    }
}
