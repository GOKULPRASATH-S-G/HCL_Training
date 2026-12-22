package com.training.booksapi.exception;

public class LoanNotFoundException extends RuntimeException {

    public LoanNotFoundException(Long id) {
        super("Loan with id " + id + " was not found");
    }
}
