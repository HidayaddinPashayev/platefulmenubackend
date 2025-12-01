package com.Plateful.Plateful.qr.web;

import com.Plateful.Plateful.qr.dto.QrTableResponse;
import com.Plateful.Plateful.qr.service.QrService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * QR Controller - Public endpoint for QR code generation.
 * Endpoint is permitAll() in SecurityConfig.
 * 
 * MISSING ENDPOINT CREATED:
 * - GET /api/qr/table/{branchId}/{tableId}
 */
@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
public class QrController {

    private final QrService qrService;

    /**
     * Generate QR code for a table.
     * Frontend: GET /api/qr/table/{branchId}/{tableId}
     * Returns: { qrUrl, qrImageBase64 }
     */
    @GetMapping("/table/{branchId}/{tableId}")
    public ResponseEntity<QrTableResponse> generateQr(
            @PathVariable Long branchId,
            @PathVariable Long tableId) {
        QrTableResponse response = qrService.generateQr(branchId, tableId);
        return ResponseEntity.ok(response);
    }
}
