package com.Plateful.Plateful.modules.menu.application;

import com.Plateful.Plateful.dto.CreateMenuItemRequest;
import com.Plateful.Plateful.dto.MenuItemDTO;
import com.Plateful.Plateful.dto.UpdateMenuItemRequest;

import java.util.List;

public interface MenuApplicationService {
    /**
     * Get available menu items (public endpoint - no auth required)
     */
    List<MenuItemDTO> getAvailableMenuItems(Long restaurantId);

    /**
     * Get all menu items for a restaurant (admin only)
     */
    List<MenuItemDTO> getAllMenuItems(Long restaurantId);

    /**
     * Create a new menu item (admin only)
     */
    MenuItemDTO createMenuItem(CreateMenuItemRequest request, Long requesterRestaurantId);

    /**
     * Update an existing menu item (admin only)
     */
    MenuItemDTO updateMenuItem(Long menuItemId, UpdateMenuItemRequest request, Long requesterRestaurantId);

    /**
     * Delete a menu item (admin only)
     */
    void deleteMenuItem(Long menuItemId, Long requesterRestaurantId);

    /**
     * Get a single menu item by ID (public endpoint - no auth required)
     */
    MenuItemDTO getMenuItemById(Long menuItemId);
}
