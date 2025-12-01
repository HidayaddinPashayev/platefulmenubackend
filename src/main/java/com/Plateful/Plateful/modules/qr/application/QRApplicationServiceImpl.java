package com.Plateful.Plateful.modules.qr.application;

import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.qr.domain.port.QRCodePort;
import com.Plateful.Plateful.modules.qr.domain.port.RestaurantReadPort;
import com.Plateful.Plateful.modules.qr.domain.port.TableReadPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class QRApplicationServiceImpl implements QRApplicationService {

    @Autowired
    private QRCodePort qrCodePort;

    @Autowired
    private RestaurantReadPort restaurantReadPort;

    @Autowired
    private TableReadPort tableReadPort;

    @Override
    public byte[] generateTableQRCode(Long restaurantId, Long tableId) {
        restaurantReadPort.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        var table = tableReadPort.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
        if (!table.getRestaurantId().equals(restaurantId)) {
            throw new BadRequestException("Table does not belong to the specified restaurant");
        }

        String url = qrCodePort.generateUrl(restaurantId, tableId);
        return qrCodePort.generateForUrl(url);
    }
}
