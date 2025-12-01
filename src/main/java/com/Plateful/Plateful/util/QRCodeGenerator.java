package com.Plateful.Plateful.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Utility class for generating QR codes dynamically
 * Uses ZXing library to create QR code images
 */
@Component
public class QRCodeGenerator {

    private static final int QR_CODE_WIDTH = 300;
    private static final int QR_CODE_HEIGHT = 300;

    /**
     * Generate QR code as byte array (PNG format)
     * @param text The text/URL to encode in QR code
     * @return byte array containing PNG image
     */
    public byte[] generateQRCode(String text) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, QR_CODE_WIDTH, QR_CODE_HEIGHT);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    /**
     * Generate QR code URL for restaurant table
     * Format: https://plateful.app/order?restId={restId}&tableId={tableId}
     */
    public String generateQRCodeUrl(Long restaurantId, Long tableId) {
        return String.format("https://plateful.app/order?restId=%d&tableId=%d", restaurantId, tableId);
    }
}

