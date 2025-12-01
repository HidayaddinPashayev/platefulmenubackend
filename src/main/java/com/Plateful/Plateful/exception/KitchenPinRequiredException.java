package com.Plateful.Plateful.exception;

/**
 * Signals that the kitchen PIN flow must be re-run because the anonymous cookie
 * token is missing or no longer valid.
 */
public class KitchenPinRequiredException extends RuntimeException {

    private final Long branchId;

    public KitchenPinRequiredException(Long branchId, String message) {
        super(message);
        this.branchId = branchId;
    }

    public Long getBranchId() {
        return branchId;
    }
}


