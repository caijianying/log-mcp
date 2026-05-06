package com.example.logmcp.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ParameterValidatorTest {

    @Test
    void testValidateValidLevel() {
        assertDoesNotThrow(() -> ParameterValidator.validateLevel("info"));
        assertDoesNotThrow(() -> ParameterValidator.validateLevel("error"));
    }

    @Test
    void testValidateInvalidLevel() {
        assertThrows(IllegalArgumentException.class, () -> {
            ParameterValidator.validateLevel("invalid");
        });
    }

    @Test
    void testValidateValidDate() {
        assertDoesNotThrow(() -> ParameterValidator.validateDate("2026-04-30"));
    }

    @Test
    void testValidateInvalidDateFormat() {
        assertThrows(IllegalArgumentException.class, () -> {
            ParameterValidator.validateDate("2026/04/30");
        });
    }

    @Test
    void testValidateKeyword() {
        assertDoesNotThrow(() -> ParameterValidator.validateKeyword("error"));
    }

    @Test
    void testValidateEmptyKeyword() {
        assertThrows(IllegalArgumentException.class, () -> {
            ParameterValidator.validateKeyword("");
        });
    }

    @Test
    void testValidateMaxResults() {
        assertDoesNotThrow(() -> ParameterValidator.validateMaxResults(100, 1000));
    }

    @Test
    void testValidateMaxResultsExceedsLimit() {
        assertThrows(IllegalArgumentException.class, () -> {
            ParameterValidator.validateMaxResults(2000, 1000);
        });
    }
}