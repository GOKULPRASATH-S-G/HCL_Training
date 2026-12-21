package com.training.booksapi.demo;

import com.training.booksapi.exception.BookNotFoundException;
import com.training.booksapi.model.Book;
import com.training.booksapi.repository.BookRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shows optimistic locking step by step, with no real concurrency needed:
 *   1. Reader A and reader B both load the book (version N).
 *   2. B saves first. The version becomes N+1.
 *   3. A saves its copy, which still says version N. JPA sees the mismatch and rejects it.
 * At the end the original title is restored, so the demo leaves the data as it was (the version still increases).
 */
@Service
public class VersionConflictDemo {

    private final BookRepository bookRepository;

    public VersionConflictDemo(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Map<String, Object> run(Long bookId) {
        List<String> steps = new ArrayList<>();

        // Each repository call runs in its own transaction, so these copies are detached (like two separate requests).
        Book readerA = load(bookId);
        Book readerB = load(bookId);
        String original = readerA.getTitle();
        long startVersion = readerA.getVersion();
        steps.add("Reader A and reader B both loaded the book at version " + startVersion);

        readerB.setTitle("Version demo: saved by B");
        Book savedByB = bookRepository.saveAndFlush(readerB);
        steps.add("B saved first: version " + startVersion + " -> " + savedByB.getVersion());

        readerA.setTitle("Version demo: saved by A");
        String outcome;
        try {
            bookRepository.saveAndFlush(readerA);
            outcome = "A's save was accepted (unexpected)";
        } catch (OptimisticLockingFailureException ex) {
            outcome = "A's save was REJECTED because the row changed (version " + startVersion + " is out of date)";
        }
        steps.add(outcome);

        Book restored = load(bookId);
        restored.setTitle(original);
        bookRepository.saveAndFlush(restored);
        steps.add("Original title restored (version " + restored.getVersion() + " now)");

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("bookId", bookId);
        report.put("steps", steps);
        report.put("rejected", outcome.contains("REJECTED"));
        return report;
    }

    private Book load(Long bookId) {
        return bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
    }
}
