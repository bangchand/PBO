package dao;

import model.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {

    public List<Song> findAll() throws SQLException {
        String sql = "SELECT Song_id, Song_title, Artist_name, Duration FROM song ORDER BY Song_id";
        List<Song> songs = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                songs.add(new Song(
                        rs.getInt("Song_id"),
                        rs.getString("Song_title"),
                        rs.getString("Artist_name"),
                        rs.getInt("Duration")
                ));
            }
        }
        return songs;
    }
}
