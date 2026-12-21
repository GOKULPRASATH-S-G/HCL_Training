package com.training.booksapi.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "An open loan of a book")
@JacksonXmlRootElement(localName = "loan")
public record LoanResponse(
        @Schema(description = "Loan id", example = "1") Long id,
        @Schema(description = "Id of the borrowed book", example = "1") Long bookId,
        @Schema(description = "Borrower name", example = "alice") String borrower,
        @Schema(description = "When the book was borrowed", example = "2026-12-19T10:15:00") LocalDateTime borrowedAt) {
}
