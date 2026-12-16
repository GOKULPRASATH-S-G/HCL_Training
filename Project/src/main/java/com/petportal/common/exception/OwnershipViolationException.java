package com.petportal.common.exception;

/** The caller does not own the resource they are acting on (403, IDOR protection NFR-03). */
public class OwnershipViolationException extends RuntimeException {

    public OwnershipViolationException(String message) {
        super(message);
    }
}
