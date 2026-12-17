package com.petportal.common.exception;

/** Acting user's role is not allowed to invoke the requested operation (403). */
public class ForbiddenRoleException extends RuntimeException {

    public ForbiddenRoleException(String message) {
        super(message);
    }
}
