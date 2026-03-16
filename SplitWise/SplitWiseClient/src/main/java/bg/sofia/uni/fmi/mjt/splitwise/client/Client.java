package bg.sofia.uni.fmi.mjt.splitwise.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

/**
 * Client class for connecting to the SplitWise server and sending commands.
 */
public class Client {
    private static final int BUFFER_SIZE = 1024;
    private static final String SERVER_CONNECTION_ERROR = "Unable to connect to the server. Please try again later.";
    private static final String DISCONNECT_COMMAND = "disconnect";
    private static final String DISCONNECTED_MESSAGE = "Disconnected from server.";
    private static final String SERVER_CLOSED_CONNECTION = "Server closed the connection.";
    private static final String ERROR_PREFIX = "Error: ";
    private static final String PROMPT = "> ";
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;
    private static final int HOST_ARG_INDEX = 0;
    private static final int PORT_ARG_INDEX = 1;

    private final String host;
    private final int port;

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {
        try (SocketChannel socketChannel = SocketChannel.open();
                BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {

            socketChannel.connect(new InetSocketAddress(host, port));
            printWelcomeMessages();

            ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);
            runClientLoop(socketChannel, reader, buffer);

        } catch (IOException e) {
            System.err.println(SERVER_CONNECTION_ERROR);
            System.err.println(ERROR_PREFIX + e.getMessage());
        }
    }

    private void printWelcomeMessages() {
        System.out.println("Connected to SplitWise server at " + host + ":" + port);
        System.out.println("Type 'help' for available commands or 'disconnect' to exit.");
        System.out.println();
    }

    private void runClientLoop(SocketChannel socketChannel, BufferedReader reader, ByteBuffer buffer)
            throws IOException {
        while (true) {
            System.out.print(PROMPT);
            String message = reader.readLine();

            if (message == null || message.trim().isEmpty()) {
                continue;
            }

            if (DISCONNECT_COMMAND.equalsIgnoreCase(message.trim())) {
                System.out.println(DISCONNECTED_MESSAGE);
                break;
            }

            sendMessage(socketChannel, message, buffer);

            if (!readResponse(socketChannel, buffer)) {
                break;
            }
        }
    }

    private void sendMessage(SocketChannel socketChannel, String message, ByteBuffer buffer) throws IOException {
        buffer.clear();
        buffer.put(message.getBytes(StandardCharsets.UTF_8));
        buffer.flip();
        socketChannel.write(buffer);
    }

    private boolean readResponse(SocketChannel socketChannel, ByteBuffer buffer) throws IOException {
        buffer.clear();
        int bytesRead = socketChannel.read(buffer);

        if (bytesRead < 0) {
            System.out.println(SERVER_CLOSED_CONNECTION);
            return false;
        }

        buffer.flip();
        byte[] responseBytes = new byte[buffer.remaining()];
        buffer.get(responseBytes);
        String response = new String(responseBytes, StandardCharsets.UTF_8);

        System.out.println(response);
        System.out.println();
        return true;
    }

    public static void main(String[] args) {
        String host = args.length > HOST_ARG_INDEX ? args[HOST_ARG_INDEX] : DEFAULT_HOST;
        int port = args.length > PORT_ARG_INDEX ? Integer.parseInt(args[PORT_ARG_INDEX]) : DEFAULT_PORT;

        Client client = new Client(host, port);
        client.start();
    }
}

