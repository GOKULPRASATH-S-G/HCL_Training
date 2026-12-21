package com.training.booksapi.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A book as returned by the API, in JSON or XML.
 */
@Schema(description = "A book in the catalogue")
@JacksonXmlRootElement(localName = "book")
public record BookResponse(
        @Schema(description = "Server-assigned id", example = "1") Long id,
        @Schema(description = "Title", example = "Clean Code") String title,
        @Schema(description = "Author name", example = "Robert C. Martin") String author,
        @Schema(description = "ISBN-10 or ISBN-13, without hyphens", example = "9780132350884") String isbn,
        @Schema(description = "Publication year", example = "2008") int year,
        @Schema(description = "True while the book is on loan", example = "false") boolean borrowed) {
}
