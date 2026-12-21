package com.training.booksapi.service;

import com.training.booksapi.exception.BookNotFoundException;
import com.training.booksapi.exception.InvalidSortException;
import com.training.booksapi.model.Book;
import com.training.booksapi.repository.BookRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Book use cases. Reads are paginated and sorted in the database; writes run in transactions.
 */
@Service
public class BookService {

    /** Fields a client may sort by. Anything else is rejected with 400 instead of failing deep in the database layer. */
    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "title", "year", "author.name");

    private final BookRepository bookRepository;
    private final AuthorService authorService;

    public BookService(BookRepository bookRepository, AuthorService authorService) {
        this.bookRepository = bookRepository;
        this.authorService = authorService;
    }

    /**
     * Search with paging and sorting. Null filters are ignored.
     * Title and author match case-insensitively as part of the text. All filters combine with AND.
     */
    @Transactional(readOnly = true)
    public Page<Book> search(String title, String author, Integer year, Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new InvalidSortException(order.getProperty(), SORTABLE_FIELDS);
            }
        }
        return bookRepository.findAll(matching(title, author, year), pageable);
    }

    /** Builds the WHERE clause from whichever filters were given. */
    private static Specification<Book> matching(String title, String author, Integer year) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (title != null) {
                predicates.add(cb.like(cb.lower(root.<String>get("title")), "%" + title.toLowerCase() + "%"));
            }
            if (author != null) {
                predicates.add(cb.like(cb.lower(root.get("author").<String>get("name")), "%" + author.toLowerCase() + "%"));
            }
            if (year != null) {
                predicates.add(cb.equal(root.get("year"), year));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /** Books of one author, with the author loaded in the same query (JOIN FETCH). */
    @Transactional(readOnly = true)
    public List<Book> findByAuthorId(Long authorId) {
        return bookRepository.findAllByAuthorIdWithAuthor(authorId);
    }

    @Transactional(readOnly = true)
    public Book getById(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    @Transactional
    public Book create(Book newBook) {
        newBook.setId(null);
        newBook.setAuthor(authorService.findOrCreate(newBook.getAuthor().getName()));
        newBook.setBorrowed(false);
        return bookRepository.saveAndFlush(newBook);
    }

    /** Full replacement: copies every field onto the stored row. The id and version are kept. */
    @Transactional
    public Book update(Long id, Book replacement) {
        Book existing = getById(id);
        existing.setTitle(replacement.getTitle());
        existing.setAuthor(authorService.findOrCreate(replacement.getAuthor().getName()));
        existing.setIsbn(replacement.getIsbn());
        existing.setYear(replacement.getYear());
        return bookRepository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }
}
