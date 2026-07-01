package com.adventure.book.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Book {
    private String title;
    private String author;
    private Difficulty difficulty;
    private Set<String> categories;
    private List<Section> sections;

    @Builder.Default
    private boolean valid = true;

    private List<String> validationErrors;
}
