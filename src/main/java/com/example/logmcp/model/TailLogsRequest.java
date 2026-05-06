package com.example.logmcp.model;

public class TailLogsRequest {
    private String level;
    private Integer lines;
    private String server;

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public Integer getLines() { return lines; }
    public void setLines(Integer lines) { this.lines = lines; }

    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }
}