package assignment2.playlist;

import java.util.Objects;

/**
 * Domain model representing a music track in the playlist.
 */
public final class Song {
    private final String id;
    private final String title;
    private final String artist;
    private final int durationSeconds;

    public Song(String id, String title, String artist, int durationSeconds) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Song ID must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Song title must not be blank");
        }
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Song duration must be positive");
        }
        this.id = id;
        this.title = title;
        this.artist = Objects.requireNonNullElse(artist, "Unknown Artist");
        this.durationSeconds = durationSeconds;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Song)) return false;
        Song song = (Song) o;
        return id.equals(song.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%d:%02d)", artist, title, durationSeconds / 60, durationSeconds % 60);
    }
}
