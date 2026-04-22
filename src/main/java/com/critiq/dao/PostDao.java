package com.critiq.dao;

import com.critiq.model.Post;
import com.critiq.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostDao {
    public void createPost(Post post) throws SQLException {
        String sql = "INSERT INTO posts (user_id, media_type, genre, media_title, creator_name, rating, review_text, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, new String[]{"post_id"})) {
            statement.setInt(1, post.getUserId());
            statement.setString(2, post.getMediaType());
            statement.setString(3, post.getGenre());
            statement.setString(4, post.getMediaTitle());
            statement.setString(5, post.getCreatorName());
            statement.setInt(6, post.getRating());
            statement.setString(7, post.getReviewText());
            statement.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    post.setPostId(generatedKeys.getInt(1));
                }
            }
        }

        for (String tag : post.getTags()) {
            int tagId = ensureTag(tag);
            linkTag(post.getPostId(), tagId);
        }
    }

    public List<Post> getAllPosts() throws SQLException {
        String sql = "SELECT p.*, u.username FROM posts p JOIN users u ON u.user_id = p.user_id ORDER BY p.created_at DESC";
        List<Post> posts = new ArrayList<>();
        Map<Integer, Post> postMap = new HashMap<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Post post = mapPost(resultSet);
                posts.add(post);
                postMap.put(post.getPostId(), post);
            }
        }
        attachTags(postMap);
        return posts;
    }

    public List<Post> getPostsByUser(int userId) throws SQLException {
        String sql = "SELECT p.*, u.username FROM posts p JOIN users u ON u.user_id = p.user_id WHERE p.user_id = ? ORDER BY p.created_at DESC";
        List<Post> posts = new ArrayList<>();
        Map<Integer, Post> postMap = new HashMap<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Post post = mapPost(resultSet);
                    posts.add(post);
                    postMap.put(post.getPostId(), post);
                }
            }
        }
        attachTags(postMap);
        return posts;
    }

    private void attachTags(Map<Integer, Post> postMap) throws SQLException {
        if (postMap.isEmpty()) {
            return;
        }
        String sql = "SELECT pt.post_id, t.tag_name FROM post_tags pt JOIN tags t ON t.tag_id = pt.tag_id";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Post post = postMap.get(resultSet.getInt("post_id"));
                if (post != null) {
                    post.getTags().add(resultSet.getString("tag_name"));
                }
            }
        }
    }

    private int ensureTag(String tagName) throws SQLException {
        String selectSql = "SELECT tag_id FROM tags WHERE tag_name = ?";
        String insertSql = "INSERT INTO tags (tag_name) VALUES (?)";
        try (Connection connection = DBUtil.getConnection()) {
            try (PreparedStatement selectStatement = connection.prepareStatement(selectSql)) {
                selectStatement.setString(1, tagName);
                try (ResultSet resultSet = selectStatement.executeQuery()) {
                    if (resultSet.next()) {
                        return resultSet.getInt("tag_id");
                    }
                }
            }
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql, new String[]{"tag_id"})) {
                insertStatement.setString(1, tagName);
                insertStatement.executeUpdate();
                try (ResultSet generatedKeys = insertStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        }
        throw new SQLException("Unable to create tag: " + tagName);
    }

    private void linkTag(int postId, int tagId) throws SQLException {
        String sql = "INSERT INTO post_tags (post_id, tag_id) VALUES (?, ?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, postId);
            statement.setInt(2, tagId);
            statement.executeUpdate();
        }
    }

    private Post mapPost(ResultSet resultSet) throws SQLException {
        Post post = new Post();
        post.setPostId(resultSet.getInt("post_id"));
        post.setUserId(resultSet.getInt("user_id"));
        post.setUsername(resultSet.getString("username"));
        post.setMediaType(resultSet.getString("media_type"));
        post.setGenre(resultSet.getString("genre"));
        post.setMediaTitle(resultSet.getString("media_title"));
        post.setCreatorName(resultSet.getString("creator_name"));
        post.setRating(resultSet.getInt("rating"));
        post.setReviewText(resultSet.getString("review_text"));
        post.setCreatedAt(resultSet.getTimestamp("created_at"));
        return post;
    }
}
