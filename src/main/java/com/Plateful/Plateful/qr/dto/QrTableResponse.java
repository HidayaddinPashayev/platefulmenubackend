package com.Plateful.Plateful.qr.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for QR code generation.
 * Frontend expects: { qrUrl, qrImageBase64 }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QrTableResponse {
    private String qrUrl;
    private String qrImageBase64;
}
