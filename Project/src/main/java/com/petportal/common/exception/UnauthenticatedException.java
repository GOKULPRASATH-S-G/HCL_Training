package com.petportal.common.exception;

/** Missing or unknown X-Demo-User header on a protected endpoint (401). */
public class UnauthenticatedException extends RuntimeException {

    public UnauthenticatedException(String message) {
        super(message);
    }
}
