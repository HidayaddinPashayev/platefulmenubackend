package com.Plateful.Plateful.modules.superadmin.dto;

public record TopMenuItemDTO(
        Long menuItemId,
        String menuItemName,
        long quantitySold,
        long revenueCents) {
}
