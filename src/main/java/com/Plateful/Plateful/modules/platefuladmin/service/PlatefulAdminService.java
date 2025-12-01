package com.Plateful.Plateful.modules.platefuladmin.service;

import com.Plateful.Plateful.modules.platefuladmin.dto.CreateAdminForBranchRequest;
import com.Plateful.Plateful.modules.platefuladmin.dto.CreateRestaurantWithSuperAdminRequest;
import com.Plateful.Plateful.modules.platefuladmin.dto.RestaurantWithSuperAdminResponse;

public interface PlatefulAdminService {
    RestaurantWithSuperAdminResponse createRestaurantWithSuperAdmin(CreateRestaurantWithSuperAdminRequest request);
    Long createAdminForBranch(CreateAdminForBranchRequest request);
}

