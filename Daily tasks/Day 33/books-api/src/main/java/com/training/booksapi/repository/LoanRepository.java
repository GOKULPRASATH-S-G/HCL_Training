package com.training.booksapi.repository;

import com.training.booksapi.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findAllByOrderByIdAsc();

    /** Derived query: WHERE LOWER(borrower_name) = LOWER(?) ORDER BY id */
    List<Loan> findByBorrowerNameIgnoreCaseOrderByIdAsc(String borrowerName);

    /** Derived query: SELECT COUNT(*) WHERE LOWER(borrower_name) = LOWER(?) */
    long countByBorrowerNameIgnoreCase(String borrowerName);
}
