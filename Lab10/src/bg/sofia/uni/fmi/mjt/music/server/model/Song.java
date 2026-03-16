package bg.sofia.uni.fmi.mjt.music.server.model;

import java.util.Objects;

public record Song(String title, String artist, int duration) {

    public Song {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Song title cannot be null or blank");
        }
        if (artist == null || artist.isBlank()) {
            throw new IllegalArgumentException("Artist name cannot be null or blank");
        }
        if (duration <= 0) {
            throw new IllegalArgumentException("Duration must be a positive integer");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Song song = (Song) o;
        return Objects.equals(title, song.title) && Objects.equals(artist, song.artist);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, artist);
    }
}

