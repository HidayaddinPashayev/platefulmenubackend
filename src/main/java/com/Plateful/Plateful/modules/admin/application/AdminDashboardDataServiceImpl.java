package com.Plateful.Plateful.modules.admin.application;

import com.Plateful.Plateful.dto.BranchSummaryDTO;
import com.Plateful.Plateful.dto.MenuItemSummaryDTO;
import com.Plateful.Plateful.dto.TableSummaryDTO;
import com.Plateful.Plateful.dto.WaiterSummaryDTO;
import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.exception.ResourceNotFoundException;
import com.Plateful.Plateful.exception.UnauthorizedException;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.util.RequestContext;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminDashboardDataServiceImpl implements AdminDashboardDataService {

    private static final Logger logger = LoggerFactory.getLogger(AdminDashboardDataServiceImpl.class);
    private static final String ROLE_WAITER = "ROLE_WAITER";

    private final BranchRepositoryPort branchRepository;
    private final TableRepositoryPort tableRepository;
    private final UserRepositoryPort userRepository;
    private final MenuItemRepositoryPort menuItemRepository;

    @Override
    public BranchSummaryDTO getMyBranch() {
        Long branchId = requireBranchContext();
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + branchId));
        ensureRestaurantContext(branch.getRestaurantId());
        return BranchSummaryDTO.builder()
                .branchId(branch.getId())
                .name(branch.getName())
                .restaurantId(branch.getRestaurantId())
                .adminUserId(branch.getAdminUserId())
                .build();
    }

    @Override
    public List<TableSummaryDTO> getMyTables() {
        Long branchId = requireBranchContext();
        ensureRestaurantContext(RequestContext.getRestaurantId());
        List<TableSummaryDTO> tables = tableRepository.findByBranchId(branchId).stream()
                .map(this::toTableSummary)
                .collect(Collectors.toList());
        logger.debug("Loaded {} tables for branch {}", tables.size(), branchId);
        return tables;
    }

    @Override
    public List<WaiterSummaryDTO> getMyWaiters() {
        Long branchId = requireBranchContext();
        Long restaurantId = ensureRestaurantContext(RequestContext.getRestaurantId());
        List<WaiterSummaryDTO> waiters = userRepository.findAll().stream()
                .filter(user -> ROLE_WAITER.equals(user.getRole()))
                .filter(user -> Objects.equals(branchId, user.getBranchId()))
                .filter(user -> Objects.equals(restaurantId, user.getRestaurantId()))
                .map(this::toWaiterSummary)
                .collect(Collectors.toList());
        logger.debug("Loaded {} staff members for branch {}", waiters.size(), branchId);
        return waiters;
    }

    @Override
    public List<MenuItemSummaryDTO> getRestaurantMenu() {
        Long restaurantId = ensureRestaurantContext(RequestContext.getRestaurantId());
        List<MenuItemSummaryDTO> menu = menuItemRepository.findByRestaurantId(restaurantId).stream()
                .map(this::toMenuSummary)
                .collect(Collectors.toList());
        logger.debug("Loaded {} menu items for restaurant {}", menu.size(), restaurantId);
        return menu;
    }

    private Long requireBranchContext() {
        Long branchId = RequestContext.getBranchId();
        if (branchId == null) {
            throw new UnauthorizedException("Branch context is required for admin operations.");
        }
        return branchId;
    }

    private Long ensureRestaurantContext(Long fromToken) {
        if (fromToken == null) {
            throw new UnauthorizedException("Restaurant context is required.");
        }
        return fromToken;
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

    private WaiterSummaryDTO toWaiterSummary(User user) {
        // Strip ROLE_ prefix for frontend compatibility
        String roleForFrontend = com.Plateful.Plateful.util.RoleUtils.stripRolePrefix(user.getRole());
        return WaiterSummaryDTO.builder()
                .waiterId(user.getId())
                .username(user.getEmail()) // Use email as username for backward compatibility
                .email(user.getEmail())
                .role(roleForFrontend) // Role without ROLE_ prefix
                .restaurantId(user.getRestaurantId())
                .branchId(user.getBranchId())
                .build();
    }
}
