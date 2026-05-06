package com.example.logmcp.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ShellEscaper 单元测试
 */
public class ShellEscaperTest {

    @Test
    void testEscapeSimpleString() {
        String result = ShellEscaper.escape("hello");
        assertEquals("'hello'", result);
    }

    @Test
    void testEscapeWithSingleQuote() {
        String result = ShellEscaper.escape("it's");
        assertEquals("'it'\\''s'", result);
    }

    @Test
    void testEscapeWithMultipleSingleQuotes() {
        String result = ShellEscaper.escape("'hello' 'world'");
        assertEquals("''\\''hello'\\'' '\\''world'\\'''", result);
    }

    @Test
    void testEscapeNull() {
        String result = ShellEscaper.escape(null);
        assertEquals("''", result);
    }

    @Test
    void testEscapeEmptyString() {
        String result = ShellEscaper.escape("");
        assertEquals("''", result);
    }

    @Test
    void testEscapeWithSpecialChars() {
        String result = ShellEscaper.escape("hello$world");
        assertEquals("'hello$world'", result);
    }

    @Test
    void testContainsDangerousChars() {
        assertTrue(ShellEscaper.containsDangerousChars("hello;world"));
        assertTrue(ShellEscaper.containsDangerousChars("hello|world"));
        assertTrue(ShellEscaper.containsDangerousChars("hello&world"));
        assertTrue(ShellEscaper.containsDangerousChars("hello`world"));
        assertTrue(ShellEscaper.containsDangerousChars("hello$world"));
        assertTrue(ShellEscaper.containsDangerousChars("hello(world)"));
        assertTrue(ShellEscaper.containsDangerousChars("hello{world}"));
        assertTrue(ShellEscaper.containsDangerousChars("hello[world]"));
        assertTrue(ShellEscaper.containsDangerousChars("hello<world"));
        assertTrue(ShellEscaper.containsDangerousChars("hello>world"));
        assertTrue(ShellEscaper.containsDangerousChars("hello\nworld"));
    }

    @Test
    void testNotContainsDangerousChars() {
        assertFalse(ShellEscaper.containsDangerousChars("hello"));
        assertFalse(ShellEscaper.containsDangerousChars("hello world"));
        assertFalse(ShellEscaper.containsDangerousChars("hello-world"));
        assertFalse(ShellEscaper.containsDangerousChars("hello_world"));
        assertFalse(ShellEscaper.containsDangerousChars("hello.world"));
        assertFalse(ShellEscaper.containsDangerousChars(null));
    }

    @Test
    void testEscapeForGrepNonRegex() {
        String result = ShellEscaper.escapeForGrep("ERROR", false);
        assertEquals("'ERROR'", result);
    }

    @Test
    void testEscapeForGrepRegex() {
        String result = ShellEscaper.escapeForGrep("ERROR.*", true);
        assertEquals("'ERROR.*'", result);
    }

    @Test
    void testEscapeForGrepNonRegexWithDangerousChars() {
        assertThrows(IllegalArgumentException.class, () -> {
            ShellEscaper.escapeForGrep("ERROR;rm -rf /", false);
        });
    }

    @Test
    void testEscapeForGrepRegexWithDangerousChars() {
        // 正则模式下允许危险字符
        String result = ShellEscaper.escapeForGrep("ERROR|WARN", true);
        assertEquals("'ERROR|WARN'", result);
    }

    @Test
    void testEscapeForGrepNull() {
        String result = ShellEscaper.escapeForGrep(null, false);
        assertEquals("''", result);
    }
}
