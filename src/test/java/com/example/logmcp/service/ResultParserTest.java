package com.example.logmcp.service;

import com.example.logmcp.model.CommandResult;
import com.example.logmcp.model.LogEntry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultParserTest {

    @Test
    void parsesMultiFileGrepOutputWithContext() {
        String output = """
                /home/web/docker/logs/fantomfite-admin//error/log-error-2026-04-29.0.log-3104-2026-04-29 17:07:40.595 ERROR root cause
                /home/web/docker/logs/fantomfite-admin//error/log-error-2026-04-29.0.log-3105-java.time.DateTimeException
                /home/web/docker/logs/fantomfite-admin//error/log-error-2026-04-29.0.log:3109:\tat com.fantomfite.admin.web.controller.HealthDataController.pushOfflineData(HealthDataController.java:147)
                /home/web/docker/logs/fantomfite-admin//error/log-error-2026-04-29.0.log-3110-\tat jdk.internal.reflect.GeneratedMethodAccessor326.invoke(Unknown Source)
                --
                /home/web/docker/logs/fantomfite-admin//error/log-error-2026-04-29.0.log-3214-\tat com.mrk.framework.common.utils.LocalDateTimeUtil.timeSecondsToLocalDateTime(LocalDateTimeUtil.java:83)
                /home/web/docker/logs/fantomfite-admin//error/log-error-2026-04-29.0.log:3215:\tat com.fantomfite.admin.web.controller.HealthDataController.pushOfflineData(HealthDataController.java:147)
                """;

        ResultParser parser = new ResultParser();
        List<LogEntry> entries = parser.parseGrepOutput(
                new CommandResult(0, output, ""),
                "test-server",
                "multiple",
                5,
                20
        );

        assertEquals(2, entries.size());
        assertEquals("test-server", entries.get(0).getServer());
        assertEquals("/home/web/docker/logs/fantomfite-admin//error/log-error-2026-04-29.0.log", entries.get(0).getFile());
        assertEquals(3109, entries.get(0).getLineNumber());
        assertTrue(entries.get(0).getContent().contains("pushOfflineData"));
        assertEquals(2, entries.get(0).getContextBefore().size());
        assertEquals(1, entries.get(0).getContextAfter().size());
        assertEquals(3215, entries.get(1).getLineNumber());
    }

    @Test
    void parsesSingleFileGrepOutput() {
        String output = "10-before\n11:offline error\n12-after";

        ResultParser parser = new ResultParser();
        List<LogEntry> entries = parser.parseGrepOutput(
                new CommandResult(0, output, ""),
                "test-server",
                "error.log",
                1,
                20
        );

        assertEquals(1, entries.size());
        assertEquals("error.log", entries.get(0).getFile());
        assertEquals(11, entries.get(0).getLineNumber());
        assertEquals("offline error", entries.get(0).getContent());
        assertEquals(List.of("before"), entries.get(0).getContextBefore());
        assertEquals(List.of("after"), entries.get(0).getContextAfter());
    }
}
