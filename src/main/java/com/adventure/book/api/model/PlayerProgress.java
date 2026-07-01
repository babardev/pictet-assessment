package com.adventure.book.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerProgress {
    private Integer currentSectionId;
    private String bookTitle;
    private int health;
    private boolean alive;
    private boolean completed;
}
