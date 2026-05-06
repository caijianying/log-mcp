package com.example.logmcp.pool;

import com.example.logmcp.config.ServerConfig;
import com.example.logmcp.config.ServerInfo;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.apache.sshd.client.session.ClientSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class SshConnectionPool {

    private static final Logger logger = LoggerFactory.getLogger(SshConnectionPool.class);

    private final Map<String, GenericObjectPool<ClientSession>> pools;
    private final Map<String, SshClientFactory> factories;
    private final ServerConfig config;

    public SshConnectionPool(ServerConfig config) {
        this.config = config;
        this.pools = new HashMap<>();
        this.factories = new HashMap<>();

        initializePools();
    }

    private void initializePools() {
        for (ServerInfo serverInfo : config.getServers()) {
            SshClientFactory factory = new SshClientFactory(
                    serverInfo,
                    config.getConnectionTimeout()
            );

            GenericObjectPoolConfig<ClientSession> poolConfig = new GenericObjectPoolConfig<>();
            poolConfig.setMaxTotal(config.getMaxConnectionsPerServer());
            poolConfig.setMaxIdle(config.getMaxConnectionsPerServer());
            poolConfig.setMinIdle(1);
            poolConfig.setTestOnBorrow(true);
            poolConfig.setTestWhileIdle(true);
            poolConfig.setMinEvictableIdleTime(Duration.ofMillis(config.getIdleTimeout()));
            poolConfig.setTimeBetweenEvictionRuns(Duration.ofMillis(60000));

            GenericObjectPool<ClientSession> pool = new GenericObjectPool<>(factory, poolConfig);

            pools.put(serverInfo.getName(), pool);
            factories.put(serverInfo.getName(), factory);

            logger.info("Initialized SSH connection pool for server: {}", serverInfo.getName());
        }
    }

    public ClientSession borrowConnection(String serverName) throws Exception {
        GenericObjectPool<ClientSession> pool = pools.get(serverName);
        if (pool == null) {
            throw new IllegalArgumentException("Unknown server: " + serverName);
        }

        logger.debug("Borrowing SSH connection for server: {}", serverName);
        return pool.borrowObject();
    }

    public void returnConnection(String serverName, ClientSession session) {
        GenericObjectPool<ClientSession> pool = pools.get(serverName);
        if (pool != null && session != null) {
            logger.debug("Returning SSH connection for server: {}", serverName);
            pool.returnObject(session);
        }
    }

    public void shutdown() {
        logger.info("Shutting down SSH connection pools");

        for (Map.Entry<String, GenericObjectPool<ClientSession>> entry : pools.entrySet()) {
            entry.getValue().close();
        }

        for (SshClientFactory factory : factories.values()) {
            factory.shutdown();
        }

        pools.clear();
        factories.clear();
    }

    public ServerInfo getServerInfo(String serverName) {
        return config.getServers().stream()
                .filter(s -> s.getName().equals(serverName))
                .findFirst()
                .orElse(null);
    }

    public ServerInfo getDefaultServer() {
        return config.getServers().stream()
                .filter(ServerInfo::isDefault)
                .findFirst()
                .orElse(config.getServers().get(0));
    }
}