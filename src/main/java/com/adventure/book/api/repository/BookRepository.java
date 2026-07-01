package com.adventure.book.api.repository;

import com.adventure.book.api.model.Book;
import com.adventure.book.api.model.BookSummary;
import com.adventure.book.api.model.Difficulty;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Repository
public class BookRepository {

    private final Map<String, Book> books = new HashMap<>();


    public List<BookSummary> findAll() {
        return books.values().stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    public List<BookSummary> search(String title, String author, String category, Difficulty difficulty) {
        return books.values().stream()
                .filter(b -> title == null || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author == null || b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> category == null || (b.getCategories() != null
                        && b.getCategories().stream().anyMatch( c -> c.equalsIgnoreCase(category.trim().toUpperCase()))))
                .filter(b -> difficulty == null || b.getDifficulty() == difficulty)
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    public Optional<Book> findByTitle(String title) {
        return Optional.ofNullable(books.get(title));
    }


    public boolean existsByTitle(String title) {
        return books.containsKey(title);
    }

    private BookSummary toSummary(Book book) {
        return BookSummary.builder()
                .title(book.getTitle())
                .author(book.getAuthor())
                .difficulty(book.getDifficulty())
                .categories(book.getCategories())
                .valid(book.isValid())
                .sectionCount(book.getSections() != null ? book.getSections().size() : 0)
                .build();
    }

    public Book save(Book book) {
        books.put(book.getTitle(), book);
        return book;
    }
}
