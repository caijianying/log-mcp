
package com.example.logmcp;

import com.example.logmcp.config.ServerConfig;
import com.example.logmcp.pool.SshConnectionPool;
import com.example.logmcp.service.LogService;
import com.example.logmcp.transport.McpRequestHandler;
import com.example.logmcp.transport.TransportMode;
import com.example.logmcp.transport.http.HttpServer;
import com.example.logmcp.transport.stdio.StdioServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LogMcpServer {

    private static final Logger logger = LoggerFactory.getLogger(LogMcpServer.class);

    public static void main(String[] args) {
        try {
            logger.info("Starting LogMCP Server...");

            // Load configuration
            ServerConfig config = ServerConfig.load();
            logger.info("Configuration loaded successfully");

            // Initialize SSH connection pool
            SshConnectionPool pool = new SshConnectionPool(config);
            logger.info("SSH connection pool initialized");

            // Initialize log service
            LogService logService = new LogService(pool, config);
            logger.info("Log service initialized");

            // Create request handler
            McpRequestHandler requestHandler = new McpRequestHandler(logService);
            logger.info("Request handler initialized");

            // Determine transport mode
            TransportMode mode = getTransportMode();
            logger.info("Transport mode: {}", mode);

            // Start appropriate server
            if (mode == TransportMode.STDIO) {
                startStdioMode(requestHandler);
            } else {
                startHttpMode(requestHandler);
            }

            // Cleanup on shutdown
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("Shutting down LogMCP Server...");
                pool.shutdown();
                logger.info("LogMCP Server stopped");
            }));

        } catch (Exception e) {
            logger.error("Failed to start LogMCP server", e);
            System.exit(1);
        }
    }

    private static TransportMode getTransportMode() {
        String mode = System.getenv("TRANSPORT_MODE");
        if (mode == null) {
            mode = System.getProperty("transport.mode", "stdio");
        }
        return "http".equalsIgnoreCase(mode) ? TransportMode.HTTP : TransportMode.STDIO;
    }

    private static void startStdioMode(McpRequestHandler requestHandler) {
        logger.info("Starting in STDIO mode");
        StdioServer server = new StdioServer(requestHandler);
        server.start();
    }

    private static void startHttpMode(McpRequestHandler requestHandler) {
        int port = Integer.parseInt(System.getProperty("server.port", "8892"));
        logger.info("Starting in HTTP mode on port {}", port);

        HttpServer server = new HttpServer(requestHandler, port);
        server.start();

        // Keep the main thread alive
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            logger.warn("Main thread interrupted", e);
        }
    }
}