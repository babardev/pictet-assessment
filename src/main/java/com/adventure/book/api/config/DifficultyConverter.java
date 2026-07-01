package com.adventure.book.api.config;

import com.adventure.book.api.model.Difficulty;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class DifficultyConverter implements Converter<String, Difficulty> {

    @Override
    public Difficulty convert(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return Difficulty.valueOf(value.trim().toUpperCase());
    }
}
