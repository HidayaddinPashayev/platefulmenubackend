package com.Plateful.Plateful.modules.admin.web;

import com.Plateful.Plateful.dto.UpdateUserRequest;
import com.Plateful.Plateful.dto.UserDTO;
import com.Plateful.Plateful.modules.admin.application.AdminApplicationService;
import com.Plateful.Plateful.modules.user.application.UserApplicationService;
import com.Plateful.Plateful.util.RequestContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AdminWebController {

    @Autowired
    private AdminApplicationService adminService;

    @Autowired
    private UserApplicationService userService;

    @GetMapping("/admin/reports")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Map<String, Object>> getReports() {
        return ResponseEntity.ok(adminService.getReports());
    }

    /**
     * Update an ADMIN user (SUPERADMIN only)
     * Note: adminId is the username
     */
    @PutMapping("/admins/{adminId}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<UserDTO> updateAdmin(@PathVariable String adminId, @RequestBody UpdateUserRequest request) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        return ResponseEntity.ok(userService.updateUser(adminId, request, role, restId));
    }

    /**
     * Delete an ADMIN user (SUPERADMIN only)
     * Note: adminId is the username
     */
    @DeleteMapping("/admins/{adminId}")
    @PreAuthorize("hasRole('SUPERADMIN')")
    public ResponseEntity<Void> deleteAdmin(@PathVariable String adminId) {
        String role = RequestContext.getRole();
        Long restId = RequestContext.getRestaurantId();
        userService.deleteUser(adminId, role, restId);
        return ResponseEntity.noContent().build();
    }
}
