
package com.example.logmcp.transport.http;

import com.example.logmcp.transport.McpRequestHandler;
import io.undertow.server.HttpHandler;
import io.undertow.server.HttpServerExchange;
import io.undertow.util.Headers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

public class StreamingHandler implements HttpHandler {

    private static final Logger logger = LoggerFactory.getLogger(StreamingHandler.class);

    private final McpRequestHandler requestHandler;

    public StreamingHandler(McpRequestHandler requestHandler) {
        this.requestHandler = requestHandler;
    }

    @Override
    public void handleRequest(HttpServerExchange exchange) throws Exception {
        if (exchange.isInIoThread()) {
            exchange.dispatch(this);
            return;
        }

        String method = exchange.getRequestMethod().toString();
        logger.info("=== Incoming HTTP Request ===");
        logger.info("Method: {}", method);
        logger.info("Path: {}", exchange.getRequestPath());
        logger.info("Headers: {}", exchange.getRequestHeaders());
        logger.info("Remote Address: {}", exchange.getSourceAddress());

        // Handle GET requests as health check
        if ("GET".equals(method)) {
            exchange.setStatusCode(200);
            exchange.getResponseHeaders().put(Headers.CONTENT_TYPE, "application/json");
            exchange.getResponseSender().send("{\"status\":\"ok\",\"service\":\"log-mcp\"}");
            return;
        }

        // Only handle POST requests for MCP protocol
        if (!"POST".equals(method)) {
            exchange.setStatusCode(405);
            exchange.getResponseSender().send("Method Not Allowed");
            return;
        }

        // Read request body
        exchange.getRequestReceiver().receiveFullString((ex, requestBody) -> {
            try {
                logger.debug("Received HTTP request: {}", requestBody);

                // Process MCP request
                String response = requestHandler.handleRequest(requestBody);

                // Check for null response
                if (response == null) {
                    ex.setStatusCode(202);
                    return;
                }

                ex.getResponseHeaders().put(Headers.CONTENT_TYPE, "application/json; charset=utf-8");
                ex.getResponseHeaders().put(Headers.CACHE_CONTROL, "no-cache");

                ex.setStatusCode(200);
                ex.getResponseSender().send(response, StandardCharsets.UTF_8);

                logger.debug("Sent HTTP response: {}", response);

            } catch (Exception e) {
                logger.error("Error handling HTTP request", e);
                ex.setStatusCode(500);
                ex.getResponseSender().send("{\"jsonrpc\":\"2.0\",\"id\":null,\"error\":{\"code\":-32603,\"message\":\"Internal server error\"}}");
            }
        }, StandardCharsets.UTF_8);
    }
}