package bg.sofia.uni.fmi.mjt.music.server.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public class Playlist {
    private final String name;
    private final Map<Song, Integer> songs;

    public Playlist(String name, Map<Song, Integer> songs) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Playlist name cannot be null or blank");
        }
        if (songs == null) {
            throw new IllegalArgumentException("Songs map cannot be null");
        }
        this.name = name;
        this.songs = songs;
    }

    public String getName() {
        return name;
    }

    public Map<Song, Integer> getSongs() {
        return Collections.unmodifiableMap(songs);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Playlist playlist = (Playlist) o;
        return Objects.equals(name, playlist.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}

