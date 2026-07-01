package com.adventure.book.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookSummary {
    private String title;
    private String author;
    private Difficulty difficulty;
    private Set<String> categories;
    private boolean valid;
    private int sectionCount;
}
