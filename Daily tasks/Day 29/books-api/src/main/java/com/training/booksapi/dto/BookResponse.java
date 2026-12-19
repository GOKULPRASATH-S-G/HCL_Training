package com.training.booksapi.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

/**
 * Response DTO: the body the API returns for a book, in JSON or XML.
 */
@JacksonXmlRootElement(localName = "book")
public record BookResponse(Long id, String title, String author, String isbn, int year) {
}
