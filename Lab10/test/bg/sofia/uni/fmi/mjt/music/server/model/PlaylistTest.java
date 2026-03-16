package bg.sofia.uni.fmi.mjt.music.server.model;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PlaylistTest {

    @Test
    void testPlaylistCreationWithValidParameters() {
        Map<Song, Integer> songs = new HashMap<>();
        songs.put(new Song("Imagine", "John-Lennon", 183), 5);

        Playlist playlist = new Playlist("MyPlaylist", songs);

        assertEquals("MyPlaylist", playlist.getName());
        assertEquals(1, playlist.getSongs().size());
    }

    @Test
    void testPlaylistThrowsExceptionWhenNameIsNull() {
        Map<Song, Integer> songs = new HashMap<>();

        assertThrows(IllegalArgumentException.class,
            () -> new Playlist(null, songs));
    }

    @Test
    void testPlaylistThrowsExceptionWhenNameIsBlank() {
        Map<Song, Integer> songs = new HashMap<>();

        assertThrows(IllegalArgumentException.class,
            () -> new Playlist("   ", songs));
    }

    @Test
    void testPlaylistThrowsExceptionWhenSongsMapIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Playlist("MyPlaylist", null));
    }

    @Test
    void testPlaylistGetSongsReturnsUnmodifiableMap() {
        Map<Song, Integer> songs = new HashMap<>();
        Song song = new Song("Imagine", "John-Lennon", 183);
        songs.put(song, 5);

        Playlist playlist = new Playlist("MyPlaylist", songs);
        Map<Song, Integer> returnedSongs = playlist.getSongs();

        assertThrows(UnsupportedOperationException.class,
            () -> returnedSongs.put(new Song("Test", "Test", 100), 0));
    }

    @Test
    void testPlaylistEqualityBasedOnName() {
        Map<Song, Integer> songs1 = new HashMap<>();
        Map<Song, Integer> songs2 = new HashMap<>();
        songs1.put(new Song("Song1", "Artist1", 100), 1);
        songs2.put(new Song("Song2", "Artist2", 200), 2);

        Playlist playlist1 = new Playlist("MyPlaylist", songs1);
        Playlist playlist2 = new Playlist("MyPlaylist", songs2);

        assertEquals(playlist1, playlist2);
    }

    @Test
    void testPlaylistInequalityWhenNameDiffers() {
        Map<Song, Integer> songs = new HashMap<>();

        Playlist playlist1 = new Playlist("Playlist1", songs);
        Playlist playlist2 = new Playlist("Playlist2", songs);

        assertNotEquals(playlist1, playlist2);
    }

    @Test
    void testPlaylistHashCodeConsistency() {
        Map<Song, Integer> songs1 = new HashMap<>();
        Map<Song, Integer> songs2 = new HashMap<>();

        Playlist playlist1 = new Playlist("MyPlaylist", songs1);
        Playlist playlist2 = new Playlist("MyPlaylist", songs2);

        assertEquals(playlist1.hashCode(), playlist2.hashCode());
    }

    @Test
    void testPlaylistWithEmptySongsMap() {
        Map<Song, Integer> songs = new HashMap<>();
        Playlist playlist = new Playlist("EmptyPlaylist", songs);

        assertEquals("EmptyPlaylist", playlist.getName());
        assertTrue(playlist.getSongs().isEmpty());
    }

    @Test
    void testPlaylistWithMultipleSongs() {
        Map<Song, Integer> songs = new HashMap<>();
        songs.put(new Song("Imagine", "John-Lennon", 183), 5);
        songs.put(new Song("Yesterday", "The-Beatles", 145), 10);
        songs.put(new Song("Bohemian-Rhapsody", "Queen", 354), 15);

        Playlist playlist = new Playlist("MyPlaylist", songs);

        assertEquals(3, playlist.getSongs().size());
    }
}

