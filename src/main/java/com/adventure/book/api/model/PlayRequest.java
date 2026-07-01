package com.adventure.book.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayRequest {
    private Integer sectionId;
    private String playerName;
    private String bookTitle;
    private int optionIndex;
}
