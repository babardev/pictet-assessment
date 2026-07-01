package com.adventure.book.api.service;

import com.adventure.book.api.exception.BookNotFoundException;
import com.adventure.book.api.exception.InvalidBookException;
import com.adventure.book.api.model.*;
import com.adventure.book.api.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.util.List;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;



@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        loadBooksFromResources();
    }

    private void loadBooksFromResources() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:books/*.json");

            for (Resource resource : resources) {
                loadBookResource(resource);
            }
        } catch (IOException e) {
            log.error("Failed to scan book resources: {}", e.getMessage());
        }
    }

    private void loadBookResource(Resource resource) {
        try {
            Book book = objectMapper.readValue(resource.getInputStream(), Book.class);
            validateBook(book);
            bookRepository.save(book);
            //log.info("Loaded book: {} by {}", book.getTitle(), book.getAuthor());
        } catch (IOException e) {
            log.error("Failed to load book from {}: {}", resource.getFilename(), e.getMessage());
        }
    }

    private void validateBook(Book book) {
        List<String> errors = new ArrayList<>();

        // Checking exactly one BEGIN section
        long beginCount = book.getSections().stream()
                .filter(s -> s.getType() == com.adventure.book.api.model.SectionType.BEGIN)
                .count();
        if (beginCount == 0) {
            errors.add("Book has no beginning section");
        } else if (beginCount > 1) {
            errors.add("Book has multiple beginning sections");
        }

        // Checking at least one END section
        long endCount = book.getSections().stream()
                .filter(s -> s.getType() == com.adventure.book.api.model.SectionType.END)
                .count();
        if (endCount == 0) {
            errors.add("Book has no ending sections");
        }

        // Collecting all valid section IDs
        Set<Integer> validIds = book.getSections().stream()
                .map(Section::getId)
                .collect(Collectors.toSet());

        // Checking invalid next section ids and missing options
        for (var section : book.getSections()) {

            if (section.getOptions() != null) {
                for (var option : section.getOptions()) {
                    if (option.getGotoId() != null && !validIds.contains(option.getGotoId())) {
                        errors.add("Invalid next section id: " + option.getGotoId() +
                                " in section " + section.getId());
                    }
                }
            }

            // Checking Non ending sections options
            if (section.getType() != com.adventure.book.api.model.SectionType.END &&
                    (section.getOptions() == null || section.getOptions().isEmpty())) {
                errors.add("Non ending section " + section.getId() + " has no options");
            }
        }

        if (!errors.isEmpty()) {
            book.setValid(false);
            book.setValidationErrors(errors);
            log.warn("Book {} is invalid: {}", book.getTitle(), errors);
        }
    }

    public List<BookSummary> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<BookSummary> searchBooks(String title, String author, String category, Difficulty difficulty) {
        return bookRepository.search(title, author, category, difficulty);
    }

    public Book getBookDetails(String title) {
        return bookRepository.findByTitle(title)
                .orElseThrow(() -> new BookNotFoundException("Book not found: " + title));
    }

    public Book addCategories(String title, List<String> categories) {
        Book book = getBookDetails(title);
        if (book.getCategories() == null) {
            book.setCategories(new java.util.HashSet<>());
        }
        book.getCategories().addAll(categories);
        return book;
    }

    public Book removeCategories(String title, List<String> categories) {
        Book book = getBookDetails(title);
        if (book.getCategories() != null) {
            book.getCategories().removeAll(categories);
        }
        return book;
    }

    public Book addBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new InvalidBookException("Book title is required");
        }

        if (bookRepository.existsByTitle(book.getTitle())) {
            throw new InvalidBookException("Book with title " + book.getTitle() + " already exists");
        }

        validateBook(book);

        return bookRepository.save(book);
    }
}
