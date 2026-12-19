package com.training.booksapi.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "author")
public record AuthorResponse(Long id, String name) {
}
