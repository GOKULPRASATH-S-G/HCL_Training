package com.training.booksapi.controller;

import com.training.booksapi.dto.BorrowRequest;
import com.training.booksapi.dto.LoanResponse;
import com.training.booksapi.mapper.LoanMapper;
import com.training.booksapi.model.Loan;
import com.training.booksapi.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Borrowing and returning books. Each borrow is one transaction: it either fully happens or changes nothing.
 */
@Tag(name = "Loans", description = "Borrow and return books. A book can be on loan to one borrower at a time.")
@RestController
public class LoanController {

    private final LoanService loanService;
    private final LoanMapper loanMapper;

    public LoanController(LoanService loanService, LoanMapper loanMapper) {
        this.loanService = loanService;
        this.loanMapper = loanMapper;
    }

    @Operation(summary = "Borrow a book",
            description = "Marks the book as borrowed and records a loan, in one transaction. "
                    + "Fails with 409 if the book is already borrowed or the borrower already has 3 loans. "
                    + "A failed borrow changes nothing (it is rolled back).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Borrowed. The Location header holds the URL of the loan."),
            @ApiResponse(responseCode = "400", description = "The borrower name is missing"),
            @ApiResponse(responseCode = "404", description = "No book has this id"),
            @ApiResponse(responseCode = "409", description = "Book already borrowed, borrower limit reached, or a concurrent change")
    })
    @PostMapping("/api/v1/books/{id}/borrow")
    public ResponseEntity<LoanResponse> borrow(@Parameter(description = "Book id", example = "1") @PathVariable Long id,
                                               @Valid @RequestBody BorrowRequest request) {
        Loan loan = loanService.borrow(id, request.borrower());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/loans/{id}")
                .buildAndExpand(loan.getId())
                .toUri();
        return ResponseEntity.created(location).body(loanMapper.toResponse(loan));
    }

    @Operation(summary = "List open loans", description = "All loans, or only the loans of one borrower (ignoring case).")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "The loans, possibly an empty array")})
    @GetMapping("/api/v1/loans")
    public List<LoanResponse> list(@Parameter(description = "Borrower name", example = "alice")
                                   @RequestParam(required = false) String borrower) {
        return loanService.list(borrower).stream().map(loanMapper::toResponse).toList();
    }

    @Operation(summary = "Return a book", description = "Removes the loan and makes the book available again.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Returned. The response body is empty."),
            @ApiResponse(responseCode = "404", description = "No loan has this id")
    })
    @DeleteMapping("/api/v1/loans/{id}")
    public ResponseEntity<Void> giveBack(@Parameter(description = "Loan id", example = "1") @PathVariable Long id) {
        loanService.giveBack(id);
        return ResponseEntity.noContent().build();
    }
}
