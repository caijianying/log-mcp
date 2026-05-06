package com.example.logmcp.tools;

import com.example.logmcp.model.TailLogsRequest;
import com.example.logmcp.service.LogService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

public class TailLogsTool implements Tool {

    private final LogService logService;
    private final ObjectMapper mapper = new ObjectMapper();

    public TailLogsTool(LogService logService) {
        this.logService = logService;
    }

    @Override
    public String getName() {
        return "tail_logs";
    }

    @Override
    public String getDescription() {
        return "Get the latest log lines from a specific log level";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = new HashMap<>();
        properties.put("level", Map.of("type", "string", "description", "Log level (default: info)"));
        properties.put("lines", Map.of("type", "integer", "description", "Number of lines (default: 50)"));
        properties.put("server", Map.of("type", "string", "description", "Target server"));

        schema.put("properties", properties);
        schema.put("required", new String[]{});

        return schema;
    }

    @Override
    public Object execute(JsonNode params) throws Exception {
        TailLogsRequest request = mapper.treeToValue(params, TailLogsRequest.class);
        return logService.tailLogs(request);
    }
}
