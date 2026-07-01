package com.adventure.book.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookRequest {
    private String title;
    private String author;
    private Difficulty difficulty;
    private Set<String> categories;
    private List<Section> sections;

    public Book toBook() {
        return Book.builder()
                .title(title)
                .author(author)
                .difficulty(difficulty)
                .categories(categories)
                .sections(sections)
                .build();
    }
}