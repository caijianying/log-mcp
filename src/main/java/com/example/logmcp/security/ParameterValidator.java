package com.example.logmcp.security;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

public class ParameterValidator {

    private static final Pattern DATE_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    private static final List<String> VALID_LEVELS = List.of("info", "warn", "error", "debug");

    public static void validateLevel(String level) {
        if (level != null && !VALID_LEVELS.contains(level.toLowerCase())) {
            throw new IllegalArgumentException("Invalid log level: " + level);
        }
    }

    public static void validateLevels(List<String> levels) {
        if (levels != null) {
            for (String level : levels) {
                validateLevel(level);
            }
        }
    }

    public static void validateDate(String date) {
        if (date == null) {
            return;
        }

        if (!DATE_PATTERN.matcher(date).matches()) {
            throw new IllegalArgumentException("Invalid date format: " + date + " (expected YYYY-MM-DD)");
        }

        try {
            LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date: " + date, e);
        }
    }

    public static void validateKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Keyword cannot be empty");
        }

        if (keyword.length() > 500) {
            throw new IllegalArgumentException("Keyword too long (max 500 characters)");
        }
    }

    public static void validateMaxResults(int maxResults, int limit) {
        if (maxResults <= 0) {
            throw new IllegalArgumentException("maxResults must be positive");
        }

        if (maxResults > limit) {
            throw new IllegalArgumentException("maxResults exceeds limit of " + limit);
        }
    }

    public static void validateContextLines(int contextLines) {
        if (contextLines < 0 || contextLines > 10) {
            throw new IllegalArgumentException("contextLines must be between 0 and 10");
        }
    }
}