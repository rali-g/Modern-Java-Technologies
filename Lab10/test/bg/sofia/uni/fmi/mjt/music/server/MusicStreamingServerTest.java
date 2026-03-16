package bg.sofia.uni.fmi.mjt.music.server;

import bg.sofia.uni.fmi.mjt.music.server.repository.InMemoryPlaylistRepository;
import bg.sofia.uni.fmi.mjt.music.server.repository.PlaylistRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

class MusicStreamingServerTest {

    private static final String HOST = "localhost";
    private static final int PORT = 8889;

    private MusicStreamingServer server;
    private Thread serverThread;

    @BeforeEach
    void setUp() {
        PlaylistRepository repository = new InMemoryPlaylistRepository();
        server = new MusicStreamingServer(PORT, repository);

        serverThread = new Thread(() -> server.start());
        serverThread.start();

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterEach
    void tearDown() {
        server.stop();
        serverThread.interrupt();

        try {
            serverThread.join(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    void testServerStartsAndAcceptsConnections() throws IOException {
        try (Socket socket = new Socket(HOST, PORT)) {
            assertTrue(socket.isConnected());
        }
    }

    @Test
    void testCreatePlaylistCommand() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("create-playlist MyPlaylist");
            String response = reader.readLine();

            assertTrue(response.startsWith("OK:"));
        }
    }

    @Test
    void testCreatePlaylistAlreadyExistsError() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("create-playlist MyPlaylist");
            reader.readLine();

            writer.println("create-playlist MyPlaylist");
            String response = reader.readLine();

            assertTrue(response.startsWith("ERROR:"));
        }
    }

    @Test
    void testAddSongCommand() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("create-playlist MyPlaylist");
            reader.readLine();

            writer.println("add-song MyPlaylist Imagine John-Lennon 183");
            String response = reader.readLine();

            assertTrue(response.startsWith("OK:"));
        }
    }

    @Test
    void testAddSongToNonExistentPlaylist() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("add-song NonExistent Song Artist 200");
            String response = reader.readLine();

            assertTrue(response.startsWith("ERROR:"));
        }
    }

    @Test
    void testAddSongWithInvalidDuration() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("create-playlist MyPlaylist");
            reader.readLine();

            writer.println("add-song MyPlaylist Song Artist abc");
            String response = reader.readLine();

            assertTrue(response.startsWith("ERROR:"));
        }
    }

    @Test
    void testLikeSongCommand() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("create-playlist MyPlaylist");
            reader.readLine();

            writer.println("add-song MyPlaylist Imagine John-Lennon 183");
            reader.readLine();

            writer.println("like-song MyPlaylist Imagine John-Lennon");
            String response = reader.readLine();

            assertTrue(response.startsWith("OK:"));
        }
    }

    @Test
    void testListPlaylistsCommand() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("list-playlists");
            String response = reader.readLine();

            assertTrue(response.startsWith("OK:"));
        }
    }

    @Test
    void testGetPlaylistCommand() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("create-playlist MyPlaylist");
            reader.readLine();

            writer.println("add-song MyPlaylist Imagine John-Lennon 183");
            reader.readLine();

            writer.println("get-playlist MyPlaylist");
            String response = reader.readLine();

            assertNotNull(response);
            assertTrue(response.startsWith("OK:"));
            assertTrue(response.contains("Imagine"));
        }
    }

    @Test
    void testGetNonExistentPlaylist() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("get-playlist NonExistent");
            String response = reader.readLine();

            assertTrue(response.startsWith("ERROR:"));
        }
    }

    @Test
    void testUnknownCommand() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("unknown-command");
            String response = reader.readLine();

            assertTrue(response.startsWith("ERROR:"));
        }
    }

    @Test
    void testDisconnectCommand() throws IOException {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            writer.println("disconnect");
            String response = reader.readLine();

            assertTrue(response.startsWith("OK:"));
        }
    }
}

