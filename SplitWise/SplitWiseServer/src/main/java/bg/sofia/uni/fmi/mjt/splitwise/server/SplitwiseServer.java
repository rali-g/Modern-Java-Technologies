package bg.sofia.uni.fmi.mjt.splitwise.server;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import bg.sofia.uni.fmi.mjt.splitwise.server.command.CommandCreator;
import bg.sofia.uni.fmi.mjt.splitwise.server.command.CommandExecutor;

/**
 * SplitwiseServer uses Java NIO for efficient handling of multiple clients.
 */
public class SplitwiseServer {
    private static final int ZERO = 0;
    private static final int BUFFER_SIZE = 1024;
    private static final String HOST = "localhost";

    private final CommandExecutor commandExecutor;
    private final int port;
    private final Map<SocketChannel, ClientSession> sessions;

    private boolean isServerWorking;
    private Selector selector;

    public SplitwiseServer(int port, CommandExecutor commandExecutor) {
        this.port = port;
        this.commandExecutor = commandExecutor;
        this.sessions = new ConcurrentHashMap<>();
    }

    public void start() {
        try (ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
                Selector selector = Selector.open()) {

            this.selector = selector;
            configureServerSocketChannel(serverSocketChannel, selector);

            isServerWorking = true;
            runServerLoop(selector);

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to start server", e);
        }
    }

    private void runServerLoop(Selector selector) throws IOException {
        while (isServerWorking) {
            int readyChannels = selector.select();

            if (readyChannels == ZERO) {
                continue;
            }

            processSelectedKeys(selector);
        }
    }

    private void processSelectedKeys(Selector selector) throws IOException {
        Set<SelectionKey> selectedKeys = selector.selectedKeys();
        Iterator<SelectionKey> keyIterator = selectedKeys.iterator();

        while (keyIterator.hasNext()) {
            SelectionKey key = keyIterator.next();
            keyIterator.remove();

            if (!key.isValid()) {
                continue;
            }

            if (key.isAcceptable()) {
                accept(selector, key);
            } else if (key.isReadable()) {
                handleRead(key);
            }
        }
    }

    public void stop() {
        isServerWorking = false;
        if (selector != null && selector.isOpen()) {
            selector.wakeup();
        }
    }

    private void configureServerSocketChannel(ServerSocketChannel channel, Selector selector) throws IOException {
        channel.bind(new InetSocketAddress(HOST, port));
        channel.configureBlocking(false);
        channel.register(selector, SelectionKey.OP_ACCEPT);
    }

    private void accept(Selector selector, SelectionKey key) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel clientChannel = serverChannel.accept();

        if (clientChannel == null) {
            return;
        }

        clientChannel.configureBlocking(false);

        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
        clientChannel.register(selector, SelectionKey.OP_READ, buffer);

        ClientSession session = new ClientSession(clientChannel);
        sessions.put(clientChannel, session);

        System.out.println("Accepted connection from " + clientChannel.getRemoteAddress());
    }

    private void handleRead(SelectionKey key) throws IOException {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        ByteBuffer buffer = (ByteBuffer) key.attachment();

        buffer.clear();
        int readBytes = clientChannel.read(buffer);

        if (readBytes < ZERO) {
            handleClientDisconnect(clientChannel, key);
            return;
        }

        if (readBytes == ZERO) {
            return;
        }

        String clientInput = extractClientInput(buffer, clientChannel);
        ClientSession session = getOrCreateSession(clientChannel);
        processClientCommand(clientChannel, clientInput, session, buffer);
    }

    private void handleClientDisconnect(SocketChannel clientChannel, SelectionKey key) throws IOException {
        System.out.println("Client disconnected: " + clientChannel.getRemoteAddress());
        ClientSession session = sessions.remove(clientChannel);

        if (session != null && session.isLoggedIn()) {
            commandExecutor.handleClientDisconnect(session.getUsername());
        }

        clientChannel.close();
        key.cancel();
    }

    private String extractClientInput(ByteBuffer buffer, SocketChannel clientChannel) throws IOException {
        buffer.flip();

        byte[] clientInputBytes = new byte[buffer.remaining()];
        buffer.get(clientInputBytes);

        String clientInput = new String(clientInputBytes, StandardCharsets.UTF_8).trim();
        System.out.println("Received from " + clientChannel.getRemoteAddress() + ": " + clientInput);

        return clientInput;
    }

    private ClientSession getOrCreateSession(SocketChannel clientChannel) {
        ClientSession session = sessions.get(clientChannel);
        if (session == null) {
            session = new ClientSession(clientChannel);
            sessions.put(clientChannel, session);
        }
        return session;
    }

    private void processClientCommand(SocketChannel clientChannel, String clientInput,
            ClientSession session, ByteBuffer buffer) throws IOException {
        CommandExecutor.ClientCommandResult result =
                commandExecutor.execute(CommandCreator.newCommand(clientInput), session.getUsername());

        session.setUsername(result.currentUser());

        String output = result.response();
        writeClientOutput(clientChannel, output, buffer);
    }

    private void writeClientOutput(SocketChannel clientChannel, String output, ByteBuffer buffer) throws IOException {
        buffer.clear();
        buffer.put(output.getBytes(StandardCharsets.UTF_8));
        buffer.flip();

        clientChannel.write(buffer);
    }

}