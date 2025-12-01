package com.Plateful.Plateful.modules.user.application;

import com.Plateful.Plateful.dto.UserDTO;
import com.Plateful.Plateful.dto.CreateUserRequest;
import com.Plateful.Plateful.dto.UpdateUserRequest;

import java.util.List;

/**
 * User Application Service - Multi-tenant architecture
 * Enforces tenant isolation and 1-to-1 superadmin-restaurant relationship
 */
public interface UserApplicationService {
    UserDTO createUser(CreateUserRequest request, String requesterRole, Long requesterRestaurantId);
    UserDTO getUser(String email, String requesterRole, Long requesterRestaurantId);
    List<UserDTO> listUsers(String requesterRole, Long requesterRestaurantId);
    UserDTO updateUser(String email, UpdateUserRequest request, String requesterRole, Long requesterRestaurantId);
    void deleteUser(String email, String requesterRole, Long requesterRestaurantId);
    UserDTO getCurrentUser(String email);
    UserDTO updateCurrentUser(String email, UpdateUserRequest request);
    List<UserDTO> listWaitersByBranch(Long branchId, String requesterRole, Long requesterRestaurantId);
}


