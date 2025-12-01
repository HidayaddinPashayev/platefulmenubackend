package com.Plateful.Plateful.modules.qr.domain.port;

public interface QRCodePort {
    byte[] generateForUrl(String url);

    String generateUrl(Long restaurantId, Long tableId);
}
