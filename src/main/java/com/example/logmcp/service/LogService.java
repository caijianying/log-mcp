package com.example.logmcp.service;

import com.example.logmcp.config.ServerConfig;
import com.example.logmcp.config.ServerInfo;
import com.example.logmcp.model.*;
import com.example.logmcp.pool.SshConnectionPool;
import com.example.logmcp.security.ParameterValidator;
import com.example.logmcp.security.PathValidator;
import com.example.logmcp.security.ShellEscaper;
import com.example.logmcp.util.DateUtils;
import com.example.logmcp.util.FilePatternResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class LogService {

    private static final Logger logger = LoggerFactory.getLogger(LogService.class);

    private final CommandExecutor executor;
    private final ResultParser parser;
    private final ServerConfig config;
    private final SshConnectionPool pool;
    private final FilePatternResolver fileResolver;

    public LogService(SshConnectionPool pool, ServerConfig config) {
        this.pool = pool;
        this.config = config;
        this.executor = new CommandExecutor(pool);
        this.parser = new ResultParser();
        this.fileResolver = new FilePatternResolver(config.getLogFilePattern());
    }

    public SearchLogsResult searchLogs(SearchLogsRequest request) {
        // Validate parameters
        ParameterValidator.validateKeyword(request.getKeyword());
        ParameterValidator.validateLevels(request.getLevels());
        ParameterValidator.validateDate(request.getStartDate());
        ParameterValidator.validateDate(request.getEndDate());

        int maxResults = request.getMaxResults() != null ?
                request.getMaxResults() : config.getMaxResults();
        ParameterValidator.validateMaxResults(maxResults, config.getMaxResultsLimit());

        int contextLines = request.getContextLines() != null ?
                request.getContextLines() : 3;
        ParameterValidator.validateContextLines(contextLines);

        // Determine server
        String serverName = request.getServer();
        if (serverName == null) {
            ServerInfo defaultServer = pool.getDefaultServer();
            serverName = defaultServer.getName();
        }

        ServerInfo serverInfo = pool.getServerInfo(serverName);
        if (serverInfo == null) {
            throw new IllegalArgumentException("Unknown server: " + serverName);
        }

        // Determine log levels (default: debug + info)
        List<String> levels = request.getLevels();
        if (levels == null || levels.isEmpty()) {
            levels = List.of("debug", "info");
        }

        // Determine date range (default: today)
        String startDate = request.getStartDate() != null ?
                request.getStartDate() : DateUtils.today();
        String endDate = request.getEndDate() != null ?
                request.getEndDate() : DateUtils.today();

        // Resolve log files
        List<String> logFiles = fileResolver.resolveFiles(
                serverInfo.getLogRootPath(), levels, startDate, endDate
        );

        // Build grep command
        String command = buildSearchCommand(
                request.getKeyword(),
                request.isUseRegex(),
                contextLines,
                logFiles
        );

        // Execute command
        long startTime = System.currentTimeMillis();
        CommandResult result = executor.execute(
                serverName,
                command,
                config.getSearchTimeout()
        );
        long duration = System.currentTimeMillis() - startTime;

        // Parse results
        List<LogEntry> entries = parser.parseGrepOutput(
                result, serverName, "multiple", contextLines, maxResults
        );

        // Build response
        SearchLogsResult response = new SearchLogsResult();
        response.setResults(entries);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalMatches", entries.size());
        summary.put("serversQueried", List.of(serverName));
        summary.put("serversFailed", new ArrayList<>());
        summary.put("searchTime", duration + "ms");
        response.setSummary(summary);

        return response;
    }

    private String buildSearchCommand(String keyword, boolean useRegex,
                                      int contextLines, List<String> files) {
        StringBuilder cmd = new StringBuilder("grep -i -n");

        // Regex or fixed string
        cmd.append(useRegex ? " -E" : " -F");

        // Context lines
        if (contextLines > 0) {
            cmd.append(" -A ").append(contextLines);
            cmd.append(" -B ").append(contextLines);
        }

        // Keyword
        cmd.append(" ").append(ShellEscaper.escapeForGrep(keyword, useRegex));

        // Files (only include files that exist)
        for (String file : files) {
            cmd.append(" ").append(ShellEscaper.escape(file));
        }

        // Ignore errors for missing files
        cmd.append(" 2>/dev/null || true");

        return cmd.toString();
    }

    public Map<String, Object> tailLogs(TailLogsRequest request) {
        ParameterValidator.validateLevel(request.getLevel());

        String serverName = request.getServer();
        if (serverName == null) {
            serverName = pool.getDefaultServer().getName();
        }

        ServerInfo serverInfo = pool.getServerInfo(serverName);
        if (serverInfo == null) {
            throw new IllegalArgumentException("Unknown server: " + serverName);
        }

        int lines = request.getLines() != null ? request.getLines() : 50;
        String level = request.getLevel() != null ? request.getLevel() : "info";

        // Build file path for today's log
        String fileName = fileResolver.buildSingleFile(level, DateUtils.today(), 0);
        String fullPath = serverInfo.getLogRootPath() + "/" + fileName;

        // Build tail command
        String command = "tail -n " + lines + " " + ShellEscaper.escape(fullPath);

        // Execute
        CommandResult result = executor.execute(serverName, command, 10000);
        List<String> logLines = parser.parseTailOutput(result);

        Map<String, Object> response = new HashMap<>();
        response.put("server", serverName);
        response.put("file", fileName);
        response.put("lines", logLines);
        response.put("totalLines", logLines.size());

        return response;
    }

    public Map<String, Object> readLogFile(ReadLogFileRequest request) {
        PathValidator.validateLogFilePath(request.getFilePath(), "/");

        String serverName = request.getServer();
        if (serverName == null) {
            serverName = pool.getDefaultServer().getName();
        }

        ServerInfo serverInfo = pool.getServerInfo(serverName);
        String fullPath = PathValidator.buildFullPath(
                serverInfo.getLogRootPath(),
                request.getFilePath()
        );

        String command = getSedCommand(request, fullPath);

        CommandResult result = executor.execute(serverName, command, 10000);
        List<String> lines = parser.parseTailOutput(result);

        Map<String, Object> response = new HashMap<>();
        response.put("server", serverName);
        response.put("file", request.getFilePath());
        response.put("lines", lines);
        response.put("totalLines", lines.size());

        return response;
    }

    private String getSedCommand(ReadLogFileRequest request, String fullPath) {
        int startLine = request.getStartLine() != null ? request.getStartLine() : 1;
        int endLine;
        if (request.getEndLine() != null) {
            endLine = request.getEndLine();
        }else if (request.getMaxLines() != null) {
            endLine = startLine + request.getMaxLines() - 1;
        }else {
            endLine = startLine + 100;
        }

        // Build sed command
        String command = String.format("sed -n '%d,%dp' %s",
                startLine, endLine, ShellEscaper.escape(fullPath));
        return command;
    }

    public Map<String, Object> listLogFiles(ListLogFilesRequest request) {
        String serverName = request.getServer();
        if (serverName == null) {
            serverName = pool.getDefaultServer().getName();
        }

        ServerInfo serverInfo = pool.getServerInfo(serverName);
        String level = request.getLevel() != null ? request.getLevel() : "info";

        String levelDir = serverInfo.getLogRootPath() + "/" + level;
        String command = String.format(
                "find %s -name '*.log' -type f -printf '%%p|%%s|%%TY-%%Tm-%%Td %%TH:%%TM:%%TS\\n' 2>/dev/null || true",
                ShellEscaper.escape(levelDir)
        );

        CommandResult result = executor.execute(serverName, command, 10000);

        List<Map<String, Object>> files = new ArrayList<>();
        if (result.isSuccess()) {
            String[] lines = result.getStdout().split("\n");
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    Map<String, Object> fileInfo = new HashMap<>();
                    fileInfo.put("path", parts[0].replace(serverInfo.getLogRootPath() + "/", ""));
                    fileInfo.put("size", formatSize(Long.parseLong(parts[1])));
                    fileInfo.put("lastModified", parts[2]);
                    fileInfo.put("level", level);
                    files.add(fileInfo);
                }
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("server", serverName);
        response.put("files", files);
        response.put("totalFiles", files.size());

        return response;
    }

    public Map<String, Object> listServers() {
        List<Map<String, Object>> servers = new ArrayList<>();

        for (ServerInfo serverInfo : config.getServers()) {
            Map<String, Object> info = new HashMap<>();
            info.put("name", serverInfo.getName());
            info.put("host", serverInfo.getHost());
            info.put("description", serverInfo.getDescription());
            info.put("isDefault", serverInfo.isDefault());
            info.put("status", "unknown");

            servers.add(info);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("servers", servers);

        return response;
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + "B";
        if (bytes < 1024 * 1024) return String.format("%.1fKB", bytes / 1024.0);
        return String.format("%.1fMB", bytes / (1024.0 * 1024.0));
    }
}