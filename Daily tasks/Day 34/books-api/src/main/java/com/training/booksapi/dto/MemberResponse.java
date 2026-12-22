package com.training.booksapi.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A library member")
@JacksonXmlRootElement(localName = "member")
public record MemberResponse(
        @Schema(description = "Server-assigned id", example = "1") Long id,
        @Schema(description = "Full name", example = "Alice Example") String fullName,
        @Schema(description = "Email address (lower case)", example = "alice@example.com") String email,
        @Schema(description = "Phone number, if given", example = "+91 98765 43210") String phone) {
}
