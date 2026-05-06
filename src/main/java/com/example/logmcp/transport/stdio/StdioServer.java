
package com.example.logmcp.transport.stdio;

import com.example.logmcp.transport.McpRequestHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class StdioServer {

    private static final Logger logger = LoggerFactory.getLogger(StdioServer.class);

    private final McpRequestHandler requestHandler;

    public StdioServer(McpRequestHandler requestHandler) {
        this.requestHandler = requestHandler;
    }

    public void start() {
        logger.info("Starting stdio server");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(System.out, StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                logger.debug("Received request: {}", line);

                // Process request
                String response = requestHandler.handleRequest(line);
                if (response == null) {
                    continue;
                }

                // Write response
                writer.write(response);
                writer.newLine();
                writer.flush();

                logger.debug("Sent response: {}", response);
            }

        } catch (IOException e) {
            logger.error("Error in stdio server", e);
        }

        logger.info("Stdio server stopped");
    }
}