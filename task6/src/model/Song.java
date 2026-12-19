package model;

import java.util.Objects;

public class Song {
    private Integer songId;
    private String songTitle;
    private String artistName;
    private int duration;

    public Song() {
    }

    public Song(Integer songId, String songTitle, String artistName, int duration) {
        this.songId = songId;
        this.songTitle = songTitle;
        this.artistName = artistName;
        this.duration = duration;
    }

    public Integer getSongId() {
        return songId;
    }

    public void setSongId(Integer songId) {
        this.songId = songId;
    }

    public String getSongTitle() {
        return songTitle;
    }

    public void setSongTitle(String songTitle) {
        this.songTitle = songTitle;
    }

    public String getArtistName() {
        return artistName;
    }

    public void setArtistName(String artistName) {
        this.artistName = artistName;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    @Override
    public String toString() {
        if (songId == null) {
            return "\u2014 No Song \u2014";
        }
        return songTitle + " - " + artistName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Song other)) return false;
        return Objects.equals(this.songId, other.songId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(songId);
    }
}
