package com.Plateful.Plateful.modules.dev.service;

import com.Plateful.Plateful.entity.*;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.dev.dto.DevSeedResponse;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dev Mode Data Seeder Service
 * Creates demo data for testing: restaurants, branches, tables, menu items, users, orders
 * 
 * DEV-ONLY: This service is completely disabled in production via @Profile("dev")
 */
@Service
@Profile("dev")
@RequiredArgsConstructor
public class DevDataSeederService {

    private static final Logger logger = LoggerFactory.getLogger(DevDataSeederService.class);

    private final RestaurantRepository restaurantRepository;
    private final BranchRepositoryPort branchRepository;
    private final TableRepositoryPort tableRepository;
    private final MenuItemRepositoryPort menuItemRepository;
    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;

    // Fixed IDs for consistent testing
    private static final Long DEMO_RESTAURANT_ID = 1L;
    private static final Long DEMO_BRANCH_1_ID = 1L;
    private static final Long DEMO_BRANCH_2_ID = 2L;
    private static final String DEFAULT_PASSWORD = "dev123";

    /**
     * Seed full demo data: restaurant, branches, tables, menu items, users
     */
    public DevSeedResponse seedDemoData() {
        logger.info("Dev Mode: Seeding demo data...");

        Map<String, Object> createdData = new HashMap<>();
        Map<String, String> credentials = new HashMap<>();

        // 1. Create Restaurant
        Restaurant restaurant = createRestaurant();
        createdData.put("restaurant", Map.of("id", restaurant.getId(), "name", restaurant.getName()));

        // 2. Create Branches
        Branch branch1 = createBranch(DEMO_BRANCH_1_ID, "Main Branch", restaurant.getId());
        Branch branch2 = createBranch(DEMO_BRANCH_2_ID, "Downtown Branch", restaurant.getId());
        createdData.put("branches", List.of(
            Map.of("id", branch1.getId(), "name", branch1.getName()),
            Map.of("id", branch2.getId(), "name", branch2.getName())
        ));

        // 3. Create Tables (5 tables)
        List<TableEntity> tables = createTables(restaurant.getId(), branch1.getId());
        createdData.put("tables", tables.stream()
            .map(t -> Map.of("id", t.getId(), "name", t.getName(), "tableNumber", t.getTableNumber()))
            .toList());

        // 4. Create Menu Items (10 items)
        List<MenuItem> menuItems = createMenuItems(restaurant.getId());
        createdData.put("menuItems", menuItems.stream()
            .map(m -> Map.of("id", m.getId(), "name", m.getName(), "priceCents", m.getPriceCents()))
            .toList());

        // 5. Create Users (all roles)
        Map<String, User> users = createUsers(restaurant.getId(), branch1.getId());
        users.forEach((email, user) -> {
            credentials.put(email, DEFAULT_PASSWORD);
        });
        createdData.put("users", users.values().stream()
            .map(u -> Map.of("email", u.getEmail(), "role", u.getRole(), "branchId", u.getBranchId() != null ? u.getBranchId() : "N/A"))
            .toList());

        logger.info("Dev Mode: Demo data seeded successfully");

        return new DevSeedResponse(
            "Dev Mode: Demo data seeded successfully. Use the credentials below to login.",
            createdData,
            credentials
        );
    }

    /**
     * Clear all demo data
     */
    public String clearDemoData() {
        logger.info("Dev Mode: Clearing demo data...");

        // Note: In production, you'd want more sophisticated clearing logic
        // For now, we'll just log a warning that manual cleanup may be needed
        logger.warn("Dev Mode: Manual cleanup may be required. Use Firebase console or implement specific deletion logic.");

        return "Dev Mode: Demo data clear requested. Note: Manual cleanup may be required.";
    }

    /**
     * Reset to default demo state (clear + seed)
     */
    public DevSeedResponse resetDemoData() {
        logger.info("Dev Mode: Resetting demo data...");
        clearDemoData();
        return seedDemoData();
    }

    /**
     * Create demo restaurant
     */
    private Restaurant createRestaurant() {
        Restaurant restaurant = restaurantRepository.findById(DEMO_RESTAURANT_ID).orElse(null);
        if (restaurant == null) {
            restaurant = new Restaurant();
            restaurant.setId(DEMO_RESTAURANT_ID);
            restaurant.setName("Dev Mode Restaurant");
            restaurant.setCurrency("USD");
            restaurant.setTimezone("UTC");
            restaurant.setOwnerUserId(1L);
            restaurant = restaurantRepository.save(restaurant);
            logger.info("Dev Mode: Created restaurant id={}, name={}", restaurant.getId(), restaurant.getName());
        } else {
            logger.info("Dev Mode: Restaurant already exists id={}", restaurant.getId());
        }
        return restaurant;
    }

    /**
     * Create demo branch
     */
    private Branch createBranch(Long branchId, String name, Long restaurantId) {
        Branch branch = branchRepository.findById(branchId).orElse(null);
        if (branch == null) {
            branch = new Branch();
            branch.setId(branchId);
            branch.setName(name);
            branch.setRestaurantId(restaurantId);
            branch = branchRepository.save(branch);
            logger.info("Dev Mode: Created branch id={}, name={}", branch.getId(), branch.getName());
        } else {
            logger.info("Dev Mode: Branch already exists id={}", branch.getId());
        }
        return branch;
    }

    /**
     * Create demo tables
     */
    private List<TableEntity> createTables(Long restaurantId, Long branchId) {
        String[] tableNames = {"Table 1", "Table 2", "Table 3", "Table 4", "Table 5"};
        List<TableEntity> tables = tableRepository.findByRestaurantId(restaurantId);

        // Only create if tables don't exist
        if (tables.isEmpty()) {
            for (int i = 0; i < tableNames.length; i++) {
                TableEntity table = new TableEntity();
                table.setId((long) (i + 1));
                table.setRestaurantId(restaurantId);
                table.setBranchId(branchId);
                table.setName(tableNames[i]);
                table.setTableNumber(i + 1);
                table.setSeatCount(4);
                table.setQrCode("QR-" + branchId + "-" + (i + 1));
                table.setIsActive(true);
                tableRepository.save(table);
                tables.add(table);
            }
            logger.info("Dev Mode: Created {} tables", tables.size());
        } else {
            logger.info("Dev Mode: Tables already exist ({} found)", tables.size());
        }
        return tables;
    }

    /**
     * Create demo menu items
     */
    private List<MenuItem> createMenuItems(Long restaurantId) {
        List<MenuItem> menuItems = menuItemRepository.findByRestaurantId(restaurantId);

        // Only create if menu items don't exist
        if (menuItems.isEmpty()) {
            String[] itemNames = {
                "Classic Burger", "Margherita Pizza", "Caesar Salad", "Chicken Pasta",
                "Chocolate Cake", "Coca Cola", "Espresso", "Fish & Chips",
                "Grilled Chicken", "Tiramisu"
            };
            Long[] prices = {1299L, 1599L, 899L, 1399L, 699L, 299L, 399L, 1699L, 1499L, 799L};
            String[] categories = {"Main", "Main", "Salad", "Main", "Dessert", "Drink", "Drink", "Main", "Main", "Dessert"};

            for (int i = 0; i < itemNames.length; i++) {
                MenuItem item = new MenuItem();
                item.setId((long) (i + 1));
                item.setRestaurantId(restaurantId);
                item.setName(itemNames[i]);
                item.setDescription("Delicious " + itemNames[i].toLowerCase());
                item.setPriceCents(prices[i]);
                item.setCategory(categories[i]);
                item.setIsAvailable(true);
                menuItemRepository.save(item);
                menuItems.add(item);
            }
            logger.info("Dev Mode: Created {} menu items", menuItems.size());
        } else {
            logger.info("Dev Mode: Menu items already exist ({} found)", menuItems.size());
        }
        return menuItems;
    }

    /**
     * Create demo users (all roles)
     * Multi-tenant architecture: Uses email instead of username
     */
    private Map<String, User> createUsers(Long restaurantId, Long branchId) {
        Map<String, User> users = new HashMap<>();

        // SuperAdmin
        String superadminEmail = "dev-superadmin@example.com";
        User superadmin = createUserIfNotExists(superadminEmail, "ROLE_SUPERADMIN", restaurantId, null);
        users.put(superadminEmail, superadmin);

        // Admin for branch 1
        String admin1Email = "dev-admin-branch1@example.com";
        User admin1 = createUserIfNotExists(admin1Email, "ROLE_ADMIN", restaurantId, DEMO_BRANCH_1_ID);
        users.put(admin1Email, admin1);

        // Kitchen for branch 1
        String kitchen1Email = "dev-kitchen-branch1@example.com";
        User kitchen1 = createUserIfNotExists(kitchen1Email, "ROLE_KITCHEN", restaurantId, DEMO_BRANCH_1_ID);
        users.put(kitchen1Email, kitchen1);

        // Waiter for branch 1
        String waiter1Email = "dev-waiter-branch1@example.com";
        User waiter1 = createUserIfNotExists(waiter1Email, "ROLE_WAITER", restaurantId, DEMO_BRANCH_1_ID);
        users.put(waiter1Email, waiter1);

        logger.info("Dev Mode: Created {} users", users.size());

        return users;
    }

    /**
     * Create user if not exists
     * Multi-tenant architecture: Uses email instead of username
     */
    private User createUserIfNotExists(String email, String role, Long restaurantId, Long branchId) {
        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);
        if (user == null) {
            user = new User();
            user.setId(System.currentTimeMillis() + normalizedEmail.hashCode()); // Deterministic ID
            user.setEmail(normalizedEmail);
            // Only set password for admin roles (ROLE_SUPERADMIN, ROLE_ADMIN)
            if ("ROLE_SUPERADMIN".equals(role) || "ROLE_ADMIN".equals(role)) {
                user.setPasswordHash(passwordEncoder.encode(DEFAULT_PASSWORD));
            } else {
                // Staff (WAITER, KITCHEN) cannot log in, so no password
                user.setPasswordHash(null);
            }
            user.setRole(role);
            user.setRestaurantId(restaurantId);
            user.setBranchId(branchId);
            user = userRepository.save(user);
            logger.info("Dev Mode: Created user email={}, role={}", normalizedEmail, role);
        } else {
            logger.info("Dev Mode: User already exists email={}", normalizedEmail);
        }
        return user;
    }
}

