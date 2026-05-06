package com.example.logmcp.model;

import java.util.List;

public class SearchLogsRequest {
    private String keyword;
    private List<String> levels;
    private String startDate;
    private String endDate;
    private Integer maxResults;
    private Integer contextLines;
    private Boolean useRegex;
    private String server;

    // Getters and setters
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public List<String> getLevels() { return levels; }
    public void setLevels(List<String> levels) { this.levels = levels; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public Integer getMaxResults() { return maxResults; }
    public void setMaxResults(Integer maxResults) { this.maxResults = maxResults; }

    public Integer getContextLines() { return contextLines; }
    public void setContextLines(Integer contextLines) { this.contextLines = contextLines; }

    public Boolean getUseRegex() { return useRegex; }
    public void setUseRegex(Boolean useRegex) { this.useRegex = useRegex; }

    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }

    public boolean isUseRegex() {
        return useRegex != null && useRegex;
    }
}