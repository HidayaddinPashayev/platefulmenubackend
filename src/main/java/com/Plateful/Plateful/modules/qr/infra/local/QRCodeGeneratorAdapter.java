package com.Plateful.Plateful.modules.qr.infra.local;

import com.Plateful.Plateful.modules.qr.domain.port.QRCodePort;
import com.Plateful.Plateful.util.QRCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class QRCodeGeneratorAdapter implements QRCodePort {

    @Autowired
    private QRCodeGenerator qrCodeGenerator;

    @Override
    public byte[] generateForUrl(String url) {
        try {
            return qrCodeGenerator.generateQRCode(url);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code: " + e.getMessage(), e);
        }
    }

    @Override
    public String generateUrl(Long restaurantId, Long tableId) {
        return qrCodeGenerator.generateQRCodeUrl(restaurantId, tableId);
    }
}
