package com.example.logmcp.service;

import com.example.logmcp.model.CommandResult;
import com.example.logmcp.pool.SshConnectionPool;
import org.apache.sshd.client.channel.ChannelExec;
import org.apache.sshd.client.channel.ClientChannelEvent;
import org.apache.sshd.client.session.ClientSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.EnumSet;

public class CommandExecutor {

    private static final Logger logger = LoggerFactory.getLogger(CommandExecutor.class);

    private final SshConnectionPool pool;

    public CommandExecutor(SshConnectionPool pool) {
        this.pool = pool;
    }

    public CommandResult execute(String serverName, String command, int timeoutMs) {
        ClientSession session = null;

        try {
            session = pool.borrowConnection(serverName);

            logger.debug("Executing command on {}: {}", serverName, command);

            ByteArrayOutputStream stdout = new ByteArrayOutputStream();
            ByteArrayOutputStream stderr = new ByteArrayOutputStream();

            ChannelExec channel = session.createExecChannel(command);
            channel.setOut(stdout);
            channel.setErr(stderr);

            channel.open().verify(Duration.ofMillis(timeoutMs));
            channel.waitFor(
                    EnumSet.of(ClientChannelEvent.CLOSED),
                    Duration.ofMillis(timeoutMs)
            );

            Integer exitStatus = channel.getExitStatus();
            int exitCode = exitStatus != null ? exitStatus : -1;

            String stdoutStr = stdout.toString(StandardCharsets.UTF_8);
            String stderrStr = stderr.toString(StandardCharsets.UTF_8);

            logger.debug("Command completed with exit stdoutStr: {}", stdoutStr);
            logger.debug("Command completed with exit stderrStr: {}", stderrStr);
            logger.debug("Command completed with exit code: {}", exitCode);

            return new CommandResult(exitCode, stdoutStr, stderrStr);

        } catch (Exception e) {
            logger.error("Error executing command on {}: {}", serverName, e.getMessage());
            return new CommandResult(-1, "", "Error: " + e.getMessage());
        } finally {
            if (session != null) {
                pool.returnConnection(serverName, session);
            }
        }
    }
}