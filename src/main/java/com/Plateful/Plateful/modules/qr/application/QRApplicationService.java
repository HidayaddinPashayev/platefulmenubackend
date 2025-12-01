package com.Plateful.Plateful.modules.qr.application;

public interface QRApplicationService {
    byte[] generateTableQRCode(Long restaurantId, Long tableId);
}
