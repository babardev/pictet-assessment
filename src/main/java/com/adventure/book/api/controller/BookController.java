package com.adventure.book.api.controller;

import com.adventure.book.api.model.*;
import com.adventure.book.api.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<List<BookSummary>> getBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Difficulty difficulty) {

        List<BookSummary> books;
        if (title != null || author != null || category != null || difficulty != null) {
            books = bookService.searchBooks(title, author, category, difficulty);
        } else {
            books = bookService.getAllBooks();
        }
        return ResponseEntity.ok(books);
    }

    @GetMapping("/{title}")
    public ResponseEntity<Book> getBookDetails(@PathVariable String title) {
        return ResponseEntity.ok(bookService.getBookDetails(title));
    }

    @PostMapping("/{title}/categories")
    public ResponseEntity<Book> addCategory(@PathVariable String title, @RequestBody CategoryUpdateRequest request) {
        return ResponseEntity.ok(bookService.addCategories(title, request.getCategories()));
    }

    @DeleteMapping("/{title}/categories")
    public ResponseEntity<Book> removeCategory(@PathVariable String title, @RequestBody CategoryUpdateRequest request) {
        return ResponseEntity.ok(bookService.removeCategories(title, request.getCategories()));
    }

    @PostMapping
    public ResponseEntity<Book> addBook(@RequestBody CreateBookRequest request) {
        return ResponseEntity.ok(bookService.addBook(request.toBook()));
    }
}
