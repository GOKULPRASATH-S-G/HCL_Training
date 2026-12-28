package com.petportal.common.exception;

/** Unauthenticated request or invalid/missing credentials or token (401). */
public class UnauthenticatedException extends RuntimeException {

    public UnauthenticatedException(String message) {
        super(message);
    }
}
