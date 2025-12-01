package com.Plateful.Plateful.config;

import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.entity.Restaurant;
import com.Plateful.Plateful.entity.TableEntity;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.table.domain.port.TableRepositoryPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.repository.RestaurantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;

/**
 * Seeds minimal data in Firebase on startup (idempotent best-effort).
 * If Firebase is unavailable, logs warnings but does not block application startup.
 */
@Component
public class FirebaseSeedData {

    private static final Logger log = LoggerFactory.getLogger(FirebaseSeedData.class);

    @Autowired
    private UserRepositoryPort userRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private TableRepositoryPort tableRepository;

    @Autowired
    private MenuItemRepositoryPort menuItemRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @PostConstruct
    public void seed() {
        if (!seedEnabled) {
            log.info("Seed data is disabled via app.seed.enabled=false");
            return;
        }

        try {
            log.info("Starting Firebase seed data initialization...");
            
            // STEP 1: Restaurant MUST be created first (superadmin depends on it)
            Restaurant restaurant = null;
            try {
                Long restaurantId = 1L;
                restaurant = restaurantRepository.findById(restaurantId).orElse(null);
                
                if (restaurant == null) {
                    log.info("Creating restaurant with ID: {}", restaurantId);
                    restaurant = new Restaurant();
                    restaurant.setId(restaurantId);
                    restaurant.setName("Demo Restaurant");
                    restaurant.setOwnerUserId(1L);
                    restaurant.setOwnerEmail("superadmin@example.com");
                    restaurant.setCurrency("USD");
                    restaurant.setTimezone("UTC");
                    restaurant = restaurantRepository.save(restaurant);
                    log.info("✅ Successfully seeded restaurant: {} (ID: {})", restaurant.getName(), restaurant.getId());
                } else {
                    log.info("Restaurant already exists: {} (ID: {})", restaurant.getName(), restaurant.getId());
                }
            } catch (Exception e) {
                log.error("❌ CRITICAL: Failed to seed restaurant. Superadmin login will fail without restaurant. Error: {}", e.getMessage(), e);
                // Don't continue if restaurant creation fails - superadmin needs it
                return;
            }

            // STEP 2: Superadmin user (Multi-tenant: uses email instead of username)
            // CRITICAL: This user MUST exist for login to work
            try {
                String superadminEmail = "superadmin@example.com";
                String superadminPassword = "superadmin123";
                String normalizedEmail = superadminEmail.trim().toLowerCase();
                
                // Check if user exists
                User existingUser = userRepository.findByEmail(normalizedEmail).orElse(null);
                
                if (existingUser == null) {
                    log.info("Creating superadmin user with email: {}", normalizedEmail);
                    User sa = new User();
                    sa.setId(1L);
                    sa.setEmail(normalizedEmail);
                    
                    // Encode password with BCrypt before storing
                    String encodedPassword = passwordEncoder.encode(superadminPassword);
                    sa.setPasswordHash(encodedPassword);
                    sa.setRole("ROLE_SUPERADMIN");
                    sa.setRestaurantId(restaurant.getId()); // Use the restaurant ID from step 1
                    sa.setBranchId(null); // SUPERADMIN doesn't have branchId
                    
                    sa = userRepository.save(sa);
                    log.info("✅ Successfully seeded superadmin user:");
                    log.info("   - Email: {}", sa.getEmail());
                    log.info("   - Password: {} (BCrypt encoded)", superadminPassword);
                    log.info("   - Role: {}", sa.getRole());
                    log.info("   - RestaurantId: {}", sa.getRestaurantId());
                    log.info("   - UserId: {}", sa.getId());
                    
                    // Verify the user was created correctly
                    User verified = userRepository.findByEmail(normalizedEmail).orElse(null);
                    if (verified != null) {
                        log.info("✅ Verification: Superadmin user found in database");
                        // Verify password can be matched
                        boolean passwordMatches = passwordEncoder.matches(superadminPassword, verified.getPasswordHash());
                        if (passwordMatches) {
                            log.info("✅ Verification: Password encoding/verification works correctly");
                        } else {
                            log.error("❌ CRITICAL: Password verification failed! Login will not work.");
                        }
                    } else {
                        log.error("❌ CRITICAL: User was saved but cannot be retrieved! Login will fail.");
                    }
                } else {
                    log.info("Superadmin user already exists:");
                    log.info("   - Email: {}", existingUser.getEmail());
                    log.info("   - Role: {}", existingUser.getRole());
                    log.info("   - RestaurantId: {}", existingUser.getRestaurantId());
                    log.info("   - Has Password: {}", existingUser.getPasswordHash() != null && !existingUser.getPasswordHash().isBlank());
                    
                    // Verify password if user exists
                    if (existingUser.getPasswordHash() != null && !existingUser.getPasswordHash().isBlank()) {
                        boolean passwordMatches = passwordEncoder.matches(superadminPassword, existingUser.getPasswordHash());
                        if (passwordMatches) {
                            log.info("✅ Verification: Existing superadmin password is correct");
                        } else {
                            log.warn("⚠️  WARNING: Existing superadmin password does not match 'superadmin123'. User may need password reset.");
                        }
                    } else {
                        log.error("❌ CRITICAL: Existing superadmin user has no password! Login will fail.");
                    }
                }
            } catch (Exception e) {
                log.error("❌ CRITICAL: Failed to seed superadmin user. Login will not work. Error: {}", e.getMessage(), e);
            }

            // Tables
            try {
                Arrays.asList("A1", "A2", "A3").forEach(name -> {
                    try {
                        TableEntity t = new TableEntity();
                        t.setRestaurantId(1L);
                        t.setName(name);
                        t.setSeatCount(4);
                        tableRepository.save(t);
                        log.debug("Seeded table: {}", name);
                    } catch (Exception e) {
                        log.warn("Failed to seed table {}: {}", name, e.getMessage());
                    }
                });
            } catch (Exception e) {
                log.warn("Failed to seed tables: {}", e.getMessage());
            }

            // Menu Items (5)
            try {
                String[] items = { "Burger", "Pizza", "Pasta", "Salad", "Soda" };
                for (int i = 0; i < items.length; i++) {
                    try {
                        MenuItem mi = new MenuItem();
                        mi.setRestaurantId(1L);
                        mi.setName(items[i]);
                        mi.setDescription(items[i] + " delicious");
                        mi.setPriceCents(500L + i * 100L);
                        mi.setCategory("Main");
                        mi.setIsAvailable(true);
                        menuItemRepository.save(mi);
                        log.debug("Seeded menu item: {}", items[i]);
                    } catch (Exception e) {
                        log.warn("Failed to seed menu item {}: {}", items[i], e.getMessage());
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to seed menu items: {}", e.getMessage());
            }

            log.info("Firebase seed data initialization completed (with possible warnings above)");
        } catch (Exception e) {
            log.error("Critical error during seed data initialization. Application will continue, but seed data may be incomplete.", e);
            // Don't throw - allow application to start even if seeding fails
        }
    }
}
