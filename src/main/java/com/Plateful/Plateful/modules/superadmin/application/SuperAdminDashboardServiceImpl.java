package com.Plateful.Plateful.modules.superadmin.application;

import com.Plateful.Plateful.dto.AdminSummaryDTO;
import com.Plateful.Plateful.dto.BranchSummaryDTO;
import com.Plateful.Plateful.dto.FinancialAnalyticsRequest;
import com.Plateful.Plateful.dto.FinancialAnalyticsResponse;
import com.Plateful.Plateful.dto.MenuItemSummaryDTO;
import com.Plateful.Plateful.dto.PosSessionDTO;
import com.Plateful.Plateful.dto.PosSessionOverrideRequest;
import com.Plateful.Plateful.dto.RevenueBreakdownDTO;
import com.Plateful.Plateful.dto.RestaurantSummaryDTO;
import com.Plateful.Plateful.dto.SuperAdminBranchRequest;
import com.Plateful.Plateful.dto.SuperAdminBranchResponse;
import com.Plateful.Plateful.dto.SuperAdminUserRequest;
import com.Plateful.Plateful.dto.SuperAdminUserResponse;
import com.Plateful.Plateful.dto.ResetPasswordRequest;
import com.Plateful.Plateful.dto.ResetPasswordResponse;
import com.Plateful.Plateful.dto.SuperAdminUserUpdateRequest;
import com.Plateful.Plateful.dto.TopItemDTO;
import com.Plateful.Plateful.dto.TableSummaryDTO;
import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.OrderItem;
import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.exception.BadRequestException;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.exception.UnauthorizedException;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
import com.Plateful.Plateful.modules.session.application.SessionApplicationService;
import com.Plateful.Plateful.modules.session.domain.DiningSession;
import com.Plateful.Plateful.modules.session.domain.port.SessionRepositoryPort;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.repository.RestaurantRepository;
import com.Plateful.Plateful.util.RequestContext;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SuperAdminDashboardServiceImpl implements SuperAdminDashboardService {

    private static final Logger logger = LoggerFactory.getLogger(SuperAdminDashboardServiceImpl.class);

    private static final Set<String> SUPPORTED_ROLES = Set.of("SUPERADMIN", "BRANCH_MANAGER", "POS_STAFF");
    private static final String ROLE_SUPERADMIN = "ROLE_SUPERADMIN";
    private static final String ROLE_BRANCH_MANAGER = "ROLE_ADMIN";
    private static final String ROLE_POS_STAFF = "ROLE_WAITER";

    private final BranchRepositoryPort branchRepository;
    private final UserRepositoryPort userRepository;
    private final OrderRepositoryPort orderRepository;
    private final SessionRepositoryPort sessionRepository;
    private final MenuItemRepositoryPort menuItemRepository;
    private final TableRepositoryPort tableRepository;
    private final RestaurantRepository restaurantRepository;
    private final SessionApplicationService sessionApplicationService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public RestaurantSummaryDTO getCurrentRestaurant() {
        Long currentUserId = RequestContext.getUserId();
        if (currentUserId == null) {
            throw new UnauthorizedException("User ID not found in request context");
        }

        // MULTI-TENANT: Find restaurant by ownerUserId to ensure superadmin only sees
        // their own restaurant
        Restaurant restaurant = restaurantRepository.findByOwnerUserId(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found for user: " + currentUserId));
        return toRestaurantSummary(restaurant);
    }

    @Override
    public List<AdminSummaryDTO> getRestaurantAdmins() {
        Long restaurantId = requireRestaurantContext();
        List<AdminSummaryDTO> admins = userRepository.findAll().stream()
                .filter(user -> ROLE_BRANCH_MANAGER.equals(user.getRole()))
                .filter(user -> Objects.equals(restaurantId, user.getRestaurantId()))
                .map(this::toAdminSummary)
                .collect(Collectors.toList());
        logger.debug("Loaded {} admins for restaurant {}", admins.size(), restaurantId);
        return admins;
    }

    @Override
    public List<BranchSummaryDTO> getRestaurantBranches() {
        Long restaurantId = requireRestaurantContext();
        List<BranchSummaryDTO> branches = branchRepository.findByRestaurantId(restaurantId).stream()
                .map(this::toBranchSummary)
                .collect(Collectors.toList());
        logger.debug("Loaded {} branches for restaurant {}", branches.size(), restaurantId);
        return branches;
    }

    @Override
    public List<MenuItemSummaryDTO> getRestaurantMenu() {
        Long restaurantId = requireRestaurantContext();
        List<MenuItemSummaryDTO> menu = menuItemRepository.findByRestaurantId(restaurantId).stream()
                .map(this::toMenuSummary)
                .collect(Collectors.toList());
        logger.debug("Loaded {} menu items for restaurant {}", menu.size(), restaurantId);
        return menu;
    }

    @Override
    public List<TableSummaryDTO> getRestaurantTables() {
        Long restaurantId = requireRestaurantContext();
        List<TableSummaryDTO> tables = tableRepository.findByRestaurantId(restaurantId).stream()
                .map(this::toTableSummary)
                .collect(Collectors.toList());
        logger.debug("Loaded {} tables for restaurant {}", tables.size(), restaurantId);
        return tables;
    }

    @Override
    public List<SuperAdminBranchResponse> getAllBranches() {
        RoleLevel callerRole = currentRole();
        if (callerRole == RoleLevel.POS_STAFF) {
            throw new UnauthorizedException("POS staff cannot access branch listing.");
        }

        if (callerRole == RoleLevel.SUPERADMIN) {
            return branchRepository.findAll().stream()
                    .map(this::toBranchResponse)
                    .collect(Collectors.toList());
        }

        Long branchId = RequestContext.getBranchId();
        if (branchId == null) {
            throw new UnauthorizedException("Branch context is required for branch managers.");
        }
        return branchRepository.findById(branchId)
                .map(List::of)
                .orElseGet(List::of)
                .stream()
                .map(this::toBranchResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SuperAdminBranchResponse getBranch(Long branchId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + branchId));
        enforceBranchAccess(branch.getId());
        return toBranchResponse(branch);
    }

    @Override
    @Transactional
    public SuperAdminBranchResponse createBranch(SuperAdminBranchRequest request) {
        ensureRoleAtLeast(RoleLevel.SUPERADMIN);
        validateBranchRequest(request);

        Branch branch = new Branch();
        branch.setName(request.getName().trim());
        branch.setRestaurantId(request.getRestaurantId());
        branch.setAdminUserId(request.getManagerUserId());

        Branch saved = branchRepository.save(branch);
        logger.info("Superadmin '{}' created branch '{}'", RequestContext.getUsername(), saved.getId());
        return toBranchResponse(saved);
    }

    @Override
    @Transactional
    public SuperAdminBranchResponse updateBranch(Long branchId, SuperAdminBranchRequest request) {
        Branch existing = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + branchId));

        RoleLevel callerRole = currentRole();
        if (callerRole == RoleLevel.POS_STAFF) {
            throw new UnauthorizedException("POS staff cannot update branches.");
        }
        if (callerRole == RoleLevel.BRANCH_MANAGER) {
            enforceBranchAccess(existing.getId());
        }
        validateBranchRequest(request);

        existing.setName(request.getName().trim());
        existing.setRestaurantId(request.getRestaurantId());

        // If assigning a new admin, enforce consistency rules
        Long newAdminUserId = request.getManagerUserId();
        if (newAdminUserId != null) {
            // RULE 2: One branch can have only one admin
            if (existing.getAdminUserId() != null && !existing.getAdminUserId().equals(newAdminUserId)) {
                logger.warn("Branch {} already has an admin assigned: adminUserId={}. Cannot assign new admin: {}",
                        branchId, existing.getAdminUserId(), newAdminUserId);
                throw new BadRequestException(
                        "This branch already has an assigned admin. Please remove the existing admin before assigning a new one.");
            }

            // RULE 1 & 3: One admin can belong to only one branch at a time
            // Find old branch where admin is currently assigned (if any)
            List<Branch> oldBranches = branchRepository.findByAdminUserId(newAdminUserId);
            for (Branch oldBranch : oldBranches) {
                if (!oldBranch.getId().equals(branchId)) {
                    // Clear old branch's admin assignment
                    oldBranch.setAdminUserId(null);
                    branchRepository.save(oldBranch);
                    logger.info("Removed admin {} from previous branch {} during branch update",
                            newAdminUserId, oldBranch.getId());
                }
            }

            // Update admin's branchId to match
            User admin = findUserById(newAdminUserId).orElse(null);
            if (admin != null) {
                admin.setBranchId(branchId);
                userRepository.save(admin);
                logger.info("Updated admin {} branchId to {} during branch update",
                        newAdminUserId, branchId);
            }
        }

        existing.setAdminUserId(newAdminUserId);

        Branch saved = branchRepository.save(existing);
        logger.info("User '{}' updated branch '{}'", RequestContext.getUsername(), branchId);
        return toBranchResponse(saved);
    }

    @Override
    @Transactional
    public void deleteBranch(Long branchId) {
        ensureRoleAtLeast(RoleLevel.SUPERADMIN);
        branchRepository.deleteById(branchId);
        logger.warn("Superadmin '{}' deleted branch '{}'", RequestContext.getUsername(), branchId);
    }

    @Override
    public List<SuperAdminUserResponse> listUsers(Long branchId) {
        RoleLevel callerRole = currentRole();
        if (callerRole == RoleLevel.POS_STAFF) {
            throw new UnauthorizedException("POS staff cannot list users.");
        }

        if (branchId != null) {
            enforceBranchAccess(branchId);
        } else if (callerRole == RoleLevel.BRANCH_MANAGER) {
            branchId = Optional.ofNullable(RequestContext.getBranchId())
                    .orElseThrow(() -> new UnauthorizedException("Branch context is required."));
        }

        Long targetBranchId = branchId;
        List<SuperAdminUserResponse> users = userRepository.findAll().stream()
                .filter(user -> targetBranchId == null || Objects.equals(user.getBranchId(), targetBranchId))
                .filter(user -> !ROLE_SUPERADMIN.equals(user.getRole()))
                .map(this::toUserResponse)
                .collect(Collectors.toList());
        logger.debug("Loaded {} users for branch {} (requested by {})",
                users.size(),
                targetBranchId,
                RequestContext.getUsername());
        return users;
    }

    @Override
    @Transactional
    public SuperAdminUserResponse createUser(SuperAdminUserRequest request) {
        validateUserRequest(request);
        RoleLevel callerRole = currentRole();

        if (callerRole == RoleLevel.POS_STAFF) {
            throw new UnauthorizedException("POS staff cannot create users.");
        }
        if (callerRole == RoleLevel.BRANCH_MANAGER) {
            enforceBranchAccess(request.getBranchId());
            if (isSuperadminRole(request.getRole())) {
                throw new UnauthorizedException("Branch managers cannot create superadmins.");
            }
        }

        String normalizedEmail = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : null;
        if (normalizedEmail == null || normalizedEmail.isEmpty()) {
            throw new BadRequestException("Email is required");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email already exists: " + normalizedEmail);
        }

        User user = new User();
        user.setEmail(normalizedEmail); // Multi-tenant: Uses email instead of username
        // Only set password for admin roles (ROLE_SUPERADMIN, ROLE_ADMIN)
        String resolvedRole = resolveStoredRole(request.getRole());
        if ("ROLE_SUPERADMIN".equals(resolvedRole) || "ROLE_ADMIN".equals(resolvedRole)) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        } else {
            // Staff (WAITER, KITCHEN) cannot log in, so no password
            user.setPasswordHash(null);
        }
        user.setRole(resolvedRole);
        user.setRestaurantId(request.getRestaurantId());
        user.setBranchId(request.getBranchId());
        // Set user ID to timestamp for consistency
        user.setId(System.currentTimeMillis());

        userRepository.save(user);
        logger.info("User '{}' created new user '{}'", RequestContext.getUsername(), normalizedEmail);
        return toUserResponse(user);
    }

    @Override
    @Transactional
    public SuperAdminUserResponse updateUser(String email, SuperAdminUserUpdateRequest request) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        if (normalizedEmail == null || normalizedEmail.isEmpty()) {
            throw new BadRequestException("Email is required");
        }

        User existing = userRepository.findByEmail(normalizedEmail) // Multi-tenant: Uses email instead of username
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + normalizedEmail));

        RoleLevel callerRole = currentRole();
        if (callerRole == RoleLevel.POS_STAFF) {
            throw new UnauthorizedException("POS staff cannot update users.");
        }
        if (callerRole == RoleLevel.BRANCH_MANAGER) {
            enforceBranchAccess(existing.getBranchId());
            if (ROLE_SUPERADMIN.equals(existing.getRole()) || isSuperadminRole(request.getRole())) {
                throw new UnauthorizedException("Branch managers cannot alter superadmin users.");
            }
        }

        // Only set password for admin roles
        if (StringUtils.hasText(request.getPassword())) {
            String resolvedRole = StringUtils.hasText(request.getRole())
                    ? resolveStoredRole(request.getRole())
                    : existing.getRole();
            if ("ROLE_SUPERADMIN".equals(resolvedRole) || "ROLE_ADMIN".equals(resolvedRole)) {
                existing.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            } else {
                throw new BadRequestException("Password can only be set for admin roles (ROLE_SUPERADMIN, ROLE_ADMIN)");
            }
        }
        if (StringUtils.hasText(request.getRole())) {
            existing.setRole(resolveStoredRole(request.getRole()));
        }
        if (request.getBranchId() != null) {
            enforceBranchAccess(request.getBranchId());
            existing.setBranchId(request.getBranchId());
        }
        if (StringUtils.hasText(request.getEmail())) {
            String newNormalizedEmail = normalizeEmail(request.getEmail());
            if (!newNormalizedEmail.equalsIgnoreCase(Optional.ofNullable(existing.getEmail()).orElse("")) &&
                    userRepository.existsByEmail(newNormalizedEmail)) {
                throw new BadRequestException("Email already exists: " + newNormalizedEmail);
            }
            existing.setEmail(newNormalizedEmail);
        }

        userRepository.save(existing);
        logger.info("User '{}' updated user '{}'", RequestContext.getUsername(), normalizedEmail);
        return toUserResponse(existing);
    }

    @Override
    @Transactional
    public void deleteUser(String email) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : null;
        if (normalizedEmail == null || normalizedEmail.isEmpty()) {
            throw new BadRequestException("Email is required");
        }

        User existing = userRepository.findByEmail(normalizedEmail) // Multi-tenant: Uses email instead of username
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + normalizedEmail));

        RoleLevel callerRole = currentRole();

        // MULTI-TENANT: Superadmin can only delete users from their restaurant
        Long requesterRestaurantId = requireRestaurantContext();
        if (existing.getRestaurantId() != null && !requesterRestaurantId.equals(existing.getRestaurantId())) {
            throw new UnauthorizedException("Cannot delete user from different restaurant");
        }

        // Authorization checks
        if (ROLE_SUPERADMIN.equals(existing.getRole())) {
            // Only superadmin can delete another superadmin
            ensureRoleAtLeast(RoleLevel.SUPERADMIN);
        } else if (ROLE_BRANCH_MANAGER.equals(existing.getRole())) {
            // Superadmin can delete admins (branch managers)
            if (callerRole == RoleLevel.SUPERADMIN) {
                // Superadmin can delete admins from their restaurant - allowed
                logger.info("Superadmin deleting admin user: {}", normalizedEmail);
            } else if (callerRole == RoleLevel.BRANCH_MANAGER) {
                // Branch managers cannot delete other admins
                throw new UnauthorizedException(
                        "Admins cannot delete other admin users. Only SUPERADMIN can delete admin accounts.");
            } else if (callerRole == RoleLevel.POS_STAFF) {
                throw new UnauthorizedException("POS staff cannot delete users.");
            }
        } else {
            // Deleting staff or other roles
            if (callerRole == RoleLevel.BRANCH_MANAGER) {
                enforceBranchAccess(existing.getBranchId());
            } else if (callerRole == RoleLevel.POS_STAFF) {
                throw new UnauthorizedException("POS staff cannot delete users.");
            }
        }

        userRepository.deleteByEmail(normalizedEmail); // Multi-tenant: Uses email instead of username
        logger.warn("User '{}' deleted user '{}' (role: {})", RequestContext.getUsername(), normalizedEmail,
                existing.getRole());
    }

    @Override
    @Transactional
    public ResetPasswordResponse resetAdminPassword(Long adminId, ResetPasswordRequest request) {
        logger.info("Resetting password for admin: {}", adminId);

        // Validate request
        if (request == null || request.getNewPassword() == null || request.getNewPassword().trim().isEmpty()) {
            throw new BadRequestException("New password is required");
        }

        String newPassword = request.getNewPassword().trim();
        logger.debug("Received newPassword OK (length: {})", newPassword.length());

        // Find admin by ID
        User admin = findUserById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found with ID: " + adminId));

        logger.debug("Found admin: email={}, role={}, restaurantId={}",
                admin.getEmail(), admin.getRole(), admin.getRestaurantId());

        // Verify the user is an admin role
        String role = admin.getRole();
        if (!ROLE_SUPERADMIN.equals(role) && !ROLE_BRANCH_MANAGER.equals(role)) {
            throw new BadRequestException(
                    "Password reset is only allowed for admin roles (ROLE_SUPERADMIN, ROLE_ADMIN). User has role: "
                            + role);
        }

        // Verify restaurant context (superadmin can only reset passwords for admins in
        // their restaurant)
        Long restaurantId = requireRestaurantContext();
        if (!Objects.equals(restaurantId, admin.getRestaurantId())) {
            throw new UnauthorizedException("Cannot reset password for admin in different restaurant");
        }

        // Encode the new password using PasswordEncoder
        String encodedPassword = passwordEncoder.encode(newPassword);
        logger.debug("Password encoded successfully (BCrypt hash length: {})", encodedPassword.length());

        // Update password in Firebase
        // Firebase path: /users/{base64EncodedEmail}
        // Field: passwordHash (stored as "password" in Firebase due to @JsonAlias)
        admin.setPasswordHash(encodedPassword);
        userRepository.save(admin);

        logger.info("Encoded password saved to Firebase at path: users/{} (email: {})",
                admin.getEmail(), admin.getEmail());
        logger.info("Password reset completed successfully for admin: {} (email: {})",
                adminId, admin.getEmail());

        return ResetPasswordResponse.builder()
                .status("success")
                .message("Admin password reset successfully")
                .newPassword(newPassword)
                .adminEmail(admin.getEmail())
                .adminUserId(admin.getId())
                .build();
    }

    @Override
    public FinancialAnalyticsResponse getFinancialAnalytics(FinancialAnalyticsRequest request) {
        RoleLevel callerRole = currentRole();
        if (callerRole == RoleLevel.POS_STAFF) {
            throw new UnauthorizedException("POS staff cannot access analytics.");
        }

        if (request.getBranchId() != null) {
            enforceBranchAccess(request.getBranchId());
        } else if (callerRole == RoleLevel.BRANCH_MANAGER) {
            request.setBranchId(Optional.ofNullable(RequestContext.getBranchId())
                    .orElseThrow(() -> new UnauthorizedException("Branch context is required.")));
        }

        List<Order> candidateOrders = resolveOrdersForScope(request);
        Map<Long, MenuItem> menuLookup = buildMenuLookup(candidateOrders);

        RevenueBreakdownDTO daily = aggregateRevenue(candidateOrders, ChronoUnit.DAYS, 1);
        RevenueBreakdownDTO weekly = aggregateRevenue(candidateOrders, ChronoUnit.WEEKS, 1);
        RevenueBreakdownDTO monthly = aggregateRevenue(candidateOrders, ChronoUnit.MONTHS, 1);
        List<TopItemDTO> topItems = computeTopItems(candidateOrders, menuLookup);

        return FinancialAnalyticsResponse.builder()
                .restaurantId(request.getRestaurantId())
                .branchId(request.getBranchId())
                .daily(daily)
                .weekly(weekly)
                .monthly(monthly)
                .topItems(topItems)
                .build();
    }

    @Override
    public List<PosSessionDTO> getActiveSessions(Long branchId) {
        RoleLevel callerRole = currentRole();
        if (callerRole == RoleLevel.POS_STAFF) {
            throw new UnauthorizedException("POS staff cannot monitor sessions.");
        }

        if (branchId != null) {
            enforceBranchAccess(branchId);
        } else if (callerRole == RoleLevel.BRANCH_MANAGER) {
            branchId = Optional.ofNullable(RequestContext.getBranchId())
                    .orElseThrow(() -> new UnauthorizedException("Branch context is required."));
        }

        List<DiningSession> sessions = branchId == null
                ? sessionRepository.findActiveSessions()
                : sessionRepository.findActiveSessionsByBranch(branchId);

        return sessions.stream()
                .sorted(Comparator.comparing(DiningSession::getOpenedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toSessionDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PosSessionDTO overrideSession(PosSessionOverrideRequest request) {
        DiningSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + request.getSessionId()));

        RoleLevel callerRole = currentRole();
        if (callerRole == RoleLevel.POS_STAFF) {
            throw new UnauthorizedException("POS staff cannot override sessions.");
        }

        enforceBranchAccess(session.getBranchId());

        sessionApplicationService.closeSession(
                request.getSessionId(),
                session.getRestaurantId(),
                session.getBranchId(),
                RequestContext.getUsername() != null ? RequestContext.getUsername() : "SYSTEM_OVERRIDE");

        logger.warn("User '{}' overrode session '{}' reason='{}'",
                RequestContext.getUsername(), request.getSessionId(), request.getReason());

        DiningSession updated = sessionRepository.findById(request.getSessionId())
                .orElse(session);
        return toSessionDTO(updated);
    }

    private void validateBranchRequest(SuperAdminBranchRequest request) {
        if (request == null) {
            throw new BadRequestException("Branch request cannot be null.");
        }
        if (!StringUtils.hasText(request.getName())) {
            throw new BadRequestException("Branch name is required.");
        }
        if (request.getRestaurantId() == null) {
            throw new BadRequestException("Restaurant ID is required.");
        }
    }

    private void validateUserRequest(SuperAdminUserRequest request) {
        if (request == null) {
            throw new BadRequestException("User request cannot be null.");
        }
        if (!StringUtils.hasText(request.getEmail())) { // Multi-tenant: Uses email instead of username
            throw new BadRequestException("Email is required.");
        }
        if (!StringUtils.hasText(request.getPassword())) {
            throw new BadRequestException("Password is required.");
        }
        if (request.getRestaurantId() == null) {
            throw new BadRequestException("Restaurant ID is required.");
        }
        if (isPosStaffRole(request.getRole()) && request.getBranchId() == null) {
            throw new BadRequestException("Branch ID is required for POS staff.");
        }
    }

    private Long requireRestaurantContext() {
        Long restaurantId = RequestContext.getRestaurantId();
        if (restaurantId == null) {
            throw new UnauthorizedException("Restaurant context is required.");
        }
        return restaurantId;
    }

    private RestaurantSummaryDTO toRestaurantSummary(Restaurant restaurant) {
        if (restaurant == null) {
            return null;
        }
        return RestaurantSummaryDTO.builder()
                .restaurantId(restaurant.getId())
                .name(restaurant.getName())
                .ownerUserId(restaurant.getOwnerUserId())
                .ownerEmail(restaurant.getOwnerEmail())
                .timezone(restaurant.getTimezone())
                .currency(restaurant.getCurrency())
                .settingsJson(restaurant.getSettingsJson())
                .build();
    }

    private AdminSummaryDTO toAdminSummary(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        // Ensure user has an ID - if missing, generate one and save
        if (user.getId() == null) {
            user.setId(System.currentTimeMillis());
            user = userRepository.save(user);
            logger.warn("User '{}' was missing ID, generated and saved: {}", user.getEmail(), user.getId());
        }
        // Strip ROLE_ prefix for frontend compatibility
        String roleForFrontend = com.Plateful.Plateful.util.RoleUtils.stripRolePrefix(user.getRole());
        return AdminSummaryDTO.builder()
                .adminUserId(user.getId())
                .username(user.getEmail())
                .email(user.getEmail())
                .role(roleForFrontend) // Role without ROLE_ prefix
                .restaurantId(user.getRestaurantId())
                .branchId(user.getBranchId())
                .build();
    }

    private BranchSummaryDTO toBranchSummary(Branch branch) {
        return BranchSummaryDTO.builder()
                .branchId(branch.getId())
                .name(branch.getName())
                .restaurantId(branch.getRestaurantId())
                .adminUserId(branch.getAdminUserId())
                .build();
    }

    private MenuItemSummaryDTO toMenuSummary(MenuItem menuItem) {
        Long priceCents = menuItem.getPriceCents();
        Double price = priceCents != null ? priceCents / 100.0 : null;
        return MenuItemSummaryDTO.builder()
                .menuItemId(menuItem.getId())
                .restaurantId(menuItem.getRestaurantId())
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .priceCents(priceCents)
                .price(price)
                .category(menuItem.getCategory())
                .available(menuItem.getIsAvailable())
                .build();
    }

    private TableSummaryDTO toTableSummary(TableEntity table) {
        return TableSummaryDTO.builder()
                .tableId(table.getId())
                .restaurantId(table.getRestaurantId())
                .branchId(table.getBranchId())
                .name(table.getName())
                .tableNumber(table.getTableNumber())
                .seatCount(table.getSeatCount())
                .active(table.getIsActive())
                .build();
    }

    private SuperAdminBranchResponse toBranchResponse(Branch branch) {
        User manager = findUserById(branch.getAdminUserId()).orElse(null);
        return SuperAdminBranchResponse.builder()
                .id(branch.getId())
                .name(branch.getName())
                .restaurantId(branch.getRestaurantId())
                .managerUserId(branch.getAdminUserId())
                .managerUsername(manager != null ? manager.getEmail() : null)
                .managerEmail(manager != null ? manager.getEmail() : null)
                .build();
    }

    private SuperAdminUserResponse toUserResponse(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        // Ensure user has an ID - if missing, generate one and save
        if (user.getId() == null) {
            user.setId(System.currentTimeMillis());
            user = userRepository.save(user);
            logger.warn("User '{}' was missing ID, generated and saved: {}", user.getEmail(), user.getId());
        }
        return SuperAdminUserResponse.builder()
                .email(user.getEmail()) // Multi-tenant: Uses email instead of username
                .role(resolveExposedRole(user.getRole()))
                .restaurantId(user.getRestaurantId())
                .branchId(user.getBranchId())
                .build();
    }

    private Optional<User> findUserById(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return userRepository.findAll().stream()
                .filter(u -> Objects.equals(userId, u.getId()))
                .findFirst();
    }

    private PosSessionDTO toSessionDTO(DiningSession session) {
        return PosSessionDTO.builder()
                .sessionId(session.getId())
                .restaurantId(session.getRestaurantId())
                .branchId(session.getBranchId())
                .tableId(session.getTableId())
                .sessionOwnerId(session.getSessionOwnerId())
                .active(session.isActive())
                .openedAt(session.getOpenedAt())
                .build();
    }

    private RoleLevel currentRole() {
        return RoleLevel.fromAuthority(RequestContext.getRole());
    }

    private void ensureRoleAtLeast(RoleLevel minimum) {
        RoleLevel current = currentRole();
        if (!current.isAtLeast(minimum)) {
            throw new UnauthorizedException("Insufficient privileges for this operation.");
        }
    }

    private void enforceBranchAccess(Long branchId) {
        if (branchId == null) {
            return;
        }
        RoleLevel callerRole = currentRole();
        if (callerRole == RoleLevel.SUPERADMIN) {
            return;
        }
        Long callerBranch = RequestContext.getBranchId();
        if (callerBranch == null || !Objects.equals(branchId, callerBranch)) {
            throw new UnauthorizedException("Access to branch " + branchId + " is forbidden.");
        }
    }

    private boolean isSuperadminRole(String role) {
        return "SUPERADMIN".equalsIgnoreCase(role) || ROLE_SUPERADMIN.equalsIgnoreCase(role);
    }

    private boolean isPosStaffRole(String role) {
        if (role == null) {
            return false;
        }
        String normalized = role.trim().toUpperCase();
        return "POS_STAFF".equals(normalized) || ROLE_POS_STAFF.equalsIgnoreCase(role)
                || "ROLE_POS_STAFF".equals(normalized)
                || "WAITER".equals(normalized) || "ROLE_WAITER".equals(normalized);
    }

    private String normalizeEmail(String email) {
        if (!StringUtils.hasText(email)) {
            throw new BadRequestException("Email is required.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String determineUsername(String requestedUsername, String normalizedEmail) {
        if (StringUtils.hasText(requestedUsername)) {
            return sanitizeUsername(requestedUsername);
        }
        if (!StringUtils.hasText(normalizedEmail)) {
            return sanitizeUsername("user");
        }
        String localPart = normalizedEmail;
        int at = normalizedEmail.indexOf('@');
        if (at > 0) {
            localPart = normalizedEmail.substring(0, at);
        }
        return sanitizeUsername(localPart);
    }

    private String sanitizeUsername(String candidate) {
        if (candidate == null) {
            candidate = "";
        }
        String sanitized = candidate.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "_");
        sanitized = sanitized.replaceAll("_+", "_");
        sanitized = sanitized.replaceAll("^_+", "");
        sanitized = sanitized.replaceAll("_+$", "");
        if (!StringUtils.hasText(sanitized)) {
            sanitized = "user";
        }
        return sanitized;
    }

    private String ensureUniqueUsername(String baseUsername) {
        String normalizedBase = sanitizeUsername(baseUsername);
        String candidate = normalizedBase;
        int suffix = 2;
        while (userRepository.existsByUsername(candidate)) {
            candidate = normalizedBase + "_" + suffix++;
        }
        return candidate;
    }

    private String resolveStoredRole(String roleAlias) {
        String normalized = roleAlias.toUpperCase();
        return switch (normalized) {
            case "SUPERADMIN", "ROLE_SUPERADMIN" -> ROLE_SUPERADMIN;
            case "BRANCH_MANAGER", "ROLE_BRANCH_MANAGER", "ROLE_ADMIN" -> ROLE_BRANCH_MANAGER;
            case "POS_STAFF", "ROLE_POS_STAFF", "ROLE_WAITER" -> ROLE_POS_STAFF;
            default -> throw new BadRequestException("Unsupported role: " + roleAlias);
        };
    }

    private String resolveExposedRole(String storedRole) {
        if (ROLE_SUPERADMIN.equals(storedRole)) {
            return "SUPERADMIN";
        }
        if (ROLE_BRANCH_MANAGER.equals(storedRole)) {
            return "BRANCH_MANAGER";
        }
        if (ROLE_POS_STAFF.equals(storedRole)) {
            return "POS_STAFF";
        }
        return storedRole;
    }

    private List<Order> resolveOrdersForScope(FinancialAnalyticsRequest request) {
        List<Order> orders;
        if (request.getBranchId() != null) {
            orders = orderRepository.findByBranchId(request.getBranchId());
        } else if (request.getRestaurantId() != null) {
            orders = orderRepository.findByRestaurantId(request.getRestaurantId());
        } else {
            orders = new ArrayList<>();
            logger.warn("Analytics requested without restaurant or branch scope.");
        }

        Instant from = request.getFromDate();
        Instant to = request.getToDate();
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("Invalid date range: fromDate cannot be after toDate.");
        }

        return orders.stream()
                .filter(order -> order.getCreatedAt() != null)
                .filter(order -> from == null || !order.getCreatedAt().isBefore(from))
                .filter(order -> to == null || !order.getCreatedAt().isAfter(to))
                .collect(Collectors.toList());
    }

    private RevenueBreakdownDTO aggregateRevenue(List<Order> orders, ChronoUnit unit, int amount) {
        Instant threshold = Instant.now().minus(amount, unit);
        List<Order> filtered = orders.stream()
                .filter(order -> order.getCreatedAt() != null && !order.getCreatedAt().isBefore(threshold))
                .collect(Collectors.toList());

        long revenue = filtered.stream()
                .map(Order::getTotalCents)
                .filter(Objects::nonNull)
                .mapToLong(Long::longValue)
                .sum();
        long count = filtered.size();
        return new RevenueBreakdownDTO(revenue, count);
    }

    private List<TopItemDTO> computeTopItems(List<Order> orders, Map<Long, MenuItem> menuLookup) {
        Map<Long, AggregatedItem> aggregated = orders.stream()
                .filter(order -> order.getOrderItems() != null)
                .flatMap(order -> order.getOrderItems().stream())
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        OrderItem::getMenuItemId,
                        item -> new AggregatedItem(item.getMenuItemId(), item.getQty(), item.getPriceCents()),
                        AggregatedItem::merge));

        return aggregated.values().stream()
                .sorted(Comparator.comparingLong(AggregatedItem::getTotalRevenueCents).reversed())
                .limit(5)
                .map(item -> TopItemDTO.builder()
                        .menuItemId(item.menuItemId)
                        .menuItemName(Optional.ofNullable(menuLookup.get(item.menuItemId))
                                .map(MenuItem::getName)
                                .orElse("Unknown Item"))
                        .totalQuantity(item.totalQty)
                        .revenueCents(item.getTotalRevenueCents())
                        .build())
                .collect(Collectors.toList());
    }

    private Map<Long, MenuItem> buildMenuLookup(List<Order> orders) {
        Set<Long> menuIds = orders.stream()
                .filter(order -> order.getOrderItems() != null)
                .flatMap(order -> order.getOrderItems().stream())
                .filter(Objects::nonNull)
                .map(OrderItem::getMenuItemId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return menuIds.stream()
                .map(menuItemRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toMap(MenuItem::getId, Function.identity()));
    }

    private enum RoleLevel {
        POS_STAFF(1),
        BRANCH_MANAGER(2),
        SUPERADMIN(3);

        private final int weight;

        RoleLevel(int weight) {
            this.weight = weight;
        }

        static RoleLevel fromAuthority(String authority) {
            if (authority == null) {
                return POS_STAFF;
            }
            String normalized = authority.toUpperCase();
            if (normalized.contains("SUPERADMIN")) {
                return SUPERADMIN;
            }
            if (normalized.contains("ADMIN")) {
                return BRANCH_MANAGER;
            }
            return POS_STAFF;
        }

        boolean isAtLeast(RoleLevel other) {
            return this.weight >= other.weight;
        }
    }

    private static final class AggregatedItem {
        private final Long menuItemId;
        private long totalQty;
        private long totalRevenueCents;

        AggregatedItem(Long menuItemId, Integer qty, Long priceCents) {
            this.menuItemId = menuItemId;
            this.totalQty = qty != null ? qty : 0;
            this.totalRevenueCents = (qty != null && priceCents != null) ? qty * priceCents : 0L;
        }

        AggregatedItem merge(AggregatedItem other) {
            this.totalQty += other.totalQty;
            this.totalRevenueCents += other.totalRevenueCents;
            return this;
        }

        long getTotalRevenueCents() {
            return totalRevenueCents;
        }
    }
}
