package com.Plateful.Plateful.modules.restaurant.web;

import com.Plateful.Plateful.dto.CreateRestaurantRequest;
import com.Plateful.Plateful.dto.RestaurantDTO;
import com.Plateful.Plateful.dto.UpdateRestaurantRequest;
import com.Plateful.Plateful.modules.restaurant.application.RestaurantApplicationService;
import com.Plateful.Plateful.util.RequestContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantWebController {

    @Autowired
    private RestaurantApplicationService restaurantService;

    @PostMapping
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<RestaurantDTO> create(@Valid @RequestBody CreateRestaurantRequest request) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(restaurantService.createRestaurant(request, role, restId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantDTO> get(@PathVariable Long id) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(restaurantService.getRestaurant(id, role, restId));
    }

    @GetMapping
    public ResponseEntity<List<RestaurantDTO>> list() {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(restaurantService.listRestaurants(role, restId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<RestaurantDTO> update(@PathVariable Long id, @RequestBody UpdateRestaurantRequest request) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, request, role, restId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        restaurantService.deleteRestaurant(id, role, restId);
        return ResponseEntity.noContent().build();
    }
}

