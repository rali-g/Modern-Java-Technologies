package bg.sofia.uni.fmi.mjt.music.server.repository;

import bg.sofia.uni.fmi.mjt.music.server.model.Playlist;
import bg.sofia.uni.fmi.mjt.music.server.model.Song;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.PlaylistAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.PlaylistNotFoundException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.SongAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.SongNotFoundException;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPlaylistRepository implements PlaylistRepository {

    private static final int INITIAL_LIKES = 0;
    private static final int DUMMY_DURATION_FOR_SONG_LOOKUP = 1;
    private static final int LIKE_INCREMENT = 1;
    private static final int UNLIKE_DECREMENT = 1;
    private static final int MINIMUM_LIKES = 0;

    private final Map<String, Map<Song, Integer>> playlists;

    public InMemoryPlaylistRepository() {
        this.playlists = new ConcurrentHashMap<>();
    }

    @Override
    public void createPlaylist(String playlistName) throws PlaylistAlreadyExistsException {
        if (playlistName == null || playlistName.isBlank()) {
            throw new IllegalArgumentException("Playlist name cannot be null or blank");
        }

        if (playlists.containsKey(playlistName)) {
            throw new PlaylistAlreadyExistsException("Playlist " + playlistName + " already exists.");
        }

        playlists.put(playlistName, new ConcurrentHashMap<>());
    }

    @Override
    public Song addSong(String playlistName, String songTitle, String artistName, int duration)
            throws PlaylistNotFoundException, SongAlreadyExistsException {

        if (!playlists.containsKey(playlistName)) {
            throw new PlaylistNotFoundException("Playlist " + playlistName + " does not exist.");
        }

        Song song = new Song(songTitle, artistName, duration);
        Map<Song, Integer> playlistSongs = playlists.get(playlistName);

        if (playlistSongs.containsKey(song)) {
            throw new SongAlreadyExistsException(
                "Song " + songTitle + " by " + artistName + " already exists in playlist " + playlistName + "."
            );
        }

        playlistSongs.put(song, INITIAL_LIKES);
        return song;
    }

    @Override
    public int likeSong(String playlistName, String songTitle, String artistName)
            throws PlaylistNotFoundException, SongNotFoundException {

        if (!playlists.containsKey(playlistName)) {
            throw new PlaylistNotFoundException("Playlist " + playlistName + " does not exist.");
        }

        Map<Song, Integer> playlistSongs = playlists.get(playlistName);
        Song song = new Song(songTitle, artistName, DUMMY_DURATION_FOR_SONG_LOOKUP);

        Song foundSong = findSongInPlaylist(playlistSongs, song);
        if (foundSong == null) {
            throw new SongNotFoundException(
                "Song " + songTitle + " by " + artistName + " does not exist in playlist " + playlistName + "."
            );
        }

        int currentLikes = playlistSongs.get(foundSong);
        int newLikes = currentLikes + LIKE_INCREMENT;
        playlistSongs.put(foundSong, newLikes);

        return newLikes;
    }

    @Override
    public int unlikeSong(String playlistName, String songTitle, String artistName)
            throws PlaylistNotFoundException, SongNotFoundException {

        if (!playlists.containsKey(playlistName)) {
            throw new PlaylistNotFoundException("Playlist " + playlistName + " does not exist.");
        }

        Map<Song, Integer> playlistSongs = playlists.get(playlistName);
        Song song = new Song(songTitle, artistName, DUMMY_DURATION_FOR_SONG_LOOKUP);

        Song foundSong = findSongInPlaylist(playlistSongs, song);
        if (foundSong == null) {
            throw new SongNotFoundException(
                "Song " + songTitle + " by " + artistName + " does not exist in playlist " + playlistName + "."
            );
        }

        int currentLikes = playlistSongs.get(foundSong);
        int newLikes = Math.max(MINIMUM_LIKES, currentLikes - UNLIKE_DECREMENT);
        playlistSongs.put(foundSong, newLikes);

        return newLikes;
    }

    @Override
    public Collection<String> getAllPlaylists() {
        return playlists.keySet();
    }

    @Override
    public Playlist getPlaylist(String playlistName) throws PlaylistNotFoundException {
        if (!playlists.containsKey(playlistName)) {
            throw new PlaylistNotFoundException("Playlist " + playlistName + " does not exist.");
        }

        Map<Song, Integer> songs = new HashMap<>(playlists.get(playlistName));
        return new Playlist(playlistName, songs);
    }

    private Song findSongInPlaylist(Map<Song, Integer> playlistSongs, Song targetSong) {
        for (Song song : playlistSongs.keySet()) {
            if (song.equals(targetSong)) {
                return song;
            }
        }
        return null;
    }
}

