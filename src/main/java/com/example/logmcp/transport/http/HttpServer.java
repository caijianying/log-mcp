
package com.example.logmcp.transport.http;

import com.example.logmcp.transport.McpRequestHandler;
import io.undertow.Undertow;
import io.undertow.server.handlers.PathHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HttpServer {

    private static final Logger logger = LoggerFactory.getLogger(HttpServer.class);

    private final McpRequestHandler requestHandler;
    private final int port;
    private Undertow server;

    public HttpServer(McpRequestHandler requestHandler, int port) {
        this.requestHandler = requestHandler;
        this.port = port;
    }

    public void start() {
        StreamingHandler handler = new StreamingHandler(requestHandler);

        // Support both root path and /mcp path
        PathHandler pathHandler = new PathHandler()
                .addPrefixPath("/mcp", handler)
                .addPrefixPath("/", handler);

        server = Undertow.builder()
                .addHttpListener(port, "0.0.0.0")
                .setHandler(pathHandler)
                .build();

        server.start();
        logger.info("HTTP server started on port {} (paths: /, /mcp)", port);
    }

    public void stop() {
        if (server != null) {
            server.stop();
            logger.info("HTTP server stopped");
        }
    }
}