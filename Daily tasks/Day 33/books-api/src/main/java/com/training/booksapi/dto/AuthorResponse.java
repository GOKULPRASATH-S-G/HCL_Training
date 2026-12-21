package com.training.booksapi.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * An author as returned by the API, in JSON or XML.
 */
@Schema(description = "An author. An author is created automatically when a book is saved under a new name.")
@JacksonXmlRootElement(localName = "author")
public record AuthorResponse(
        @Schema(description = "Server-assigned id", example = "1") Long id,
        @Schema(description = "Author name", example = "Robert C. Martin") String name) {
}
