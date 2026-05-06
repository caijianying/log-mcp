
package com.example.logmcp.model;

import java.util.List;
import java.util.Map;

public class SearchLogsResult {
    private List<LogEntry> results;
    private Map<String, Object> summary;

    public List<LogEntry> getResults() { return results; }
    public void setResults(List<LogEntry> results) { this.results = results; }

    public Map<String, Object> getSummary() { return summary; }
    public void setSummary(Map<String, Object> summary) { this.summary = summary; }
}