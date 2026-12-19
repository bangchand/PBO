package dao;

import model.Post;
import model.Song;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PostDAOTest {

    public static void main(String[] args) throws Exception {
        UserDAO userDAO = new UserDAO();
        SongDAO songDAO = new SongDAO();
        PostDAO postDAO = new PostDAO();

        int initialCount = -1;
        Integer createdId = null;

        try {
            // Test 1: Connection to instabase_db
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT DATABASE()");
                 ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "SELECT DATABASE() should return a row");
                String dbName = rs.getString(1);
                assertTrue("instabase_db".equals(dbName), "Expected database instabase_db, got " + dbName);
                pass("Test 1 (Connection): Connected to " + dbName);
            }

            // Test 2: Read UserDAO, SongDAO, PostDAO (ResultSet mapping)
            List<User> users = userDAO.findAll();
            List<Song> songs = songDAO.findAll();
            List<Post> posts = postDAO.findAll();
            initialCount = posts.size();
            assertTrue(!users.isEmpty(), "Users list should not be empty");
            assertTrue(!songs.isEmpty(), "Songs list should not be empty");
            assertTrue(initialCount > 0, "Posts list should not be empty");
            pass("Test 2 (Read/ResultSet): users=" + users.size() + ", songs=" + songs.size() + ", posts=" + initialCount);

            // Test 3: Transactional CREATE (text post -> post + text_post)
            Post newPost = new Post();
            newPost.setUserId(users.get(0).getUserId());
            newPost.setSongId(songs.get(0).getSongId());
            newPost.setPostType("text");
            newPost.setCaption("DAO Test Caption");
            newPost.setContent("DAO Test Text Content");

            createdId = postDAO.insertPost(newPost);
            final int createdIdVal = createdId;
            assertTrue(createdIdVal > 0, "Created post ID should be > 0");
            assertTrue(countRows("text_post", createdIdVal) == 1, "text_post row should exist for Post #" + createdIdVal);
            List<Post> found = postDAO.search("DAO Test Caption", "text");
            assertTrue(found.stream().anyMatch(p -> p.getPostId() == createdIdVal && "DAO Test Text Content".equals(p.getContent())),
                    "Inserted post should be found via search()");
            pass("Test 3 (Transactional Create): Inserted Post #" + createdIdVal + " into post + text_post");

            // Test 4: Transactional UPDATE (switch subtype text -> image)
            newPost.setPostType("image");
            newPost.setSongId(null);
            newPost.setCaption("DAO Test Updated Image");
            newPost.setContent("https://instabase.example/images/dao_test.jpg");
            postDAO.updatePost(newPost);

            assertTrue(countRows("text_post", createdId) == 0, "Old text_post row should be removed");
            assertTrue(countRows("image_post", createdId) == 1, "New image_post row should exist");
            List<Post> updatedSearch = postDAO.search("DAO Test Updated Image", "image");
            final int idCheck = createdId;
            assertTrue(updatedSearch.stream().anyMatch(p ->
                            p.getPostId() == idCheck
                                    && p.getSongId() == null
                                    && "https://instabase.example/images/dao_test.jpg".equals(p.getContent())),
                    "Updated image post should match new subtype, null song, and URL");
            pass("Test 4 (Transactional Update + subtype switch): Post #" + createdId + " switched text -> image");

            // Test 5: Transaction ROLLBACK tests
            int countBeforeRollback = countTotalPosts();

            // 5a: Invalid userId (FK violation)
            boolean fkFailed = false;
            Post invalidUserPost = new Post();
            invalidUserPost.setUserId(-999);
            invalidUserPost.setPostType("text");
            invalidUserPost.setCaption("Should Fail FK");
            invalidUserPost.setContent("Should rollback");
            try {
                postDAO.insertPost(invalidUserPost);
            } catch (SQLException expected) {
                fkFailed = true;
            }
            assertTrue(fkFailed, "Invalid userId should throw SQLException");
            assertTrue(countTotalPosts() == countBeforeRollback, "Post count must remain unchanged after FK failure");

            // 5b: Invalid postType (fails AFTER inserting into post -> verifies real rollback)
            boolean typeFailed = false;
            Post invalidTypePost = new Post();
            invalidTypePost.setUserId(users.get(0).getUserId());
            invalidTypePost.setPostType("invalid_type");
            invalidTypePost.setCaption("Should Rollback Post Insert");
            invalidTypePost.setContent("Invalid subtype");
            try {
                postDAO.insertPost(invalidTypePost);
            } catch (SQLException expected) {
                typeFailed = true;
            }
            assertTrue(typeFailed, "Invalid postType should throw SQLException");
            assertTrue(countTotalPosts() == countBeforeRollback, "Post count must remain unchanged after post-insert rollback");
            pass("Test 5 (Transaction Rollback): Both FK failure and post-insert invalid_type rolled back cleanly (count=" + countBeforeRollback + ")");

            // Test 6: Transactional DELETE
            boolean deleted = postDAO.deletePost(createdId);
            assertTrue(deleted, "deletePost should return true for existing test post");
            assertTrue(countRows("image_post", createdId) == 0, "image_post row should be deleted");
            assertTrue(countRows("post", createdId) == 0, "post row should be deleted");
            createdId = null;

            int finalCount = countTotalPosts();
            assertTrue(finalCount == initialCount, "Final post count (" + finalCount + ") should equal initial count (" + initialCount + ")");
            pass("Test 6 (Transactional Delete): Deleted test post; instabase_db restored to " + finalCount + " posts");

            System.out.println("\nALL 6 DAO TESTS PASSED.");
        } finally {
            if (createdId != null) {
                try {
                    postDAO.deletePost(createdId);
                } catch (SQLException cleanupEx) {
                    System.err.println("Cleanup failed for Post #" + createdId + ": " + cleanupEx.getMessage());
                }
            }
        }
    }

    private static int countRows(String tableName, int postId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + tableName + " WHERE Post_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int countTotalPosts() throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM post");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("ASSERTION FAILED: " + message);
        }
    }

    private static void pass(String message) {
        System.out.println("[PASS] " + message);
    }
}
