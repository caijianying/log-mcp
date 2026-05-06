package com.example.logmcp.util;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FilePatternResolverTest {

    @Test
    void testBuildSingleFile() {
        FilePatternResolver resolver = new FilePatternResolver("{level}/log-{level}-{date}.{seq}.log");
        String result = resolver.buildSingleFile("error", "2026-04-30", 0);
        assertEquals("error/log-error-2026-04-30.0.log", result);
    }

    @Test
    void testResolveFiles() {
        FilePatternResolver resolver = new FilePatternResolver("{level}/log-{level}-{date}.{seq}.log");
        List<String> files = resolver.resolveFiles("/var/logs",
                List.of("error"), "2026-04-30", "2026-04-30");

        assertTrue(files.size() > 0);
        assertTrue(files.get(0).contains("/var/logs/error/log-error-2026-04-30.0.log"));
    }
}