package com.training.booksapi.exception;

public class LoanLimitExceededException extends RuntimeException {

    public LoanLimitExceededException(String borrower, int limit) {
        super("'" + borrower + "' already has the maximum of " + limit + " loans");
    }
}
