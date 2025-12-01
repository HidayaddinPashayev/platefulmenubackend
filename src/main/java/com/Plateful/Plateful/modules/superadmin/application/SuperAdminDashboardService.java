package com.Plateful.Plateful.modules.superadmin.application;

import com.Plateful.Plateful.dto.AdminSummaryDTO;
import com.Plateful.Plateful.dto.BranchSummaryDTO;
import com.Plateful.Plateful.dto.FinancialAnalyticsRequest;
import com.Plateful.Plateful.dto.FinancialAnalyticsResponse;
import com.Plateful.Plateful.dto.MenuItemSummaryDTO;
import com.Plateful.Plateful.dto.PosSessionDTO;
import com.Plateful.Plateful.dto.PosSessionOverrideRequest;
import com.Plateful.Plateful.dto.RestaurantSummaryDTO;
import com.Plateful.Plateful.dto.SuperAdminBranchRequest;
import com.Plateful.Plateful.dto.SuperAdminBranchResponse;
import com.Plateful.Plateful.dto.SuperAdminUserRequest;
import com.Plateful.Plateful.dto.SuperAdminUserResponse;
import com.Plateful.Plateful.dto.ResetPasswordRequest;
import com.Plateful.Plateful.dto.ResetPasswordResponse;
import com.Plateful.Plateful.dto.SuperAdminUserUpdateRequest;
import com.Plateful.Plateful.dto.TableSummaryDTO;

import java.util.List;

public interface SuperAdminDashboardService {

    RestaurantSummaryDTO getCurrentRestaurant();

    List<AdminSummaryDTO> getRestaurantAdmins();

    List<BranchSummaryDTO> getRestaurantBranches();

    List<MenuItemSummaryDTO> getRestaurantMenu();

    List<TableSummaryDTO> getRestaurantTables();

    List<SuperAdminBranchResponse> getAllBranches();

    SuperAdminBranchResponse getBranch(Long branchId);

    SuperAdminBranchResponse createBranch(SuperAdminBranchRequest request);

    SuperAdminBranchResponse updateBranch(Long branchId, SuperAdminBranchRequest request);

    void deleteBranch(Long branchId);

    List<SuperAdminUserResponse> listUsers(Long branchId);

    SuperAdminUserResponse createUser(SuperAdminUserRequest request);

    SuperAdminUserResponse updateUser(String email, SuperAdminUserUpdateRequest request); // Multi-tenant: Uses email instead of username

    void deleteUser(String email); // Multi-tenant: Uses email instead of username

    ResetPasswordResponse resetAdminPassword(Long adminId, ResetPasswordRequest request); // Reset password for admin by adminUserId

    FinancialAnalyticsResponse getFinancialAnalytics(FinancialAnalyticsRequest request);

    List<PosSessionDTO> getActiveSessions(Long branchId);

    PosSessionDTO overrideSession(PosSessionOverrideRequest request);
}


