package com.training.booksapi.controller;

import com.training.booksapi.dto.MemberRequest;
import com.training.booksapi.dto.MemberResponse;
import com.training.booksapi.dto.PageResponse;
import com.training.booksapi.mapper.MemberMapper;
import com.training.booksapi.model.Member;
import com.training.booksapi.service.MemberService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * REST endpoints for members. The URL names the resource; the HTTP method names the action.
 *
 *   GET    /api/v1/members        list, paged            -> 200
 *   GET    /api/v1/members/{id}   one member             -> 200 | 404
 *   POST   /api/v1/members        create                 -> 201 + Location
 *   PUT    /api/v1/members/{id}   replace                -> 200 | 404
 *   DELETE /api/v1/members/{id}   delete                 -> 204 | 404
 */
@Tag(name = "Members", description = "Library members")
@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final MemberService memberService;
    private final MemberMapper memberMapper;

    public MemberController(MemberService memberService, MemberMapper memberMapper) {
        this.memberService = memberService;
        this.memberMapper = memberMapper;
    }

    @GetMapping
    public PageResponse<MemberResponse> list(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        Page<MemberResponse> page = memberService.findAll(pageable).map(memberMapper::toResponse);
        return PageResponse.of(page);
    }

    @GetMapping("/{id}")
    public MemberResponse getById(@PathVariable Long id) {
        return memberMapper.toResponse(memberService.getById(id));
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberRequest request) {
        Member saved = memberService.create(memberMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(memberMapper.toResponse(saved));
    }

    @PutMapping("/{id}")
    public MemberResponse replace(@PathVariable Long id, @Valid @RequestBody MemberRequest request) {
        return memberMapper.toResponse(memberService.replace(id, memberMapper.toEntity(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        memberService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
