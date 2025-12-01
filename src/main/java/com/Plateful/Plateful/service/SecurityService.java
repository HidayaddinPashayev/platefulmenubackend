package com.Plateful.Plateful.service;

import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Security service for permission evaluation and access control.
 * Used in @PreAuthorize annotations for method-level security.
 */
@Service("security")
public class SecurityService {

    @Autowired
    private UserRepositoryPort userRepository;

    @Autowired
    private BranchRepositoryPort branchRepository;

    /**
     * Check if the current user can manage the target user.
     * Role hierarchy: SUPERADMIN > ADMIN > WAITER
     */
    public boolean canManageUser(Long managerUserId, Long targetUserId) {
        if (managerUserId == null || targetUserId == null) {
            return false;
        }

        User manager = findUserById(managerUserId);
        User target = findUserById(targetUserId);

        if (manager == null || target == null) {
            return false;
        }

        String managerRole = manager.getRole();
        String targetRole = target.getRole();

        // SUPERADMIN can manage anyone
        if ("ROLE_SUPERADMIN".equals(managerRole)) {
            return true;
        }

        // ADMIN can only manage WAITERS
        if ("ROLE_ADMIN".equals(managerRole)) {
            return "ROLE_WAITER".equals(targetRole) && 
                   manager.getBranchId() != null && 
                   manager.getBranchId().equals(target.getBranchId());
        }

        // WAITERS cannot manage anyone
        return false;
    }

    /**
     * Check if the current user has permission to access a branch.
     * SUPERADMIN can access any branch in their restaurant.
     * ADMIN can only access their own branch.
     */
    public boolean branchPermission(Long branchId) {
        if (branchId == null) {
            return false;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        // Multi-tenant: SecurityContext stores email as username
        String email = auth.getName(); // This is actually email in multi-tenant architecture
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        User user = normalizedEmail != null 
            ? userRepository.findByEmail(normalizedEmail).orElse(null)
            : null;

        if (user == null) {
            return false;
        }

        String role = user.getRole();

        // SUPERADMIN can access any branch in their restaurant
        if ("ROLE_SUPERADMIN".equals(role)) {
            Branch branch = branchRepository.findById(branchId).orElse(null);
            if (branch == null) {
                return false;
            }
            return user.getRestaurantId() != null && 
                   user.getRestaurantId().equals(branch.getRestaurantId());
        }

        // ADMIN can only access their own branch
        if ("ROLE_ADMIN".equals(role)) {
            return user.getBranchId() != null && user.getBranchId().equals(branchId);
        }

        // WAITERS cannot access branch management
        return false;
    }

    /**
     * Helper method to find user by ID
     */
    private User findUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userRepository.findAll().stream()
                .filter(u -> userId.equals(u.getId()))
                .findFirst()
                .orElse(null);
    }
}

