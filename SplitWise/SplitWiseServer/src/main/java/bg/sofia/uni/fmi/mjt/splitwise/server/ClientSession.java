package bg.sofia.uni.fmi.mjt.splitwise.server;

import java.nio.channels.SocketChannel;

/**
 * Represents a client session with associated user information.
 */
public class ClientSession {
    private final SocketChannel channel;
    private String username;

    public ClientSession(SocketChannel channel) {
        this.channel = channel;
        this.username = null;
    }

    public SocketChannel getChannel() {
        return channel;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isLoggedIn() {
        return username != null;
    }

    public void logout() {
        this.username = null;
    }
}

