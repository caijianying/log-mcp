package com.example.logmcp.config;

public class ServerInfo {
    private String name;
    private String host;
    private int port;
    private String username;
    private String privateKeyPath;
    private String logRootPath;
    private String description;
    private boolean isDefault;

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }

    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPrivateKeyPath() { return privateKeyPath; }
    public void setPrivateKeyPath(String privateKeyPath) { this.privateKeyPath = privateKeyPath; }

    public String getLogRootPath() { return logRootPath; }
    public void setLogRootPath(String logRootPath) { this.logRootPath = logRootPath; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
}
