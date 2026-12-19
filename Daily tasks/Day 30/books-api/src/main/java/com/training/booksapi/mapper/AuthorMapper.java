package com.training.booksapi.mapper;

import com.training.booksapi.dto.AuthorResponse;
import com.training.booksapi.model.Author;
import org.springframework.stereotype.Component;

@Component
public class AuthorMapper {

    public AuthorResponse toResponse(Author author) {
        return new AuthorResponse(author.getId(), author.getName());
    }
}
