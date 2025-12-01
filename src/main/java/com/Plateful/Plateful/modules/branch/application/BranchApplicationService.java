package com.Plateful.Plateful.modules.branch.application;

import com.Plateful.Plateful.dto.BranchDTO;
import com.Plateful.Plateful.dto.CreateBranchRequest;
import com.Plateful.Plateful.dto.UpdateBranchRequest;

import java.util.List;

public interface BranchApplicationService {
    BranchDTO createBranch(CreateBranchRequest request, String requesterRole, Long requesterRestaurantId);

    BranchDTO getBranch(Long branchId, String requesterRole, Long requesterRestaurantId);

    List<BranchDTO> listBranches(Long restaurantId, String requesterRole, Long requesterRestaurantId);

    BranchDTO updateBranch(Long branchId, UpdateBranchRequest request, String requesterRole,
            Long requesterRestaurantId);

    void deleteBranch(Long branchId, String requesterRole, Long requesterRestaurantId);

    BranchDTO assignAdmin(Long branchId, Long adminUserId, String requesterRole, Long requesterRestaurantId);

    BranchDTO unassignAdmin(Long branchId, String requesterRole, Long requesterRestaurantId);
}
