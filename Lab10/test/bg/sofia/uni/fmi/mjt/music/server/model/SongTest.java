package bg.sofia.uni.fmi.mjt.music.server.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SongTest {

    @Test
    void testSongCreationWithValidParameters() {
        Song song = new Song("Imagine", "John-Lennon", 183);

        assertEquals("Imagine", song.title());
        assertEquals("John-Lennon", song.artist());
        assertEquals(183, song.duration());
    }

    @Test
    void testSongThrowsExceptionWhenTitleIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Song(null, "Artist", 200));
    }

    @Test
    void testSongThrowsExceptionWhenTitleIsBlank() {
        assertThrows(IllegalArgumentException.class,
            () -> new Song("   ", "Artist", 200));
    }

    @Test
    void testSongThrowsExceptionWhenArtistIsNull() {
        assertThrows(IllegalArgumentException.class,
            () -> new Song("Title", null, 200));
    }

    @Test
    void testSongThrowsExceptionWhenArtistIsBlank() {
        assertThrows(IllegalArgumentException.class,
            () -> new Song("Title", "   ", 200));
    }

    @Test
    void testSongThrowsExceptionWhenDurationIsZero() {
        assertThrows(IllegalArgumentException.class,
            () -> new Song("Title", "Artist", 0));
    }

    @Test
    void testSongThrowsExceptionWhenDurationIsNegative() {
        assertThrows(IllegalArgumentException.class,
            () -> new Song("Title", "Artist", -100));
    }

    @Test
    void testSongEqualityBasedOnTitleAndArtist() {
        Song song1 = new Song("Imagine", "John-Lennon", 183);
        Song song2 = new Song("Imagine", "John-Lennon", 200);

        assertEquals(song1, song2);
    }

    @Test
    void testSongInequalityWhenTitleDiffers() {
        Song song1 = new Song("Imagine", "John-Lennon", 183);
        Song song2 = new Song("Yesterday", "John-Lennon", 183);

        assertNotEquals(song1, song2);
    }

    @Test
    void testSongInequalityWhenArtistDiffers() {
        Song song1 = new Song("Imagine", "John-Lennon", 183);
        Song song2 = new Song("Imagine", "The-Beatles", 183);

        assertNotEquals(song1, song2);
    }

    @Test
    void testSongHashCodeConsistency() {
        Song song1 = new Song("Imagine", "John-Lennon", 183);
        Song song2 = new Song("Imagine", "John-Lennon", 200);

        assertEquals(song1.hashCode(), song2.hashCode());
    }

    @Test
    void testSongEqualityWithItself() {
        Song song = new Song("Imagine", "John-Lennon", 183);

        assertEquals(song, song);
    }

    @Test
    void testSongInequalityWithNull() {
        Song song = new Song("Imagine", "John-Lennon", 183);

        assertNotEquals(null, song);
    }

    @Test
    void testSongInequalityWithDifferentType() {
        Song song = new Song("Imagine", "John-Lennon", 183);

        assertNotEquals(song, "Not a song");
    }
}

