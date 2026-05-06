
package com.example.logmcp.transport;

import com.example.logmcp.protocol.JsonRpcRequest;
import com.example.logmcp.protocol.JsonRpcResponse;
import com.example.logmcp.protocol.ToolInfo;
import com.example.logmcp.service.LogService;
import com.example.logmcp.tools.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class McpRequestHandler {

    private static final Logger logger = LoggerFactory.getLogger(McpRequestHandler.class);

    private final Map<String, Tool> tools;
    private final ObjectMapper objectMapper;

    public McpRequestHandler(LogService logService) {
        this.objectMapper = new ObjectMapper();
        this.tools = new HashMap<>();
        registerTools(logService);
    }

    private void registerTools(LogService logService) {
        registerTool(new SearchLogsTool(logService));
        registerTool(new TailLogsTool(logService));
        registerTool(new ReadLogFileTool(logService));
        registerTool(new ListLogFilesTool(logService));
        registerTool(new ListServersTool(logService));

        logger.info("Registered {} MCP tools", tools.size());
    }

    private void registerTool(Tool tool) {
        tools.put(tool.getName(), tool);
    }

    public String handleRequest(String requestJson) {
        try {
            JsonRpcRequest request = objectMapper.readValue(requestJson, JsonRpcRequest.class);
            String method = request.getMethod();
            JsonNode params = request.getParams();
            JsonNode id = request.getId();

            logger.debug("Handling request: method={}, id={}", method, id);

            // Handle different MCP methods
            if ("initialize".equals(method)) {
                return buildSuccessResponse(id, handleInitialize());
            } else if ("tools/list".equals(method)) {
                return buildSuccessResponse(id, handleToolsList());
            } else if (method != null && method.startsWith("tools/call")) {
                return handleToolCall(id, params);
            } else if ("notifications/initialized".equals(method)) {
                return null;
            } else {
                return buildErrorResponse(id, -32601, "Method not found: " + method);
            }

        } catch (Exception e) {
            logger.error("Error handling request", e);
            return buildErrorResponse(null, -32603, "Internal error: " + e.getMessage());
        }
    }

    private Map<String, Object> handleInitialize() {
        Map<String, Object> result = new HashMap<>();
        result.put("protocolVersion", "2025-11-25");
        result.put("serverInfo", Map.of(
                "name", "log-mcp",
                "version", "1.0.0"
        ));
        result.put("capabilities", Map.of(
                "tools", Map.of()
        ));
        return result;
    }

    private Map<String, Object> handleToolsList() {
        List<ToolInfo> toolList = new ArrayList<>();
        for (Tool tool : tools.values()) {
            toolList.add(new ToolInfo(
                    tool.getName(),
                    tool.getDescription(),
                    tool.getInputSchema()
            ));
        }
        return Map.of("tools", toolList);
    }

    private String handleToolCall(JsonNode id, JsonNode params) {
        try {
            String toolName = params.get("name").asText();
            JsonNode arguments = params.get("arguments");

            Tool tool = tools.get(toolName);
            if (tool == null) {
                return buildErrorResponse(id, -32602, "Tool not found: " + toolName);
            }

            Object result = tool.execute(arguments);

            Map<String, Object> response = new HashMap<>();
            response.put("content", List.of(Map.of(
                    "type", "text",
                    "text", objectMapper.writeValueAsString(result)
            )));

            return buildSuccessResponse(id, response);

        } catch (Exception e) {
            logger.error("Error executing tool", e);
            return buildErrorResponse(id, -32603, "Tool execution error: " + e.getMessage());
        }
    }

    private String buildSuccessResponse(JsonNode id, Object result) {
        try {
            JsonRpcResponse response = new JsonRpcResponse();
            response.setId(id);
            response.setResult(result);
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            logger.error("Error building success response", e);
            return buildErrorResponse(id, -32603, "Error building response");
        }
    }

    private String buildErrorResponse(JsonNode id, int code, String message) {
        try {
            JsonRpcResponse response = new JsonRpcResponse();
            response.setId(id);
            response.setError(new JsonRpcResponse.ErrorObject(code, message));
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            logger.error("Error building error response", e);
            return "{\"jsonrpc\":\"2.0\",\"id\":null,\"error\":{\"code\":-32603,\"message\":\"Internal error\"}}";
        }
    }
}