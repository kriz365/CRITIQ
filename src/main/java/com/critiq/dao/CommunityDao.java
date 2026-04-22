package com.critiq.dao;

import com.critiq.model.Community;
import com.critiq.model.CommunityPost;
import com.critiq.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CommunityDao {
    public List<Community> getAllCommunitiesForUser(int userId) throws SQLException {
        String sql = "SELECT c.*, u.username AS creator_name, "
                + "CASE WHEN cm.user_id IS NULL THEN 0 ELSE 1 END AS is_joined "
                + "FROM communities c "
                + "JOIN users u ON u.user_id = c.created_by "
                + "LEFT JOIN community_members cm ON cm.community_id = c.community_id AND cm.user_id = ? "
                + "ORDER BY c.created_at DESC";
        List<Community> communities = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Community community = new Community();
                    community.setCommunityId(resultSet.getInt("community_id"));
                    community.setCreatedBy(resultSet.getInt("created_by"));
                    community.setName(resultSet.getString("name"));
                    community.setDescription(resultSet.getString("description"));
                    community.setCreatorName(resultSet.getString("creator_name"));
                    community.setCreatedAt(resultSet.getTimestamp("created_at"));
                    community.setJoined(resultSet.getInt("is_joined") == 1);
                    communities.add(community);
                }
            }
        }
        return communities;
    }

    public void createCommunity(int userId, String name, String description) throws SQLException {
        String sql = "INSERT INTO communities (name, description, created_by, created_at) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, new String[]{"community_id"})) {
            statement.setString(1, name);
            statement.setString(2, description);
            statement.setInt(3, userId);
            statement.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    joinCommunity(generatedKeys.getInt(1), userId);
                }
            }
        }
    }

    public void joinCommunity(int communityId, int userId) throws SQLException {
        String mergeSql = "MERGE INTO community_members cm "
                + "USING (SELECT ? AS community_id, ? AS user_id FROM dual) src "
                + "ON (cm.community_id = src.community_id AND cm.user_id = src.user_id) "
                + "WHEN NOT MATCHED THEN INSERT (community_id, user_id, joined_at) VALUES (src.community_id, src.user_id, ?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(mergeSql)) {
            statement.setInt(1, communityId);
            statement.setInt(2, userId);
            statement.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            statement.executeUpdate();
        }
    }

    public void addCommunityPost(int communityId, int userId, String content) throws SQLException {
        String sql = "INSERT INTO community_posts (community_id, user_id, content, created_at) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, communityId);
            statement.setInt(2, userId);
            statement.setString(3, content);
            statement.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            statement.executeUpdate();
        }
    }

    public List<CommunityPost> getRecentCommunityPosts() throws SQLException {
        String sql = "SELECT cp.*, c.name AS community_name, u.username "
                + "FROM community_posts cp "
                + "JOIN communities c ON c.community_id = cp.community_id "
                + "JOIN users u ON u.user_id = cp.user_id "
                + "ORDER BY cp.created_at DESC FETCH FIRST 15 ROWS ONLY";
        List<CommunityPost> posts = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                CommunityPost post = new CommunityPost();
                post.setCommunityPostId(resultSet.getInt("community_post_id"));
                post.setCommunityId(resultSet.getInt("community_id"));
                post.setUserId(resultSet.getInt("user_id"));
                post.setUsername(resultSet.getString("username"));
                post.setCommunityName(resultSet.getString("community_name"));
                post.setContent(resultSet.getString("content"));
                post.setCreatedAt(resultSet.getTimestamp("created_at"));
                posts.add(post);
            }
        }
        return posts;
    }
}
