package com.petportal.common.exception;

/** A domain rule was broken, e.g. adopting a pet that is already adopted (409). */
public class BusinessRuleViolationException extends RuntimeException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
