package com.petportal.common.exception;

/** The request is well-formed but its values are not acceptable (400). */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
