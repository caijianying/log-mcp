package com.example.logmcp.tools;

import com.example.logmcp.model.ReadLogFileRequest;
import com.example.logmcp.service.LogService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

public class ReadLogFileTool implements Tool {

    private final LogService logService;
    private final ObjectMapper mapper = new ObjectMapper();

    public ReadLogFileTool(LogService logService) {
        this.logService = logService;
    }

    @Override
    public String getName() {
        return "read_log_file";
    }

    @Override
    public String getDescription() {
        return "Read specific line range from a log file";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = new HashMap<>();
        properties.put("filePath", Map.of("type", "string", "description", "Relative path to log file"));
        properties.put("server", Map.of("type", "string", "description", "Target server"));
        properties.put("startLine", Map.of("type", "integer", "description", "Start line number"));
        properties.put("endLine", Map.of("type", "integer", "description", "End line number"));
        properties.put("maxLines", Map.of("type", "integer", "description", "Maximum lines to read"));

        schema.put("properties", properties);
        schema.put("required", new String[]{"filePath"});

        return schema;
    }

    @Override
    public Object execute(JsonNode params) throws Exception {
        ReadLogFileRequest request = mapper.treeToValue(params, ReadLogFileRequest.class);
        return logService.readLogFile(request);
    }
}
