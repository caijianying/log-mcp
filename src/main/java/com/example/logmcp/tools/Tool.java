
package com.example.logmcp.tools;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

public interface Tool {
    String getName();
    String getDescription();
    Map<String, Object> getInputSchema();
    Object execute(JsonNode params) throws Exception;
}