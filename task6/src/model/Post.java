package model;

import java.sql.Timestamp;

public class Post {
    private int postId;
    private int userId;
    private String username;
    private Integer songId;
    private String songTitle;
    private String postType;
    private String caption;
    private String content;
    private Timestamp creationTimestamp;
    private int likeCount;
    private int commentCount;

    public Post() {
    }

    public Post(int postId, int userId, String username, Integer songId, String songTitle,
                String postType, String caption, String content, Timestamp creationTimestamp,
                int likeCount, int commentCount) {
        this.postId = postId;
        this.userId = userId;
        this.username = username;
        this.songId = songId;
        this.songTitle = songTitle;
        this.postType = postType;
        this.caption = caption;
        this.content = content;
        this.creationTimestamp = creationTimestamp;
        this.likeCount = likeCount;
        this.commentCount = commentCount;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public String getPostType() {
        return postType;
    }

    public void setPostType(String postType) {
        this.postType = postType;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Timestamp getCreationTimestamp() {
        return creationTimestamp;
    }

    public void setCreationTimestamp(Timestamp creationTimestamp) {
        this.creationTimestamp = creationTimestamp;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public int getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(int commentCount) {
        this.commentCount = commentCount;
    }
}
