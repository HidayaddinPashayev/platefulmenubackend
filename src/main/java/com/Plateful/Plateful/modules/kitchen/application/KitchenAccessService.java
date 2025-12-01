package com.Plateful.Plateful.modules.kitchen.application;

import com.Plateful.Plateful.dto.KdsAuthStatusDTO;
import com.Plateful.Plateful.dto.KdsLoginResponseDTO;
import com.Plateful.Plateful.dto.KitchenPinInfoDTO;

/**
 * Service for Kitchen PIN and KDS token management.
 * Handles PIN verification, session creation, and access validation.
 */
public interface KitchenAccessService {

    /**
     * Get PIN information for a branch (masked, non-sensitive).
     * Used by admin/superadmin to view PIN status.
     */
    KitchenPinInfoDTO getPinInfoForBranch(Long branchId);

    /**
     * Set PIN manually for a branch.
     * PIN is hashed before storage.
     */
    KitchenPinInfoDTO setPinForBranch(Long branchId, String rawPin);

    /**
     * Generate a random 6-digit PIN for a branch.
     * Returns full PIN ONCE in response (for admin to note down).
     */
    KitchenPinInfoDTO generateRandomPinForBranch(Long branchId);

    /**
     * Verify PIN and create KDS session.
     * Returns KDS token on success.
     * Throws exception on invalid PIN.
     */
    KdsLoginResponseDTO verifyPinAndCreateSession(Long branchId, String rawPin);

    /**
     * Validate that a KDS token allows access to the specified branch.
     * Throws AccessDeniedException if token is invalid, expired, or branch mismatch.
     */
    void assertKdsTokenAllowsBranchAccess(Long branchId, String kdsToken);

    /**
     * Check if a KDS token is valid for the specified branch.
     * Returns auth status without throwing exceptions.
     */
    KdsAuthStatusDTO checkKdsAuthStatus(Long branchId, String kdsToken);
}

