package bg.sofia.uni.fmi.mjt.music.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class MusicStreamingClient {

    private static final int RECEIVER_THREAD_JOIN_TIMEOUT_MS = 1000;
    private static final int DEFAULT_PORT = 8888;
    private static final int EXPECTED_ARGS_COUNT = 2;
    private static final int HOST_ARG_INDEX = 0;
    private static final int PORT_ARG_INDEX = 1;

    private final String host;
    private final int port;

    public MusicStreamingClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {
        try (Socket socket = new Socket(host, port);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to Music Streaming Server at " + host + ":" + port);
            System.out.println("Type 'disconnect' to exit.");
            System.out.println();

            Thread receiverThread = new Thread(() -> {
                try {
                    String response;
                    while ((response = reader.readLine()) != null) {
                        System.out.println("Server: " + response);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    if (!socket.isClosed()) {
                        System.err.println("Error reading from server: " + e.getMessage());
                    }
                }
            });

            receiverThread.start();

            System.out.print("> ");
            while (scanner.hasNextLine()) {
                String command = scanner.nextLine().trim();

                if (command.isEmpty()) {
                    System.out.print("> ");
                    continue;
                }

                writer.println(command);

                if (command.equals("disconnect")) {
                    break;
                }
            }

            receiverThread.join(RECEIVER_THREAD_JOIN_TIMEOUT_MS);
            System.out.println("Disconnected from server.");

        } catch (IOException e) {
            System.err.println("Could not connect to server: " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("Client interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        String host = "localhost";
        int port = DEFAULT_PORT;

        if (args.length == EXPECTED_ARGS_COUNT) {
            host = args[HOST_ARG_INDEX];
            port = Integer.parseInt(args[PORT_ARG_INDEX]);
        }

        MusicStreamingClient client = new MusicStreamingClient(host, port);
        client.start();
    }
}

