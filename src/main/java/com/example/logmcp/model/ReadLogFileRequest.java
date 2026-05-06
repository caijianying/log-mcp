package com.example.logmcp.model;

public class ReadLogFileRequest {
    private String filePath;
    private String server;
    private Integer startLine;
    private Integer endLine;
    private Integer maxLines;

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }

    public Integer getStartLine() { return startLine; }
    public void setStartLine(Integer startLine) { this.startLine = startLine; }

    public Integer getEndLine() { return endLine; }
    public void setEndLine(Integer endLine) { this.endLine = endLine; }

    public Integer getMaxLines() { return maxLines; }
    public void setMaxLines(Integer maxLines) { this.maxLines = maxLines; }
}