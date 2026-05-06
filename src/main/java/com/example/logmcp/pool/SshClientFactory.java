package com.example.logmcp.pool;

import com.example.logmcp.config.ServerInfo;
import org.apache.commons.pool2.BasePooledObjectFactory;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.impl.DefaultPooledObject;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.session.ClientSession;
import org.apache.sshd.common.keyprovider.FileKeyPairProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;
import java.time.Duration;

public class SshClientFactory extends BasePooledObjectFactory<ClientSession> {

    private static final Logger logger = LoggerFactory.getLogger(SshClientFactory.class);

    private final ServerInfo serverInfo;
    private final int connectionTimeout;
    private final SshClient client;

    public SshClientFactory(ServerInfo serverInfo, int connectionTimeout) {
        this.serverInfo = serverInfo;
        this.connectionTimeout = connectionTimeout;
        this.client = SshClient.setUpDefaultClient();
        this.client.start();
    }

    @Override
    public ClientSession create() throws Exception {
        logger.debug("Creating SSH connection to {}@{}:{}",
                serverInfo.getUsername(), serverInfo.getHost(), serverInfo.getPort());

        ClientSession session = client.connect(
                        serverInfo.getUsername(),
                        serverInfo.getHost(),
                        serverInfo.getPort()
                )
                .verify(Duration.ofMillis(connectionTimeout))
                .getSession();

        // Load private key
        FileKeyPairProvider keyProvider = new FileKeyPairProvider(
                Paths.get(serverInfo.getPrivateKeyPath())
        );
        session.setKeyIdentityProvider(keyProvider);

        // Authenticate
        session.auth().verify(Duration.ofMillis(connectionTimeout));

        logger.info("SSH connection established to {}", serverInfo.getName());
        return session;
    }

    @Override
    public PooledObject<ClientSession> wrap(ClientSession session) {
        return new DefaultPooledObject<>(session);
    }

    @Override
    public void destroyObject(PooledObject<ClientSession> p) throws Exception {
        ClientSession session = p.getObject();
        if (session != null && session.isOpen()) {
            logger.debug("Closing SSH session to {}", serverInfo.getName());
            session.close();
        }
    }

    @Override
    public boolean validateObject(PooledObject<ClientSession> p) {
        ClientSession session = p.getObject();
        return session != null && session.isOpen() && session.isAuthenticated();
    }

    public void shutdown() {
        if (client != null) {
            client.stop();
        }
    }
}