package com.Plateful.Plateful.modules.branch.domain.port;

import com.Plateful.Plateful.entity.Branch;

import java.util.List;
import java.util.Optional;

public interface BranchRepositoryPort {
    Optional<Branch> findById(Long id);
    
    List<Branch> findByRestaurantId(Long restaurantId);
    
    List<Branch> findByAdminUserId(Long adminUserId);
    
    Branch save(Branch branch);
    
    void deleteById(Long id);
    
    List<Branch> findAll();
}

