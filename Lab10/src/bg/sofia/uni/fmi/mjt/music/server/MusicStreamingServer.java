package bg.sofia.uni.fmi.mjt.music.server;

import bg.sofia.uni.fmi.mjt.music.server.model.Playlist;
import bg.sofia.uni.fmi.mjt.music.server.model.Song;
import bg.sofia.uni.fmi.mjt.music.server.repository.PlaylistRepository;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.PlaylistAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.PlaylistNotFoundException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.SongAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.SongNotFoundException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MusicStreamingServer {

    private static final int EXPECTED_CREATE_PLAYLIST_ARGS = 2;
    private static final int EXPECTED_ADD_SONG_ARGS = 5;
    private static final int EXPECTED_LIKE_UNLIKE_ARGS = 4;
    private static final int EXPECTED_LIST_PLAYLISTS_ARGS = 1;
    private static final int EXPECTED_GET_PLAYLIST_ARGS = 2;
    private static final int PLAYLIST_NAME_INDEX = 1;
    private static final int SONG_TITLE_INDEX = 2;
    private static final int ARTIST_NAME_INDEX = 3;
    private static final int DURATION_INDEX = 4;

    private final int port;
    private final PlaylistRepository playlistRepository;
    private ServerSocket serverSocket;
    private ExecutorService executorService;
    private volatile boolean isRunning;

    public MusicStreamingServer(int port, PlaylistRepository playlistRepository) {
        this.port = port;
        this.playlistRepository = playlistRepository;
        this.isRunning = false;
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            executorService = Executors.newCachedThreadPool();
            isRunning = true;

            System.out.println("Music Streaming Server started on port " + port);

            while (isRunning) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("New client connected: " + clientSocket.getInetAddress());
                    executorService.execute(new ClientHandler(clientSocket));
                } catch (IOException e) {
                    if (isRunning) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not start server on port " + port + ": " + e.getMessage());
        }
    }

    public void stop() {
        isRunning = false;

        try {
            if (executorService != null) {
                executorService.shutdownNow();
            }
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            System.out.println("Music Streaming Server stopped.");
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

                String inputLine;
                while ((inputLine = reader.readLine()) != null) {
                    String response = processCommand(inputLine.trim());
                    writer.println(response);

                    if (inputLine.trim().equals("disconnect")) {
                        break;
                    }
                }
            } catch (IOException e) {
                System.err.println("Error handling client: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                    System.out.println("Client disconnected: " + socket.getInetAddress());
                } catch (IOException e) {
                    System.err.println("Error closing client socket: " + e.getMessage());
                }
            }
        }

        private String processCommand(String command) {
            if (command == null || command.isEmpty()) {
                return createErrorResponse("Empty command");
            }

            String[] parts = command.split("\\s+");
            String commandName = parts[0];

            try {
                return switch (commandName) {
                    case "create-playlist" -> handleCreatePlaylist(parts);
                    case "add-song" -> handleAddSong(parts);
                    case "like-song" -> handleLikeSong(parts);
                    case "unlike-song" -> handleUnlikeSong(parts);
                    case "list-playlists" -> handleListPlaylists(parts);
                    case "get-playlist" -> handleGetPlaylist(parts);
                    case "disconnect" -> handleDisconnect();
                    default -> createErrorResponse("Unknown command");
                };
            } catch (Exception e) {
                return createErrorResponse(e.getMessage());
            }
        }

        private String handleCreatePlaylist(String[] parts) {
            if (parts.length != EXPECTED_CREATE_PLAYLIST_ARGS) {
                return createErrorResponse("Usage: create-playlist <playlist_name>");
            }

            String playlistName = parts[PLAYLIST_NAME_INDEX];
            try {
                playlistRepository.createPlaylist(playlistName);
                return createSuccessResponse("Playlist " + playlistName + " created successfully.");
            } catch (PlaylistAlreadyExistsException e) {
                return createErrorResponse("Playlist " + playlistName + " already exists.");
            }
        }

        private String handleAddSong(String[] parts) {
            if (parts.length != EXPECTED_ADD_SONG_ARGS) {
                return createErrorResponse("Usage: add-song <playlist_name> <song_title> <artist_name> <duration>");
            }

            String playlistName = parts[PLAYLIST_NAME_INDEX];
            String songTitle = parts[SONG_TITLE_INDEX];
            String artistName = parts[ARTIST_NAME_INDEX];

            Integer duration = parseDuration(parts[DURATION_INDEX]);
            if (duration == null) {
                return createErrorResponse("Duration must be a positive integer");
            }

            try {
                playlistRepository.addSong(playlistName, songTitle, artistName, duration);
                return createSuccessResponse("Song " + songTitle + " by " + artistName + " added successfully.");
            } catch (PlaylistNotFoundException e) {
                return createErrorResponse("Playlist " + playlistName + " does not exist.");
            } catch (SongAlreadyExistsException e) {
                return createErrorResponse("Song " + songTitle + " by " + artistName +
                                         " already exists in playlist " + playlistName + ".");
            } catch (IllegalArgumentException e) {
                return createErrorResponse("Duration must be a positive integer");
            }
        }

        private Integer parseDuration(String durationStr) {
            try {
                int duration = Integer.parseInt(durationStr);
                if (duration <= 0) {
                    return null;
                }
                return duration;
            } catch (NumberFormatException e) {
                return null;
            }
        }

        private String handleLikeSong(String[] parts) {
            if (parts.length != EXPECTED_LIKE_UNLIKE_ARGS) {
                return createErrorResponse("Usage: like-song <playlist_name> <song_title> <artist_name>");
            }

            String playlistName = parts[PLAYLIST_NAME_INDEX];
            String songTitle = parts[SONG_TITLE_INDEX];
            String artistName = parts[ARTIST_NAME_INDEX];

            try {
                int likes = playlistRepository.likeSong(playlistName, songTitle, artistName);
                return createSuccessResponse("Song " + songTitle + " by " + artistName + " liked. Likes: " + likes);
            } catch (PlaylistNotFoundException e) {
                return createErrorResponse("Playlist " + playlistName + " does not exist.");
            } catch (SongNotFoundException e) {
                return createErrorResponse("Song " + songTitle + " by " + artistName +
                                         " does not exist in playlist " + playlistName + ".");
            }
        }

        private String handleUnlikeSong(String[] parts) {
            if (parts.length != EXPECTED_LIKE_UNLIKE_ARGS) {
                return createErrorResponse("Usage: unlike-song <playlist_name> <song_title> <artist_name>");
            }

            String playlistName = parts[PLAYLIST_NAME_INDEX];
            String songTitle = parts[SONG_TITLE_INDEX];
            String artistName = parts[ARTIST_NAME_INDEX];

            try {
                int likes = playlistRepository.unlikeSong(playlistName, songTitle, artistName);
                return createSuccessResponse("Song " + songTitle + " by " + artistName + " unliked. Likes: " + likes);
            } catch (PlaylistNotFoundException e) {
                return createErrorResponse("Playlist " + playlistName + " does not exist.");
            } catch (SongNotFoundException e) {
                return createErrorResponse("Song " + songTitle + " by " + artistName +
                                         " does not exist in playlist " + playlistName + ".");
            }
        }

        private String handleListPlaylists(String[] parts) {
            if (parts.length != EXPECTED_LIST_PLAYLISTS_ARGS) {
                return createErrorResponse("Usage: list-playlists");
            }

            Collection<String> playlists = playlistRepository.getAllPlaylists();
            if (playlists.isEmpty()) {
                return "OK: No playlists available";
            }

            StringBuilder response = new StringBuilder("OK: Playlists: ");
            boolean first = true;
            for (String playlist : playlists) {
                if (!first) {
                    response.append(", ");
                }
                response.append(playlist);
                first = false;
            }

            return response.toString();
        }

        private String handleGetPlaylist(String[] parts) {
            if (parts.length != EXPECTED_GET_PLAYLIST_ARGS) {
                return createErrorResponse("Usage: get-playlist <playlist_name>");
            }

            String playlistName = parts[PLAYLIST_NAME_INDEX];
            try {
                Playlist playlist = playlistRepository.getPlaylist(playlistName);
                return createPlaylistResponse(playlist);
            } catch (PlaylistNotFoundException e) {
                return createErrorResponse("Playlist " + playlistName + " does not exist.");
            }
        }

        private String handleDisconnect() {
            return "OK: Disconnected from server.";
        }

        private String createSuccessResponse(String message) {
            return "OK: " + message;
        }

        private String createErrorResponse(String message) {
            return "ERROR: " + message;
        }

        private String createPlaylistResponse(Playlist playlist) {
            StringBuilder response = new StringBuilder();
            response.append("OK: Playlist '").append(playlist.getName()).append("' - ");

            Map<Song, Integer> songs = playlist.getSongs();
            if (songs.isEmpty()) {
                response.append("No songs");
            } else {
                response.append("Songs: ");
                boolean first = true;
                for (Map.Entry<Song, Integer> entry : songs.entrySet()) {
                    if (!first) {
                        response.append(", ");
                    }
                    Song song = entry.getKey();
                    int likes = entry.getValue();
                    response.append(song.title())
                           .append(" by ").append(song.artist())
                           .append(" (").append(song.duration()).append("s, ")
                           .append(likes).append(" likes)");
                    first = false;
                }
            }

            return response.toString();
        }
    }
}

