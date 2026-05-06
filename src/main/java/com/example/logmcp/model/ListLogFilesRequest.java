package com.example.logmcp.model;

public class ListLogFilesRequest {
    private String level;
    private String startDate;
    private String endDate;
    private String server;

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }
}