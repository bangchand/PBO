package dao;

import model.Post;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PostDAO {

    private static final String BASE_SELECT_SQL =
            "SELECT p.Post_id, p.User_id, u.Username, p.Song_id, s.Song_title, p.Post_type, p.Caption, " +
            "       CASE p.Post_type " +
            "           WHEN 'text'  THEN COALESCE(tp.Text_content, '') " +
            "           WHEN 'image' THEN COALESCE(ip.Image_url, '') " +
            "           WHEN 'story' THEN COALESCE(sp.Media_url, '') " +
            "           ELSE COALESCE(tp.Text_content, ip.Image_url, sp.Media_url, '') " +
            "       END AS content, " +
            "       p.Creation_timestamp, " +
            "       COALESCE(lk.like_count, 0) AS like_count, " +
            "       COALESCE(cm.comment_count, 0) AS comment_count " +
            "FROM post p " +
            "LEFT JOIN `user` u ON p.User_id = u.User_id " +
            "LEFT JOIN song s ON p.Song_id = s.Song_id " +
            "LEFT JOIN text_post tp ON p.Post_id = tp.Post_id " +
            "LEFT JOIN image_post ip ON p.Post_id = ip.Post_id " +
            "LEFT JOIN story_post sp ON p.Post_id = sp.Post_id " +
            "LEFT JOIN (SELECT Post_id, COUNT(*) AS like_count FROM like_activity WHERE Post_id IS NOT NULL GROUP BY Post_id) lk ON p.Post_id = lk.Post_id " +
            "LEFT JOIN (SELECT Post_id, COUNT(*) AS comment_count FROM comment_activity WHERE Post_id IS NOT NULL GROUP BY Post_id) cm ON p.Post_id = cm.Post_id ";

    public List<Post> findAll() throws SQLException {
        return search("", "all");
    }

    public List<Post> search(String keyword, String typeFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT_SQL);
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (typeFilter != null && !typeFilter.isBlank() && !"all".equalsIgnoreCase(typeFilter.trim())) {
            conditions.add("p.Post_type = ?");
            params.add(typeFilter.trim().toLowerCase());
        }

        if (keyword != null && !keyword.isBlank()) {
            String pattern = "%" + keyword.trim() + "%";
            conditions.add("(p.Caption LIKE ? OR u.Username LIKE ? OR " +
                    "COALESCE(tp.Text_content, '') LIKE ? OR " +
                    "COALESCE(ip.Image_url, '') LIKE ? OR " +
                    "COALESCE(sp.Media_url, '') LIKE ?)");
            for (int i = 0; i < 5; i++) {
                params.add(pattern);
            }
        }

        if (!conditions.isEmpty()) {
            sql.append("WHERE ").append(String.join(" AND ", conditions)).append(" ");
        }
        sql.append("ORDER BY p.Post_id DESC");

        List<Post> posts = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    posts.add(mapPost(rs));
                }
            }
        }
        return posts;
    }

    public int insertPost(Post post) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int nextId;
                try (PreparedStatement psNextId = conn.prepareStatement(
                        "SELECT COALESCE(MAX(Post_id), 0) + 1 FROM post FOR UPDATE");
                     ResultSet rs = psNextId.executeQuery()) {
                    rs.next();
                    nextId = rs.getInt(1);
                }

                String insertPostSql =
                        "INSERT INTO post (Post_id, User_id, Song_id, Post_type, Caption, Creation_timestamp) " +
                        "VALUES (?, ?, ?, ?, ?, NOW())";
                try (PreparedStatement ps = conn.prepareStatement(insertPostSql)) {
                    ps.setInt(1, nextId);
                    ps.setInt(2, post.getUserId());
                    if (post.getSongId() == null) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, post.getSongId());
                    }
                    ps.setString(4, normalizeType(post.getPostType()));
                    ps.setString(5, post.getCaption());
                    ps.executeUpdate();
                }

                insertSubtype(conn, nextId, post.getPostType(), post.getContent(), null);

                conn.commit();
                post.setPostId(nextId);
                return nextId;
            } catch (SQLException ex) {
                rollbackQuietly(conn, ex);
                throw ex;
            } finally {
                restoreAutoCommit(conn);
            }
        }
    }

    public void updatePost(Post post) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Timestamp existingExpiration = fetchStoryExpiration(conn, post.getPostId());

                String updateSql =
                        "UPDATE post SET User_id = ?, Song_id = ?, Post_type = ?, Caption = ? WHERE Post_id = ?";
                int updated;
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, post.getUserId());
                    if (post.getSongId() == null) {
                        ps.setNull(2, Types.INTEGER);
                    } else {
                        ps.setInt(2, post.getSongId());
                    }
                    ps.setString(3, normalizeType(post.getPostType()));
                    ps.setString(4, post.getCaption());
                    ps.setInt(5, post.getPostId());
                    updated = ps.executeUpdate();
                }

                if (updated == 0) {
                    throw new SQLException("Post not found: ID " + post.getPostId());
                }

                deleteByPostId(conn, "DELETE FROM text_post WHERE Post_id = ?", post.getPostId());
                deleteByPostId(conn, "DELETE FROM image_post WHERE Post_id = ?", post.getPostId());
                deleteByPostId(conn, "DELETE FROM story_post WHERE Post_id = ?", post.getPostId());

                insertSubtype(conn, post.getPostId(), post.getPostType(), post.getContent(), existingExpiration);

                conn.commit();
            } catch (SQLException ex) {
                rollbackQuietly(conn, ex);
                throw ex;
            } finally {
                restoreAutoCommit(conn);
            }
        }
    }

    public boolean deletePost(int postId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Unlink child comments referencing comments on this post to satisfy Fk_comm_parent
                String unlinkSql =
                        "UPDATE comment_activity c " +
                        "JOIN comment_activity parent ON c.Parent_comment_id = parent.Comment_id " +
                        "SET c.Parent_comment_id = NULL " +
                        "WHERE parent.Post_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(unlinkSql)) {
                    ps.setInt(1, postId);
                    ps.executeUpdate();
                }

                String[] childDeletes = {
                        "DELETE FROM comment_activity WHERE Post_id = ?",
                        "DELETE FROM like_activity WHERE Post_id = ?",
                        "DELETE FROM repost_activity WHERE Post_id = ?",
                        "DELETE FROM tag_activity WHERE Post_id = ?",
                        "DELETE FROM highlight_post WHERE Post_id = ?",
                        "DELETE FROM text_post WHERE Post_id = ?",
                        "DELETE FROM image_post WHERE Post_id = ?",
                        "DELETE FROM story_post WHERE Post_id = ?"
                };
                for (String sql : childDeletes) {
                    deleteByPostId(conn, sql, postId);
                }

                int deleted;
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM post WHERE Post_id = ?")) {
                    ps.setInt(1, postId);
                    deleted = ps.executeUpdate();
                }

                if (deleted == 0) {
                    conn.rollback();
                    return false;
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                rollbackQuietly(conn, ex);
                throw ex;
            } finally {
                restoreAutoCommit(conn);
            }
        }
    }

    private void insertSubtype(Connection conn, int postId, String postType, String content,
                               Timestamp existingExpiration) throws SQLException {
        String type = normalizeType(postType);
        switch (type) {
            case "text" -> {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO text_post (Post_id, Text_content) VALUES (?, ?)")) {
                    ps.setInt(1, postId);
                    ps.setString(2, content);
                    ps.executeUpdate();
                }
            }
            case "image" -> {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO image_post (Post_id, Image_url) VALUES (?, ?)")) {
                    ps.setInt(1, postId);
                    ps.setString(2, content);
                    ps.executeUpdate();
                }
            }
            case "story" -> {
                if (existingExpiration != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO story_post (Post_id, Media_url, Expiration_timestamp) VALUES (?, ?, ?)")) {
                        ps.setInt(1, postId);
                        ps.setString(2, content);
                        ps.setTimestamp(3, existingExpiration);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO story_post (Post_id, Media_url, Expiration_timestamp) " +
                            "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 24 HOUR))")) {
                        ps.setInt(1, postId);
                        ps.setString(2, content);
                        ps.executeUpdate();
                    }
                }
            }
            default -> throw new SQLException("Unsupported post type: " + postType);
        }
    }

    private Timestamp fetchStoryExpiration(Connection conn, int postId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT Expiration_timestamp FROM story_post WHERE Post_id = ?")) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getTimestamp("Expiration_timestamp");
                }
            }
        }
        return null;
    }

    private void deleteByPostId(Connection conn, String sql, int postId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.executeUpdate();
        }
    }

    private String normalizeType(String postType) {
        return postType == null ? "" : postType.trim().toLowerCase();
    }

    private Post mapPost(ResultSet rs) throws SQLException {
        int rawSongId = rs.getInt("Song_id");
        Integer songId = rs.wasNull() ? null : rawSongId;

        return new Post(
                rs.getInt("Post_id"),
                rs.getInt("User_id"),
                rs.getString("Username"),
                songId,
                rs.getString("Song_title"),
                rs.getString("Post_type"),
                rs.getString("Caption"),
                rs.getString("content"),
                rs.getTimestamp("Creation_timestamp"),
                rs.getInt("like_count"),
                rs.getInt("comment_count")
        );
    }

    private void rollbackQuietly(Connection conn, SQLException primary) {
        try {
            conn.rollback();
        } catch (SQLException rollbackEx) {
            primary.addSuppressed(rollbackEx);
        }
    }

    private void restoreAutoCommit(Connection conn) {
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignored) {
            // Connection will be closed by try-with-resources
        }
    }
}
