package com.example.logmcp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public class ServerConfig {
    private static final Logger logger = LoggerFactory.getLogger(ServerConfig.class);

    private List<ServerInfo> servers;
    private List<String> logLevels;
    private String logFilePattern;
    private Map<String, Object> sshPool;
    private Map<String, Object> queryDefaults;

    public static ServerConfig load() throws IOException {
        String configPath = System.getenv("LOG_CONFIG");
        if (configPath == null) {
            configPath = System.getProperty("log.config", "config.json");
        }

        logger.info("Loading configuration from: {}", configPath);

        ObjectMapper mapper = new ObjectMapper();
        ServerConfig config;

        // Try to load from classpath first (for resources in JAR)
        InputStream inputStream = ServerConfig.class.getClassLoader().getResourceAsStream(configPath);
        if (inputStream != null) {
            logger.info("Loading config from classpath: {}", configPath);
            config = mapper.readValue(inputStream, ServerConfig.class);
        } else {
            // Fallback to file system (for external config files)
            logger.info("Loading config from file system: {}", configPath);
            config = mapper.readValue(new File(configPath), ServerConfig.class);
        }

        // Resolve environment variables in privateKeyPath
        config.resolveEnvironmentVariables();

        return config;
    }

    private void resolveEnvironmentVariables() {
        for (ServerInfo server : servers) {
            String keyPath = server.getPrivateKeyPath();
            if (keyPath != null && keyPath.contains("${")) {
                String resolved = resolveEnvVar(keyPath);
                server.setPrivateKeyPath(resolved);
                logger.debug("Resolved privateKeyPath for {}: {}", server.getName(), resolved);
            }
        }
    }

    private String resolveEnvVar(String value) {
        // Support ${env.var} and ${system.property} syntax
        if (value.contains("${")) {
            int start = value.indexOf("${");
            int end = value.indexOf("}", start);
            if (end > start) {
                String varName = value.substring(start + 2, end);
                String varValue = System.getProperty(varName);
                if (varValue == null) {
                    varValue = System.getenv(varName);
                }
                if (varValue != null) {
                    return value.substring(0, start) + varValue + value.substring(end + 1);
                }
            }
        }
        return value;
    }

    // Getters and setters
    public List<ServerInfo> getServers() { return servers; }
    public void setServers(List<ServerInfo> servers) { this.servers = servers; }

    public List<String> getLogLevels() { return logLevels; }
    public void setLogLevels(List<String> logLevels) { this.logLevels = logLevels; }

    public String getLogFilePattern() { return logFilePattern; }
    public void setLogFilePattern(String logFilePattern) { this.logFilePattern = logFilePattern; }

    public Map<String, Object> getSshPool() { return sshPool; }
    public void setSshPool(Map<String, Object> sshPool) { this.sshPool = sshPool; }

    public Map<String, Object> getQueryDefaults() { return queryDefaults; }
    public void setQueryDefaults(Map<String, Object> queryDefaults) { this.queryDefaults = queryDefaults; }

    public int getMaxConnectionsPerServer() {
        return (int) sshPool.getOrDefault("maxConnectionsPerServer", 3);
    }

    public int getConnectionTimeout() {
        return (int) sshPool.getOrDefault("connectionTimeout", 30000);
    }

    public int getIdleTimeout() {
        return (int) sshPool.getOrDefault("idleTimeout", 300000);
    }

    public int getMaxRetries() {
        return (int) sshPool.getOrDefault("maxRetries", 2);
    }

    public int getSearchTimeout() {
        return (int) queryDefaults.getOrDefault("searchTimeout", 30000);
    }

    public int getMaxResults() {
        return (int) queryDefaults.getOrDefault("maxResults", 100);
    }

    public int getMaxResultsLimit() {
        return (int) queryDefaults.getOrDefault("maxResultsLimit", 1000);
    }
}
