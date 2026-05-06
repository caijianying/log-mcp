package com.example.logmcp.tools;

import com.example.logmcp.model.ListLogFilesRequest;
import com.example.logmcp.service.LogService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

public class ListLogFilesTool implements Tool {

    private final LogService logService;
    private final ObjectMapper mapper = new ObjectMapper();

    public ListLogFilesTool(LogService logService) {
        this.logService = logService;
    }

    @Override
    public String getName() {
        return "list_log_files";
    }

    @Override
    public String getDescription() {
        return "List available log files on the server";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = new HashMap<>();
        properties.put("level", Map.of("type", "string", "description", "Log level filter"));
        properties.put("startDate", Map.of("type", "string", "description", "Start date (YYYY-MM-DD)"));
        properties.put("endDate", Map.of("type", "string", "description", "End date (YYYY-MM-DD)"));
        properties.put("server", Map.of("type", "string", "description", "Target server"));

        schema.put("properties", properties);
        schema.put("required", new String[]{});

        return schema;
    }

    @Override
    public Object execute(JsonNode params) throws Exception {
        ListLogFilesRequest request = mapper.treeToValue(params, ListLogFilesRequest.class);
        return logService.listLogFiles(request);
    }
}
