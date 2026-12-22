package com.training.booksapi.service;

import com.training.booksapi.exception.BookAlreadyBorrowedException;
import com.training.booksapi.exception.BookNotFoundException;
import com.training.booksapi.exception.LoanLimitExceededException;
import com.training.booksapi.exception.LoanNotFoundException;
import com.training.booksapi.model.Book;
import com.training.booksapi.model.Loan;
import com.training.booksapi.repository.BookRepository;
import com.training.booksapi.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Borrowing and returning books.
 *
 * borrow() is ONE transaction. It changes the book AND inserts the loan. If any step throws,
 * both changes are rolled back, so the database never shows a book as borrowed without a loan.
 */
@Service
public class LoanService {

    static final int MAX_LOANS_PER_BORROWER = 3;

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public LoanService(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public Loan borrow(Long bookId, String borrowerName) {
        String borrower = borrowerName.trim();

        Book book = bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        if (book.isBorrowed()) {
            throw new BookAlreadyBorrowedException(bookId);
        }

        // Write 1: mark the book as borrowed. The UPDATE checks @Version, so a concurrent borrow fails here.
        book.setBorrowed(true);
        bookRepository.saveAndFlush(book);

        // Write 2: record the loan.
        Loan loan = loanRepository.saveAndFlush(new Loan(book, borrower, LocalDateTime.now()));

        // Business rule. It is checked AFTER the writes on purpose, so the rollback has something to undo.
        // In production code this check would normally come first, before anything is written.
        long activeLoans = loanRepository.countByBorrowerNameIgnoreCase(borrower);
        if (activeLoans > MAX_LOANS_PER_BORROWER) {
            throw new LoanLimitExceededException(borrower, MAX_LOANS_PER_BORROWER);
        }
        return loan;
    }

    /** Returns a book: removes the loan and marks the book as available. */
    @Transactional
    public void giveBack(Long loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new LoanNotFoundException(loanId));
        Book book = loan.getBook();
        book.setBorrowed(false);
        loanRepository.delete(loan);
        bookRepository.saveAndFlush(book);
    }

    @Transactional(readOnly = true)
    public List<Loan> list(String borrowerName) {
        return borrowerName == null
                ? loanRepository.findAllByOrderByIdAsc()
                : loanRepository.findByBorrowerNameIgnoreCaseOrderByIdAsc(borrowerName.trim());
    }
}
