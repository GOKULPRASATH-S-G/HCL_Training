package com.training.booksapi.service;

import com.training.booksapi.exception.InvalidSortException;
import com.training.booksapi.exception.MemberNotFoundException;
import com.training.booksapi.model.Member;
import com.training.booksapi.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Member use cases. Constructor injection; reads are read-only transactions, writes are transactions.
 */
@Service
public class MemberService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "fullName", "email");

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public Page<Member> findAll(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new InvalidSortException(order.getProperty(), SORTABLE_FIELDS);
            }
        }
        return memberRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Member getById(Long id) {
        return memberRepository.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }

    @Transactional
    public Member create(Member member) {
        member.setId(null);
        return memberRepository.saveAndFlush(member);
    }

    /** Full replacement. An unknown id is a 404: PUT never creates a member. */
    @Transactional
    public Member replace(Long id, Member replacement) {
        Member existing = getById(id);
        existing.setFullName(replacement.getFullName());
        existing.setEmail(replacement.getEmail());
        existing.setPhone(replacement.getPhone());
        return memberRepository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!memberRepository.existsById(id)) {
            throw new MemberNotFoundException(id);
        }
        memberRepository.deleteById(id);
    }
}
