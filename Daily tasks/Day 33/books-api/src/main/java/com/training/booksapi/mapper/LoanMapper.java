package com.training.booksapi.mapper;

import com.training.booksapi.dto.LoanResponse;
import com.training.booksapi.model.Loan;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {

    public LoanResponse toResponse(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getBookId(), loan.getBorrowerName(), loan.getBorrowedAt());
    }
}
