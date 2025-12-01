package com.Plateful.Plateful.qr.service;

import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.qr.dto.QrTableResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * QR Service - Business logic for QR code generation.
 * MISSING SERVICE CREATED:
 * - Generate QR URL and base64 image for table
 */
@Service
@RequiredArgsConstructor
public class QrService {

    private final BranchRepositoryPort branchRepository;
    private final TableRepositoryPort tableRepository;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    /**
     * Generate QR code for a table.
     * Validates branch and table exist, and table belongs to branch.
     * Returns QR URL and base64 encoded image.
     */
    public QrTableResponse generateQr(Long branchId, Long tableId) {
        // Validate branch exists
        branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + branchId));

        // Validate table exists
        TableEntity table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found: " + tableId));

        // Validate table belongs to branch
        if (!table.getBranchId().equals(branchId)) {
            throw new BadRequestException("Table " + tableId + " does not belong to branch " + branchId);
        }

        // Generate QR URL that matches the customer-facing frontend route
        String qrUrl = frontendUrl + "/table/" + tableId + "?branchId=" + branchId;

        // Generate QR code image (simplified - in production use a QR library like
        // ZXing)
        // For now, return a placeholder base64 image
        String qrImageBase64 = generateQrImageBase64(qrUrl);

        return new QrTableResponse(qrUrl, qrImageBase64);
    }

    /**
     * Generate QR code image as base64.
     * In production, use a library like com.google.zxing to generate actual QR
     * codes.
     * 
     * @param qrUrl The URL to encode in the QR code
     * @return Base64 encoded QR code image
     */
    private String generateQrImageBase64(String qrUrl) {
        // Placeholder: In production, use ZXing or similar library
        // For now, return a simple base64 placeholder
        // Example: Use ZXing library
        // QRCodeWriter qrCodeWriter = new QRCodeWriter();
        // BitMatrix bitMatrix = qrCodeWriter.encode(qrUrl, BarcodeFormat.QR_CODE, 200,
        // 200);
        // Convert to base64 PNG image

        // Placeholder implementation
        return "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==";
    }
}
