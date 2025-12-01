package com.Plateful.Plateful.modules.qr.web;

import com.Plateful.Plateful.modules.qr.application.QRApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qr")
public class QRWebController {

    @Autowired
    private QRApplicationService qrService;

    @GetMapping("/{restId}/{tableId}")
    public ResponseEntity<byte[]> generateQRCode(
            @PathVariable("restId") Long restaurantId,
            @PathVariable("tableId") Long tableId) {

        byte[] qrCode = qrService.generateTableQRCode(restaurantId, tableId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentLength(qrCode.length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(qrCode);
    }
}
