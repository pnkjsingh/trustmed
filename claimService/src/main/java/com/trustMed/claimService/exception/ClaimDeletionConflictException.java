package com.trustMed.claimService.exception;

public class ClaimDeletionConflictException
        extends RuntimeException {

    public ClaimDeletionConflictException(String message) {
        super(message);
    }
}