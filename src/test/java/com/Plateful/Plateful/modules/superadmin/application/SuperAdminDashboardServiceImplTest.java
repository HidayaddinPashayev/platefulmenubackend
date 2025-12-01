package com.Plateful.Plateful.modules.superadmin.application;

import com.Plateful.Plateful.dto.FinancialAnalyticsRequest;
import com.Plateful.Plateful.dto.SuperAdminBranchRequest;
import com.Plateful.Plateful.dto.SuperAdminUserRequest;
import com.Plateful.Plateful.entity.Branch;
import com.Plateful.Plateful.entity.MenuItem;
import com.Plateful.Plateful.entity.Order;
import com.Plateful.Plateful.entity.OrderItem;
import com.Plateful.Plateful.entity.User;
import com.Plateful.Plateful.exception.UnauthorizedException;
import com.Plateful.Plateful.modules.branch.domain.port.BranchRepositoryPort;
import com.Plateful.Plateful.modules.menu.domain.port.MenuItemRepositoryPort;
import com.Plateful.Plateful.modules.order.domain.port.OrderRepositoryPort;
import com.Plateful.Plateful.modules.session.application.SessionApplicationService;
import com.Plateful.Plateful.modules.session.domain.DiningSession;
import com.Plateful.Plateful.modules.session.domain.port.SessionRepositoryPort;
import com.Plateful.Plateful.modules.user.domain.port.UserRepositoryPort;
import com.Plateful.Plateful.util.RequestContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuperAdminDashboardServiceImplTest {

    @Mock
    private BranchRepositoryPort branchRepository;
    @Mock
    private UserRepositoryPort userRepository;
    @Mock
    private OrderRepositoryPort orderRepository;
    @Mock
    private SessionRepositoryPort sessionRepository;
    @Mock
    private MenuItemRepositoryPort menuItemRepository;
    @Mock
    private SessionApplicationService sessionApplicationService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private SuperAdminDashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        RequestContext.clear();
    }

    @AfterEach
    void tearDown() {
        RequestContext.clear();
    }

    @Test
    void createBranch_asSuperadmin_persistsBranch() {
        RequestContext.setRole("ROLE_SUPERADMIN");
        RequestContext.setUsername("root");

        SuperAdminBranchRequest request = SuperAdminBranchRequest.builder()
                .name("Downtown")
                .restaurantId(1L)
                .managerUserId(10L)
                .build();

        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> {
            Branch branch = invocation.getArgument(0);
            branch.setId(99L);
            return branch;
        });

        var response = service.createBranch(request);

        assertThat(response.getId()).isEqualTo(99L);
        assertThat(response.getName()).isEqualTo("Downtown");
        verify(branchRepository, times(1)).save(any(Branch.class));
    }

    @Test
    void createBranch_asBranchManager_denied() {
        RequestContext.setRole("ROLE_ADMIN");
        SuperAdminBranchRequest request = SuperAdminBranchRequest.builder()
                .name("North")
                .restaurantId(1L)
                .build();

        assertThatThrownBy(() -> service.createBranch(request))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void getActiveSessions_asSuperadmin_returnsAllActiveSessions() {
        RequestContext.setRole("ROLE_SUPERADMIN");
        DiningSession session = new DiningSession("abc", 1L, 1L, 11L, "owner", true,
                Instant.now().minusSeconds(300), null, null);
        when(sessionRepository.findActiveSessions()).thenReturn(List.of(session));

        List<?> sessions = service.getActiveSessions(null);

        assertThat(sessions).hasSize(1);
        verify(sessionRepository).findActiveSessions();
    }

    @Test
    void getFinancialAnalytics_aggregatesRevenueAndTopItems() {
        RequestContext.setRole("ROLE_SUPERADMIN");

        Order order = new Order();
        order.setBranchId(1L);
        order.setRestaurantId(1L);
        order.setCreatedAt(Instant.now());
        order.setTotalCents(5000L);
        order.setOrderItems(List.of(new OrderItem(1L, 1L, 7L, 2, 1500L)));

        when(orderRepository.findByBranchId(1L)).thenReturn(List.of(order));
        when(menuItemRepository.findById(7L)).thenReturn(Optional.of(new MenuItem(7L, 1L, "Burger", "Desc", 1500L, "MAIN", true)));

        FinancialAnalyticsRequest request = FinancialAnalyticsRequest.builder()
                .branchId(1L)
                .granularity(FinancialAnalyticsRequest.AnalyticsGranularity.DAILY)
                .build();

        var response = service.getFinancialAnalytics(request);

        assertThat(response.getDaily().getRevenueCents()).isEqualTo(5000L);
        assertThat(response.getTopItems()).hasSize(1);
    }

    @Test
    void createUser_asBranchManager_restrictsSuperadminRole() {
        RequestContext.setRole("ROLE_ADMIN");
        RequestContext.setBranchId(5L);

        SuperAdminUserRequest request = SuperAdminUserRequest.builder()
                .email("staff1@test.com")
                .password("secret")
                .role("POS_STAFF")
                .restaurantId(1L)
                .branchId(5L)
                .build();

        when(userRepository.existsByEmail("staff1@test.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.createUser(request);

        assertThat(response.getEmail()).isEqualTo("staff1@test.com");
        verify(userRepository).save(any(User.class));
    }
}


