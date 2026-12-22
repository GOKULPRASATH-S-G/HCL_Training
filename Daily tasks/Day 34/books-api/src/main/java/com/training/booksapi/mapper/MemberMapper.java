package com.training.booksapi.mapper;

import com.training.booksapi.dto.MemberRequest;
import com.training.booksapi.dto.MemberResponse;
import com.training.booksapi.model.Member;
import org.springframework.stereotype.Component;

/**
 * Converts between the API shape and the entity, and normalises the input.
 */
@Component
public class MemberMapper {

    public Member toEntity(MemberRequest request) {
        return new Member(null,
                request.fullName().trim(),
                request.email().trim().toLowerCase(),
                blankToNull(request.phone()));
    }

    public MemberResponse toResponse(Member member) {
        return new MemberResponse(member.getId(), member.getFullName(), member.getEmail(), member.getPhone());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
