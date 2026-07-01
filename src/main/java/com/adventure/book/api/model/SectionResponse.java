package com.adventure.book.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SectionResponse {
    private Integer sectionId;
    private String text;
    private SectionType type;
    private List<Option> options;
    private int playerHealth;
    private boolean playerAlive;
    private String consequenceText;
    private String message;
}
