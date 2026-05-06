package com.example.logmcp.tools;

import com.example.logmcp.model.SearchLogsRequest;
import com.example.logmcp.service.LogService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

public class SearchLogsTool implements Tool {

    private final LogService logService;
    private final ObjectMapper mapper = new ObjectMapper();

    public SearchLogsTool(LogService logService) {
        this.logService = logService;
    }

    @Override
    public String getName() {
        return "search_logs";
    }

    @Override
    public String getDescription() {
        return "Search for keywords in log files across specified date range and log levels";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = new HashMap<>();
        properties.put("keyword", Map.of("type", "string", "description", "Search keyword"));
        properties.put("levels", Map.of("type", "array", "items", Map.of("type", "string"),
                "description", "Log levels to search (default: debug, info)"));
        properties.put("startDate", Map.of("type", "string", "description", "Start date (YYYY-MM-DD)"));
        properties.put("endDate", Map.of("type", "string", "description", "End date (YYYY-MM-DD)"));
        properties.put("maxResults", Map.of("type", "integer", "description", "Maximum results"));
        properties.put("contextLines", Map.of("type", "integer", "description", "Context lines"));
        properties.put("useRegex", Map.of("type", "boolean", "description", "Use regex"));
        properties.put("server", Map.of("type", "string", "description", "Target server"));

        schema.put("properties", properties);
        schema.put("required", new String[]{"keyword"});

        return schema;
    }

    @Override
    public Object execute(JsonNode params) throws Exception {
        SearchLogsRequest request = mapper.treeToValue(params, SearchLogsRequest.class);
        return logService.searchLogs(request);
    }
}