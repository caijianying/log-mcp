package com.example.logmcp.service;

import com.example.logmcp.model.CommandResult;
import com.example.logmcp.model.LogEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ResultParser {

    private static final Logger logger = LoggerFactory.getLogger(ResultParser.class);

    private static final Pattern SINGLE_FILE_MATCH_PATTERN = Pattern.compile("^(\\d+):(.*)$");
    private static final Pattern SINGLE_FILE_CONTEXT_PATTERN = Pattern.compile("^(\\d+)-(.*)$");
    private static final Pattern MULTI_FILE_MATCH_PATTERN = Pattern.compile("^(.+):(\\d+):(.*)$");
    private static final Pattern MULTI_FILE_CONTEXT_PATTERN = Pattern.compile("^(.+)-(\\d+)-(.*)$");

    public List<LogEntry> parseGrepOutput(CommandResult result, String serverName,
                                          String fileName, int contextLines, int maxResults) {
        if (!result.isSuccess()) {
            logger.warn("Command failed with exit code: {}", result.getExitCode());
            return new ArrayList<>();
        }

        String output = result.getStdout();
        if (output == null || output.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<LogEntry> entries = new ArrayList<>();
        String[] lines = output.split("\n");

        List<String> contextBuffer = new ArrayList<>();
        LogEntry currentEntry = null;
        int contextAfterCount = 0;

        for (String line : lines) {
            if (line.equals("--")) {
                contextBuffer.clear();
                currentEntry = null;
                contextAfterCount = 0;
                continue;
            }

            ParsedGrepLine parsedLine = parseGrepLine(line, fileName);
            if (parsedLine == null) {
                contextBuffer.add(line);
                if (contextBuffer.size() > contextLines) {
                    contextBuffer.remove(0);
                }
                continue;
            }

            if (!parsedLine.match()) {
                if (currentEntry != null && contextAfterCount < contextLines) {
                    if (currentEntry.getContextAfter() == null) {
                        currentEntry.setContextAfter(new ArrayList<>());
                    }
                    currentEntry.getContextAfter().add(parsedLine.content());
                    contextAfterCount++;
                } else {
                    contextBuffer.add(parsedLine.content());
                    if (contextBuffer.size() > contextLines) {
                        contextBuffer.remove(0);
                    }
                }
                continue;
            }

            currentEntry = new LogEntry();
            currentEntry.setServer(serverName);
            currentEntry.setFile(parsedLine.fileName());
            currentEntry.setLineNumber(parsedLine.lineNumber());
            currentEntry.setContent(parsedLine.content());
            currentEntry.setContextBefore(new ArrayList<>(contextBuffer));

            entries.add(currentEntry);
            if (entries.size() >= maxResults) {
                break;
            }

            contextAfterCount = 0;
            contextBuffer.clear();
        }

        logger.debug("Parsed {} log entries from grep output", entries.size());
        return entries;
    }

    private ParsedGrepLine parseGrepLine(String line, String defaultFileName) {
        Matcher multiFileMatch = MULTI_FILE_MATCH_PATTERN.matcher(line);
        if (multiFileMatch.matches()) {
            return new ParsedGrepLine(
                    multiFileMatch.group(1),
                    Integer.parseInt(multiFileMatch.group(2)),
                    multiFileMatch.group(3),
                    true
            );
        }

        Matcher multiFileContext = MULTI_FILE_CONTEXT_PATTERN.matcher(line);
        if (multiFileContext.matches()) {
            return new ParsedGrepLine(
                    multiFileContext.group(1),
                    Integer.parseInt(multiFileContext.group(2)),
                    multiFileContext.group(3),
                    false
            );
        }

        Matcher singleFileMatch = SINGLE_FILE_MATCH_PATTERN.matcher(line);
        if (singleFileMatch.matches()) {
            return new ParsedGrepLine(
                    defaultFileName,
                    Integer.parseInt(singleFileMatch.group(1)),
                    singleFileMatch.group(2),
                    true
            );
        }

        Matcher singleFileContext = SINGLE_FILE_CONTEXT_PATTERN.matcher(line);
        if (singleFileContext.matches()) {
            return new ParsedGrepLine(
                    defaultFileName,
                    Integer.parseInt(singleFileContext.group(1)),
                    singleFileContext.group(2),
                    false
            );
        }

        return null;
    }

    public List<String> parseTailOutput(CommandResult result) {
        if (!result.isSuccess()) {
            return new ArrayList<>();
        }

        String output = result.getStdout();
        if (output == null || output.trim().isEmpty()) {
            return new ArrayList<>();
        }

        return List.of(output.split("\n"));
    }

    private record ParsedGrepLine(String fileName, int lineNumber, String content, boolean match) {
    }
}
