package com.Plateful.Plateful.modules.menu.application;

import com.Plateful.Plateful.dto.CreateMenuItemRequest;
import com.Plateful.Plateful.dto.MenuItemDTO;
import com.Plateful.Plateful.dto.UpdateMenuItemRequest;
import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuApplicationServiceImpl implements MenuApplicationService {

    @Autowired
    private MenuItemRepositoryPort menuItemRepository;

    @Override
    public List<MenuItemDTO> getAvailableMenuItems(Long restaurantId) {
        List<MenuItem> menuItems = menuItemRepository.findByRestaurantIdAndIsAvailable(restaurantId, true);
        return toDTOs(menuItems);
    }

    @Override
    public List<MenuItemDTO> getAllMenuItems(Long restaurantId) {
        List<MenuItem> menuItems = menuItemRepository.findByRestaurantId(restaurantId);
        return toDTOs(menuItems);
    }

    @Override
    public MenuItemDTO createMenuItem(CreateMenuItemRequest request, Long requesterRestaurantId) {
        // Validate that requester's restaurant matches the menu item's restaurant
        if (requesterRestaurantId != null && !requesterRestaurantId.equals(request.getRestaurantId())) {
            throw new BadRequestException("Cannot create menu item for a different restaurant");
        }

        MenuItem menuItem = new MenuItem();
        menuItem.setRestaurantId(request.getRestaurantId());
        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPriceCents(request.getPriceCents());
        menuItem.setCategory(request.getCategory());
        menuItem.setIsAvailable(request.getIsAvailable() != null ? request.getIsAvailable() : true);
        menuItem.setId(System.currentTimeMillis()); // Generate ID

        menuItem = menuItemRepository.save(menuItem);
        return toDTO(menuItem);
    }

    @Override
    public MenuItemDTO updateMenuItem(Long menuItemId, UpdateMenuItemRequest request, Long requesterRestaurantId) {
        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + menuItemId));

        // Validate that requester's restaurant matches the menu item's restaurant
        if (requesterRestaurantId != null && !requesterRestaurantId.equals(menuItem.getRestaurantId())) {
            throw new BadRequestException("Cannot update menu item from a different restaurant");
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            menuItem.setName(request.getName());
        }
        if (request.getDescription() != null) {
            menuItem.setDescription(request.getDescription());
        }
        if (request.getPriceCents() != null) {
            menuItem.setPriceCents(request.getPriceCents());
        }
        if (request.getCategory() != null) {
            menuItem.setCategory(request.getCategory());
        }
        if (request.getIsAvailable() != null) {
            menuItem.setIsAvailable(request.getIsAvailable());
        }

        menuItem = menuItemRepository.save(menuItem);
        return toDTO(menuItem);
    }

    @Override
    public void deleteMenuItem(Long menuItemId, Long requesterRestaurantId) {
        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + menuItemId));

        // Validate that requester's restaurant matches the menu item's restaurant
        if (requesterRestaurantId != null && !requesterRestaurantId.equals(menuItem.getRestaurantId())) {
            throw new BadRequestException("Cannot delete menu item from a different restaurant");
        }

        // Note: Firebase repository may need a delete method, or we can mark as unavailable
        // For now, we'll mark as unavailable instead of deleting
        menuItem.setIsAvailable(false);
        menuItemRepository.save(menuItem);
    }

    @Override
    public MenuItemDTO getMenuItemById(Long menuItemId) {
        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with ID: " + menuItemId));
        return toDTO(menuItem);
    }

    private List<MenuItemDTO> toDTOs(List<MenuItem> menuItems) {
        return menuItems.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private MenuItemDTO toDTO(MenuItem menuItem) {
        return new MenuItemDTO(
                menuItem.getId(),
                menuItem.getRestaurantId(),
                menuItem.getName(),
                menuItem.getDescription(),
                menuItem.getPriceCents(),
                menuItem.getCategory(),
                menuItem.getIsAvailable());
    }
}
