package bg.sofia.uni.fmi.mjt.music.server.repository;

import bg.sofia.uni.fmi.mjt.music.server.model.Playlist;
import bg.sofia.uni.fmi.mjt.music.server.model.Song;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.PlaylistAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.PlaylistNotFoundException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.SongAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.music.server.repository.exception.SongNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryPlaylistRepositoryTest {

    private InMemoryPlaylistRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPlaylistRepository();
    }

    @Test
    void testCreatePlaylistSuccessfully() throws PlaylistAlreadyExistsException {
        repository.createPlaylist("MyPlaylist");
        Collection<String> playlists = repository.getAllPlaylists();

        assertTrue(playlists.contains("MyPlaylist"));
        assertEquals(1, playlists.size());
    }

    @Test
    void testCreatePlaylistThrowsExceptionWhenPlaylistAlreadyExists() throws PlaylistAlreadyExistsException {
        repository.createPlaylist("MyPlaylist");

        assertThrows(PlaylistAlreadyExistsException.class,
            () -> repository.createPlaylist("MyPlaylist"));
    }

    @Test
    void testAddSongSuccessfully() throws Exception {
        repository.createPlaylist("MyPlaylist");
        Song song = repository.addSong("MyPlaylist", "Imagine", "John-Lennon", 183);

        assertNotNull(song);
        assertEquals("Imagine", song.title());
    }

    @Test
    void testAddSongThrowsExceptionWhenPlaylistDoesNotExist() {
        assertThrows(PlaylistNotFoundException.class,
            () -> repository.addSong("NonExistent", "Song", "Artist", 200));
    }

    @Test
    void testAddSongThrowsExceptionWhenSongAlreadyExists() throws Exception {
        repository.createPlaylist("MyPlaylist");
        repository.addSong("MyPlaylist", "Imagine", "John-Lennon", 183);

        assertThrows(SongAlreadyExistsException.class,
            () -> repository.addSong("MyPlaylist", "Imagine", "John-Lennon", 183));
    }

    @Test
    void testLikeSongSuccessfully() throws Exception {
        repository.createPlaylist("MyPlaylist");
        repository.addSong("MyPlaylist", "Imagine", "John-Lennon", 183);

        int likes = repository.likeSong("MyPlaylist", "Imagine", "John-Lennon");

        assertEquals(1, likes);
    }

    @Test
    void testLikeSongThrowsExceptionWhenSongDoesNotExist() throws Exception {
        repository.createPlaylist("MyPlaylist");

        assertThrows(SongNotFoundException.class,
            () -> repository.likeSong("MyPlaylist", "NonExistent", "Artist"));
    }

    @Test
    void testUnlikeSongSuccessfully() throws Exception {
        repository.createPlaylist("MyPlaylist");
        repository.addSong("MyPlaylist", "Imagine", "John-Lennon", 183);
        repository.likeSong("MyPlaylist", "Imagine", "John-Lennon");

        int likes = repository.unlikeSong("MyPlaylist", "Imagine", "John-Lennon");

        assertEquals(0, likes);
    }

    @Test
    void testUnlikeSongDoesNotGoBelowZero() throws Exception {
        repository.createPlaylist("MyPlaylist");
        repository.addSong("MyPlaylist", "Song", "Artist", 200);

        int likes = repository.unlikeSong("MyPlaylist", "Song", "Artist");

        assertEquals(0, likes);
    }


    @Test
    void testGetAllPlaylistsReturnsEmptyCollectionWhenNoPlaylists() {
        Collection<String> playlists = repository.getAllPlaylists();

        assertNotNull(playlists);
        assertTrue(playlists.isEmpty());
    }

    @Test
    void testGetPlaylistSuccessfully() throws Exception {
        repository.createPlaylist("MyPlaylist");
        repository.addSong("MyPlaylist", "Imagine", "John-Lennon", 183);

        Playlist playlist = repository.getPlaylist("MyPlaylist");

        assertNotNull(playlist);
        assertEquals("MyPlaylist", playlist.getName());
    }

    @Test
    void testGetPlaylistThrowsExceptionWhenPlaylistDoesNotExist() {
        assertThrows(PlaylistNotFoundException.class,
            () -> repository.getPlaylist("NonExistent"));
    }
}

