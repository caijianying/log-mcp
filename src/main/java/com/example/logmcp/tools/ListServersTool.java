package com.example.logmcp.tools;

import com.example.logmcp.service.LogService;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.Map;

public class ListServersTool implements Tool {

    private final LogService logService;

    public ListServersTool(LogService logService) {
        this.logService = logService;
    }

    @Override
    public String getName() {
        return "list_servers";
    }

    @Override
    public String getDescription() {
        return "List all configured servers";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        schema.put("properties", new HashMap<>());
        schema.put("required", new String[]{});

        return schema;
    }

    @Override
    public Object execute(JsonNode params) throws Exception {
        return logService.listServers();
    }
}
