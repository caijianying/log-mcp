package com.example.logmcp.model;

import java.util.List;

public class LogEntry {
    private String server;
    private String file;
    private int lineNumber;
    private String content;
    private List<String> contextBefore;
    private List<String> contextAfter;

    // Getters and setters
    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }

    public String getFile() { return file; }
    public void setFile(String file) { this.file = file; }

    public int getLineNumber() { return lineNumber; }
    public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public List<String> getContextBefore() { return contextBefore; }
    public void setContextBefore(List<String> contextBefore) { this.contextBefore = contextBefore; }

    public List<String> getContextAfter() { return contextAfter; }
    public void setContextAfter(List<String> contextAfter) { this.contextAfter = contextAfter; }
}