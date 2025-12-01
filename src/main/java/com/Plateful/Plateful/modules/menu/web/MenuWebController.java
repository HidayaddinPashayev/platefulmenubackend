package com.Plateful.Plateful.modules.menu.web;

import com.Plateful.Plateful.dto.CreateMenuItemRequest;
import com.Plateful.Plateful.dto.MenuItemDTO;
import com.Plateful.Plateful.dto.UpdateMenuItemRequest;
import com.Plateful.Plateful.modules.menu.application.MenuApplicationService;
import com.Plateful.Plateful.util.RequestContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menu")
public class MenuWebController {

    private final MenuApplicationService menuService;

    /**
     * Public endpoint: Get available menu items for a restaurant
     */
    @GetMapping
    public ResponseEntity<List<MenuItemDTO>> getMenu(@RequestParam("restId") Long restaurantId) {
        List<MenuItemDTO> menuItems = menuService.getAvailableMenuItems(restaurantId);
        return ResponseEntity.ok(menuItems);
    }

    /**
     * Public endpoint: Get a single menu item by ID
     */
    @GetMapping("/{menuItemId}")
    public ResponseEntity<MenuItemDTO> getMenuItem(@PathVariable Long menuItemId) {
        MenuItemDTO menuItem = menuService.getMenuItemById(menuItemId);
        return ResponseEntity.ok(menuItem);
    }

    /**
     * Admin only: Get all menu items (including unavailable) for a restaurant
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<List<MenuItemDTO>> getAllMenuItems(@RequestParam("restId") Long restaurantId) {
        List<MenuItemDTO> menuItems = menuService.getAllMenuItems(restaurantId);
        return ResponseEntity.ok(menuItems);
    }

    /**
     * Admin only: Create a new menu item
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<MenuItemDTO> createMenuItem(@Valid @RequestBody CreateMenuItemRequest request) {
        Long requesterRestaurantId = RequestContext.getRestaurantId();
        MenuItemDTO menuItem = menuService.createMenuItem(request, requesterRestaurantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItem);
    }

    /**
     * Admin only: Update an existing menu item
     */
    @PutMapping("/{menuItemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<MenuItemDTO> updateMenuItem(
            @PathVariable Long menuItemId,
            @Valid @RequestBody UpdateMenuItemRequest request) {
        Long requesterRestaurantId = RequestContext.getRestaurantId();
        MenuItemDTO menuItem = menuService.updateMenuItem(menuItemId, request, requesterRestaurantId);
        return ResponseEntity.ok(menuItem);
    }

    /**
     * Admin only: Delete (mark as unavailable) a menu item
     */
    @DeleteMapping("/{menuItemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long menuItemId) {
        Long requesterRestaurantId = RequestContext.getRestaurantId();
        menuService.deleteMenuItem(menuItemId, requesterRestaurantId);
        return ResponseEntity.noContent().build();
    }
}
