package com.Plateful.Plateful.modules.user.application;

import com.Plateful.Plateful.dto.CreateUserRequest;
import com.Plateful.Plateful.dto.UpdateUserRequest;
import com.Plateful.Plateful.dto.UserDTO;
import com.Plateful.Plateful.entity.SalaryPeriod;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.modules.auth.domain.port.PasswordHasherPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class UserApplicationServiceImpl implements UserApplicationService {

    @Autowired
    private UserRepositoryPort userRepository;

    @Autowired
    private PasswordHasherPort passwordHasher;

    private boolean isSuperAdmin(String role) {
        return "ROLE_SUPERADMIN".equals(role);
    }

    private boolean isAdmin(String role) {
        return "ROLE_ADMIN".equals(role);
    }

    /**
     * Check if a role is a staff role (non-admin, non-superadmin).
     * Staff roles include: ROLE_WAITER, ROLE_KITCHEN, ROLE_CASHIER, etc.
     */
    private boolean isStaffRole(String role) {
        if (role == null) {
            return false;
        }
        return !"ROLE_SUPERADMIN".equals(role) && !"ROLE_ADMIN".equals(role);
    }

    @Override
    public UserDTO createUser(CreateUserRequest request, String requesterRole, Long requesterRestaurantId) {
        // Normalize email
        String normalizedEmail = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : null;
        if (normalizedEmail == null || normalizedEmail.isEmpty()) {
            throw new BadRequestException("Email is required");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email already exists");
        }

        String role = request.getRole();
        boolean isAdminRole = "ROLE_SUPERADMIN".equals(role) || "ROLE_ADMIN".equals(role);

        // MULTI-TENANT VALIDATION: SUPERADMIN must have restaurantId
        if ("ROLE_SUPERADMIN".equals(role)) {
            if (request.getRestaurantId() == null) {
                throw new BadRequestException("Restaurant ID is required for SUPERADMIN role");
            }
            // MULTI-TENANT RULE: Prevent superadmin from having multiple restaurants
            // Check if this superadmin already has a different restaurantId
            userRepository.findByEmail(normalizedEmail).ifPresent(existingUser -> {
                if (existingUser.getRestaurantId() != null
                        && !existingUser.getRestaurantId().equals(request.getRestaurantId())) {
                    throw new BadRequestException(
                            "Superadmin already has a restaurant assigned. Superadmins can only own one restaurant.");
                }
            });
        }

        // MULTI-TENANT VALIDATION: ADMIN must have restaurantId and branchId
        if ("ROLE_ADMIN".equals(role)) {
            if (request.getRestaurantId() == null) {
                throw new BadRequestException("Restaurant ID is required for ADMIN role");
            }
            if (request.getBranchId() == null) {
                throw new BadRequestException("Branch ID is required for ADMIN role");
            }
        }

        // BUSINESS RULE: Password validation
        // - ROLE_SUPERADMIN and ROLE_ADMIN: password REQUIRED
        // - All other roles: password MUST be null/not provided (STAFF cannot log in)
        // if (isAdminRole) {
        // if (request.getPassword() == null || request.getPassword().isBlank()) {
        // throw new BadRequestException("Password is required for ROLE_SUPERADMIN and
        // ROLE_ADMIN");
        // }
        // } else {
        // if (request.getPassword() != null && !request.getPassword().isBlank()) {
        // throw new BadRequestException("Password cannot be provided for non-admin
        // roles. Only ROLE_SUPERADMIN and ROLE_ADMIN can have passwords.");
        // }
        // }
        //
        // // Authorization rules:
        // // - Public registration is NOT allowed in multi-tenant architecture
        // // - Superadmin can create ADMIN and STAFF in their restaurant
        // // - Admin can only create STAFF (WAITER, KITCHEN) in their own branch
        // if (requesterRole == null) {
        // // Multi-tenant: No public registration - use Plateful internal admin instead
        // throw new BadRequestException("Public registration is not allowed. Users must
        // be created by Plateful internal admin or restaurant superadmin.");
        // } else if (isSuperAdmin(requesterRole)) {
        // // MULTI-TENANT: Superadmin can only create users for their own restaurant
        // if (requesterRestaurantId != null &&
        // !requesterRestaurantId.equals(request.getRestaurantId())) {
        // throw new BadRequestException("Superadmin can only create users for their own
        // restaurant");
        // }
        // // Superadmin cannot create another superadmin
        // if ("ROLE_SUPERADMIN".equals(role)) {
        // throw new BadRequestException("Superadmins can only be created by Plateful
        // internal admin");
        // }
        // // BUSINESS RULE: SUPERADMIN cannot create staff (only ADMIN can create
        // staff)
        // if (isStaffRole(role)) {
        // throw new BadRequestException("Superadmins cannot create staff. Only ADMIN
        // can create staff members.");
        // }
        // } else if (isAdmin(requesterRole)) {
        // // BUSINESS RULE: ADMIN cannot create another ADMIN user - only SUPERADMIN
        // can create ADMIN
        // if ("ROLE_ADMIN".equals(role)) {
        // throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admins cannot create
        // other admin users. Only SUPERADMIN can create admin accounts.");
        // }
        // // MULTI-TENANT: Admin can only create STAFF in their own branch
        // if (!isStaffRole(role)) {
        // throw new BadRequestException("Admins can only create staff members (WAITER,
        // KITCHEN, CASHIER, etc.)");
        // }
        //
        // // BUSINESS RULE: Validate staff fields are provided
        // if (request.getPhoneNumber() == null || request.getPhoneNumber().isBlank()) {
        // throw new BadRequestException("Phone number is required for staff members");
        // }
        // if (request.getSalaryAmount() == null || request.getSalaryAmount() <= 0) {
        // throw new BadRequestException("Salary amount must be greater than 0 for staff
        // members");
        // }
        // if (request.getSalaryPeriod() == null) {
        // throw new BadRequestException("Salary period (DAILY, WEEKLY, or MONTHLY) is
        // required for staff members");
        // }
        // if (requesterRestaurantId != null &&
        // !requesterRestaurantId.equals(request.getRestaurantId())) {
        // throw new BadRequestException("Admins can only create users for their
        // restaurant");
        // }
        // // Validate that non-admin users belong to admin's branch
        // if (isNonAdminRole && request.getBranchId() == null) {
        // // Use admin's branchId if not provided
        // String requesterEmail =
        // SecurityContextHolder.getContext().getAuthentication().getName();
        // User requester = userRepository.findByEmail(requesterEmail).orElse(null);
        // if (requester != null && requester.getBranchId() != null) {
        // request.setBranchId(requester.getBranchId());
        // } else {
        // throw new BadRequestException("BranchId is required for " + role + " role");
        // }
        // }
        // // Ensure non-admin users belong to admin's restaurant and branch
        // if (isNonAdminRole && requesterRestaurantId != null) {
        // request.setRestaurantId(requesterRestaurantId);
        // }
        // } else {
        // throw new BadRequestException("Not allowed to create users");
        // }

        User user = new User();
        user.setEmail(normalizedEmail);

        // Set password ONLY for admin roles
        if (isAdminRole) {
            user.setPasswordHash(passwordHasher.encode(request.getPassword()));
        } else {
            // Non-admin roles (STAFF) MUST have null passwordHash (cannot log in)
            user.setPasswordHash(null);
        }

        user.setRole(role);
        user.setRestaurantId(request.getRestaurantId());
        user.setBranchId(request.getBranchId());

        applyInitialNameFields(user, request.getFullName(), request.getFirstName(), request.getLastName());

        // BUSINESS RULE: Set staff-specific fields for staff members
        if (isStaffRole(role)) {
            user.setPhoneNumber(request.getPhoneNumber());
            user.setSalaryAmount(request.getSalaryAmount());
            user.setSalaryPeriod(request.getSalaryPeriod());
        } else {
            // Non-staff roles should not have staff fields
            user.setPhoneNumber(null);
            user.setSalaryAmount(null);
            user.setSalaryPeriod(null);
        }

        // Set user ID to timestamp for consistency
        user.setId(System.currentTimeMillis());

        // For ADMIN, WAITER, and KITCHEN, branchId is required
        if (("ROLE_ADMIN".equals(role) || isStaffRole(role))
                && user.getBranchId() == null) {
            throw new BadRequestException("BranchId is required for " + role + " role");
        }

        // MULTI-TENANT VALIDATION: Verify 1-to-1 superadmin-restaurant relationship
        if ("ROLE_SUPERADMIN".equals(role)) {
            // Check if restaurant already has a superadmin
            userRepository.findAll().stream()
                    .filter(u -> "ROLE_SUPERADMIN".equals(u.getRole()))
                    .filter(u -> request.getRestaurantId().equals(u.getRestaurantId()))
                    .filter(u -> !normalizedEmail.equals(u.getEmail()))
                    .findAny()
                    .ifPresent(conflict -> {
                        throw new BadRequestException(
                                "Restaurant already has a superadmin assigned. Violation of 1-to-1 relationship.");
                    });
        }

        User saved = userRepository.save(user);

        System.out.println("User created successfully: " + saved.getEmail() + " with role: " + saved.getRole() +
                " with ID: " + saved.getId() + ", restaurantId: " + saved.getRestaurantId() +
                ", branchId: " + saved.getBranchId() + " (hasPassword: " + (saved.getPasswordHash() != null) + ")");
        return mapToUserDTO(saved);
    }

    @Override
    public UserDTO getUser(String email, String requesterRole, Long requesterRestaurantId) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        if (normalizedEmail == null) {
            throw new ResourceNotFoundException("User not found");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // MULTI-TENANT VALIDATION: Tenant isolation
        if (requesterRole != null && !isSuperAdmin(requesterRole)) {
            // Admin can only see users from their restaurant
            if (requesterRestaurantId != null && user.getRestaurantId() != null
                    && !requesterRestaurantId.equals(user.getRestaurantId())) {
                throw new ResourceNotFoundException("User not found");
            }
        }
        return mapToUserDTO(user);
    }

    @Override
    public List<UserDTO> listUsers(String requesterRole, Long requesterRestaurantId) {
        // Get all users from Firebase
        List<User> allUsers = userRepository.findAll();

        // Filter based on role
        if (requesterRole == null) {
            throw new BadRequestException("Authentication required to list users");
        }

        if (isSuperAdmin(requesterRole)) {
            // MULTI-TENANT: Superadmin sees only users from their restaurant
            if (requesterRestaurantId == null) {
                throw new BadRequestException("Restaurant ID required");
            }
            return allUsers.stream()
                    .filter(u -> requesterRestaurantId.equals(u.getRestaurantId()))
                    .map(this::mapToUserDTO)
                    .collect(Collectors.toList());
        } else if (isAdmin(requesterRole)) {
            // MULTI-TENANT: Admin sees only users from their restaurant
            if (requesterRestaurantId == null) {
                throw new BadRequestException("Restaurant ID required");
            }
            // Get requester's branchId to filter staff
            String requesterEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            User requester = userRepository.findByEmail(requesterEmail).orElse(null);
            Long requesterBranchId = requester != null ? requester.getBranchId() : null;

            return allUsers.stream()
                    .filter(u -> requesterRestaurantId.equals(u.getRestaurantId()))
                    // BUSINESS RULE: ADMIN can only see staff from their own branch (or admins from
                    // their restaurant)
                    .filter(u -> {
                        if (isStaffRole(u.getRole())) {
                            return requesterBranchId != null && requesterBranchId.equals(u.getBranchId());
                        }
                        // ADMIN can see other ADMINS from their restaurant (but cannot modify them)
                        return true;
                    })
                    .map(this::mapToUserDTO)
                    .collect(Collectors.toList());
        } else {
            throw new BadRequestException("Not allowed to list users");
        }
    }

    @Override
    public UserDTO updateUser(String email, UpdateUserRequest request, String requesterRole,
            Long requesterRestaurantId) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        if (normalizedEmail == null) {
            throw new ResourceNotFoundException("User not found");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (requesterRole == null) {
            throw new BadRequestException("Authentication required to update users");
        }

        // MULTI-TENANT VALIDATION: Tenant isolation
        if (!isSuperAdmin(requesterRole)) {
            // Admin can only update users from their restaurant
            if (requesterRestaurantId != null && user.getRestaurantId() != null
                    && !requesterRestaurantId.equals(user.getRestaurantId())) {
                throw new ResourceNotFoundException("User not found");
            }
        }

        if (isSuperAdmin(requesterRole)) {
            // MULTI-TENANT RULE: Superadmin cannot change their own restaurantId
            if ("ROLE_SUPERADMIN".equals(user.getRole()) && request.getRestaurantId() != null
                    && !user.getRestaurantId().equals(request.getRestaurantId())) {
                throw new BadRequestException(
                        "Superadmin cannot change their restaurant assignment. This enforces 1-to-1 relationship.");
            }
            // Prevent creating another superadmin
            if (request.getRole() != null && "ROLE_SUPERADMIN".equals(request.getRole())
                    && !"ROLE_SUPERADMIN".equals(user.getRole())) {
                throw new BadRequestException("Superadmins can only be created by Plateful internal admin");
            }
        } else if (isAdmin(requesterRole)) {
            // BUSINESS RULE: ADMIN cannot update another ADMIN user - only SUPERADMIN can
            // update ADMIN
            if ("ROLE_ADMIN".equals(user.getRole())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Admins cannot update other admin users. Only SUPERADMIN can update admin accounts.");
            }
            // MULTI-TENANT: ADMIN can only update STAFF in their own branch
            if (!isStaffRole(user.getRole())) {
                throw new BadRequestException("Admins can only update staff members (WAITER, KITCHEN, CASHIER, etc.)");
            }

            // Get requester's branchId by email from SecurityContext
            String requesterEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            User requester = userRepository.findByEmail(requesterEmail).orElse(null);

            if (requester == null || requester.getBranchId() == null) {
                throw new BadRequestException("Requester branch not found");
            }

            if (user.getBranchId() == null || !requester.getBranchId().equals(user.getBranchId())) {
                throw new ResourceNotFoundException("User not found");
            }

            // BUSINESS RULE: ADMIN cannot change role to ADMIN - only SUPERADMIN can
            // create/update ADMIN
            if (request.getRole() != null && "ROLE_ADMIN".equals(request.getRole())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Admins cannot change role to ADMIN. Only SUPERADMIN can create/update admin accounts.");
            }
            if (request.getRole() != null && !isStaffRole(request.getRole())) {
                throw new BadRequestException(
                        "Admins can only set role to staff roles (WAITER, KITCHEN, CASHIER, etc.)");
            }

            // BUSINESS RULE: Validate staff fields if updating staff member
            if (isStaffRole(user.getRole()) || (request.getRole() != null && isStaffRole(request.getRole()))) {
                // If phoneNumber is provided, validate it
                if (request.getPhoneNumber() != null && request.getPhoneNumber().isBlank()) {
                    throw new BadRequestException("Phone number cannot be empty");
                }
                // If salaryAmount is provided, validate it
                if (request.getSalaryAmount() != null && request.getSalaryAmount() <= 0) {
                    throw new BadRequestException("Salary amount must be greater than 0");
                }
                // If salaryPeriod is provided, validate it
                if (request.getSalaryPeriod() != null &&
                        request.getSalaryPeriod() != SalaryPeriod.DAILY &&
                        request.getSalaryPeriod() != SalaryPeriod.WEEKLY &&
                        request.getSalaryPeriod() != SalaryPeriod.MONTHLY) {
                    throw new BadRequestException("Salary period must be DAILY, WEEKLY, or MONTHLY");
                }
            }
            if (request.getRestaurantId() != null && requesterRestaurantId != null
                    && !requesterRestaurantId.equals(request.getRestaurantId())) {
                throw new BadRequestException("Admins cannot change restaurantId");
            }
            if (request.getBranchId() != null && !requester.getBranchId().equals(request.getBranchId())) {
                throw new BadRequestException("Admins cannot change branchId to different branch");
            }
        } else {
            throw new BadRequestException("Not allowed to update users");
        }

        // BUSINESS RULE: Password can only be set/updated for admin roles
        boolean isAdminRole = "ROLE_SUPERADMIN".equals(user.getRole()) || "ROLE_ADMIN".equals(user.getRole());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (!isAdminRole) {
                throw new BadRequestException(
                        "Password cannot be set for non-admin roles. Only ROLE_SUPERADMIN and ROLE_ADMIN can have passwords.");
            }
            // Encode password with BCrypt before storing
            user.setPasswordHash(passwordHasher.encode(request.getPassword()));
        } else if (request.getPassword() != null && request.getPassword().isBlank()) {
            // Explicitly setting password to empty string - only allowed for admin roles to
            // clear password
            if (!isAdminRole) {
                throw new BadRequestException("Password cannot be cleared for non-admin roles.");
            }
            user.setPasswordHash(null);
        }

        // If role is being changed, validate password rules for new role
        if (request.getRole() != null && !request.getRole().isBlank()) {
            String newRole = request.getRole();
            boolean newRoleIsAdmin = "ROLE_SUPERADMIN".equals(newRole) || "ROLE_ADMIN".equals(newRole);

            // If changing from admin to non-admin, password must be cleared
            if (isAdminRole && !newRoleIsAdmin) {
                user.setPasswordHash(null);
            }
            // If changing from non-admin to admin, password must be provided
            if (!isAdminRole && newRoleIsAdmin) {
                if (request.getPassword() == null || request.getPassword().isBlank()) {
                    throw new BadRequestException(
                            "Password is required when changing role to ROLE_SUPERADMIN or ROLE_ADMIN");
                }
            }

            user.setRole(newRole);
        }

        // MULTI-TENANT RULE: Prevent changing restaurantId for superadmin
        if (request.getRestaurantId() != null) {
            if ("ROLE_SUPERADMIN".equals(user.getRole()) && !user.getRestaurantId().equals(request.getRestaurantId())) {
                throw new BadRequestException(
                        "Superadmin cannot change restaurant assignment. This enforces 1-to-1 relationship.");
            }
            user.setRestaurantId(request.getRestaurantId());
        }
        if (request.getBranchId() != null) {
            user.setBranchId(request.getBranchId());
        }

        applyNameUpdates(user, request);

        // BUSINESS RULE: Update staff-specific fields if provided
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getSalaryAmount() != null) {
            user.setSalaryAmount(request.getSalaryAmount());
        }
        if (request.getSalaryPeriod() != null) {
            user.setSalaryPeriod(request.getSalaryPeriod());
        }

        // If role is being changed to/from staff, update staff fields accordingly
        if (request.getRole() != null && !request.getRole().isBlank()) {
            String newRole = request.getRole();
            if (!isStaffRole(newRole)) {
                // Changing to non-staff role - clear staff fields
                user.setPhoneNumber(null);
                user.setSalaryAmount(null);
                user.setSalaryPeriod(null);
            } else if (!isStaffRole(user.getRole())) {
                // Changing from non-staff to staff - ensure staff fields are set
                if (user.getPhoneNumber() == null || user.getPhoneNumber().isBlank()) {
                    throw new BadRequestException("Phone number is required when changing role to staff");
                }
                if (user.getSalaryAmount() == null || user.getSalaryAmount() <= 0) {
                    throw new BadRequestException("Salary amount must be greater than 0 when changing role to staff");
                }
                if (user.getSalaryPeriod() == null) {
                    throw new BadRequestException("Salary period is required when changing role to staff");
                }
            }
        }

        User saved = userRepository.save(user);
        return mapToUserDTO(saved);
    }

    @Override
    public void deleteUser(String email, String requesterRole, Long requesterRestaurantId) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        if (normalizedEmail == null) {
            throw new ResourceNotFoundException("User not found");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (requesterRole == null) {
            throw new BadRequestException("Authentication required to delete users");
        }

        // MULTI-TENANT VALIDATION: Tenant isolation
        if (!isSuperAdmin(requesterRole)) {
            // Admin can only delete users from their restaurant
            if (requesterRestaurantId != null && user.getRestaurantId() != null
                    && !requesterRestaurantId.equals(user.getRestaurantId())) {
                throw new ResourceNotFoundException("User not found");
            }
        }

        if (isSuperAdmin(requesterRole)) {
            // MULTI-TENANT: Superadmin can delete users from their restaurant
            if (requesterRestaurantId != null && user.getRestaurantId() != null
                    && !requesterRestaurantId.equals(user.getRestaurantId())) {
                throw new ResourceNotFoundException("User not found");
            }
        } else if (isAdmin(requesterRole)) {
            // BUSINESS RULE: ADMIN cannot delete another ADMIN user - only SUPERADMIN can
            // delete ADMIN
            if ("ROLE_ADMIN".equals(user.getRole())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Admins cannot delete other admin users. Only SUPERADMIN can delete admin accounts.");
            }
            // MULTI-TENANT: ADMIN can only delete STAFF in their own branch
            if (!isStaffRole(user.getRole())) {
                throw new BadRequestException("Admins can only delete staff members (WAITER, KITCHEN, CASHIER, etc.)");
            }

            // Get requester's branchId by email from SecurityContext
            String requesterEmail = SecurityContextHolder.getContext().getAuthentication().getName();
            User requester = userRepository.findByEmail(requesterEmail).orElse(null);

            if (requester == null || requester.getBranchId() == null) {
                throw new BadRequestException("Requester branch not found");
            }

            if (user.getBranchId() == null || !requester.getBranchId().equals(user.getBranchId())) {
                throw new ResourceNotFoundException("User not found");
            }
        } else {
            throw new BadRequestException("Not allowed to delete users");
        }

        // Delete from Firebase
        userRepository.deleteByEmail(normalizedEmail);
    }

    @Override
    public UserDTO getCurrentUser(String email) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        if (normalizedEmail == null) {
            throw new ResourceNotFoundException("User not found");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToUserDTO(user);
    }

    @Override
    public UserDTO updateCurrentUser(String email, UpdateUserRequest request) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        if (normalizedEmail == null) {
            throw new ResourceNotFoundException("User not found");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // MULTI-TENANT: Users can only update their own password
        // Cannot change role, restaurantId, or branchId (these are managed by Plateful
        // admin or superadmin)
        if (request.getRole() != null && !user.getRole().equals(request.getRole())) {
            throw new BadRequestException("Cannot change own role");
        }
        if (request.getRestaurantId() != null && !user.getRestaurantId().equals(request.getRestaurantId())) {
            throw new BadRequestException("Cannot change own restaurantId");
        }
        // MULTI-TENANT RULE: Superadmin cannot change restaurantId (enforces 1-to-1
        // relationship)
        if ("ROLE_SUPERADMIN".equals(user.getRole()) && request.getRestaurantId() != null
                && !user.getRestaurantId().equals(request.getRestaurantId())) {
            throw new BadRequestException(
                    "Superadmin cannot change restaurant assignment. This enforces 1-to-1 relationship.");
        }
        if (request.getBranchId() != null
                && (user.getBranchId() == null || !user.getBranchId().equals(request.getBranchId()))) {
            throw new BadRequestException("Cannot change own branchId");
        }

        // Only admin roles can log in and call this endpoint, so password updates are
        // allowed
        // But we still validate that the user is an admin role
        boolean isAdminRole = "ROLE_SUPERADMIN".equals(user.getRole()) || "ROLE_ADMIN".equals(user.getRole());
        if (!isAdminRole) {
            throw new BadRequestException("Only admin roles can update their profile. This user type cannot log in.");
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(passwordHasher.encode(request.getPassword()));
        }

        userRepository.save(user);
        return mapToUserDTO(user);
    }

    @Override
    public List<UserDTO> listWaitersByBranch(Long branchId, String requesterRole, Long requesterRestaurantId) {
        if (!isAdmin(requesterRole)) {
            throw new BadRequestException("Only ADMIN can list waiters by branch");
        }

        // Get requester to verify branch access
        User requester = userRepository.findAll().stream()
                .filter(u -> requesterRestaurantId != null && requesterRestaurantId.equals(u.getRestaurantId()))
                .filter(u -> isAdmin(u.getRole()))
                .findFirst()
                .orElse(null);

        if (requester == null || requester.getBranchId() == null) {
            throw new BadRequestException("Requester branch not found");
        }

        if (!requester.getBranchId().equals(branchId)) {
            throw new BadRequestException("Cannot access waiters from different branch");
        }

        List<User> allUsers = userRepository.findAll();
        return allUsers.stream()
                .filter(u -> "ROLE_WAITER".equals(u.getRole()))
                .filter(u -> branchId.equals(u.getBranchId()))
                .map(this::mapToUserDTO)
                .collect(Collectors.toList());
    }

    private void applyInitialNameFields(User user, String fullName, String firstName, String lastName) {
        user.setFirstName(trimToNull(firstName));
        user.setLastName(trimToNull(lastName));
        user.setFullName(trimToNull(fullName));
        reconcileNameFields(user);
    }

    private void applyNameUpdates(User user, UpdateUserRequest request) {
        boolean touched = false;
        if (request.getFirstName() != null) {
            user.setFirstName(trimToNull(request.getFirstName()));
            touched = true;
        }
        if (request.getLastName() != null) {
            user.setLastName(trimToNull(request.getLastName()));
            touched = true;
        }
        if (request.getFullName() != null) {
            user.setFullName(trimToNull(request.getFullName()));
            touched = true;
        }
        if (touched) {
            reconcileNameFields(user);
        }
    }

    private void reconcileNameFields(User user) {
        String first = trimToNull(user.getFirstName());
        String last = trimToNull(user.getLastName());
        String full = trimToNull(user.getFullName());

        if (full == null && (first != null || last != null)) {
            full = Stream.of(first, last)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(" "));
            full = trimToNull(full);
        }

        if (full != null) {
            String[] parts = full.split("\\s+", 2);
            if (first == null && parts.length > 0) {
                first = trimToNull(parts[0]);
            }
            if (last == null && parts.length == 2) {
                last = trimToNull(parts[1]);
            }
        }

        user.setFirstName(first);
        user.setLastName(last);
        user.setFullName(full);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private UserDTO mapToUserDTO(User user) {
        if (user == null) {
            return null;
        }
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .restaurantId(user.getRestaurantId())
                .branchId(user.getBranchId())
                .fullName(user.getFullName())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .phone(user.getPhoneNumber())
                .salaryAmount(user.getSalaryAmount())
                .salaryPeriod(user.getSalaryPeriod())
                .build();
    }
}
