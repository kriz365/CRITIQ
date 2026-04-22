package com.critiq.dao;

import com.critiq.model.User;
import com.critiq.model.UserMatch;
import com.critiq.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class UserDao {
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    public void createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, email, password_hash, bio, favorite_genres, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getBio());
            statement.setString(5, user.getFavoriteGenres());
            statement.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
            statement.executeUpdate();
        }
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapUser(resultSet) : null;
            }
        }
    }

    public User findById(int userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapUser(resultSet) : null;
            }
        }
    }

    public List<User> getAllUsersExcept(int userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id <> ? ORDER BY username";
        List<User> users = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    users.add(mapUser(resultSet));
                }
            }
        }
        return users;
    }

    public void incrementUserTagScore(int userId, String tagName) throws SQLException {
        Integer tagId = ensureTag(tagName);
        String mergeSql = "MERGE INTO user_tags ut "
                + "USING (SELECT ? AS user_id, ? AS tag_id FROM dual) src "
                + "ON (ut.user_id = src.user_id AND ut.tag_id = src.tag_id) "
                + "WHEN MATCHED THEN UPDATE SET ut.weight_score = ut.weight_score + 1 "
                + "WHEN NOT MATCHED THEN INSERT (user_id, tag_id, weight_score) VALUES (src.user_id, src.tag_id, 1)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(mergeSql)) {
            statement.setInt(1, userId);
            statement.setInt(2, tagId);
            statement.executeUpdate();
        }
    }

    public void rebuildMatchesForUser(int userId) throws SQLException {
        String deleteSql = "DELETE FROM matches WHERE user_id = ?";
        String insertSql = "INSERT INTO matches (user_id, matched_user_id, match_score) "
                + "SELECT ?, other.user_id, SUM(LEAST(base.weight_score, other.weight_score)) AS score "
                + "FROM user_tags base "
                + "JOIN user_tags other ON base.tag_id = other.tag_id "
                + "WHERE base.user_id = ? AND other.user_id <> ? "
                + "GROUP BY other.user_id";
        try (Connection connection = DBUtil.getConnection()) {
            try (PreparedStatement deleteStatement = connection.prepareStatement(deleteSql)) {
                deleteStatement.setInt(1, userId);
                deleteStatement.executeUpdate();
            }
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setInt(1, userId);
                insertStatement.setInt(2, userId);
                insertStatement.setInt(3, userId);
                insertStatement.executeUpdate();
            }
        }
    }

    public List<UserMatch> getTopMatches(int userId) throws SQLException {
        String sql = "SELECT m.matched_user_id, u.username, m.match_score "
                + "FROM matches m JOIN users u ON u.user_id = m.matched_user_id "
                + "WHERE m.user_id = ? ORDER BY m.match_score DESC, u.username FETCH FIRST 5 ROWS ONLY";
        List<UserMatch> matches = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    UserMatch match = new UserMatch();
                    match.setUserId(resultSet.getInt("matched_user_id"));
                    match.setUsername(resultSet.getString("username"));
                    match.setMatchScore(resultSet.getInt("match_score"));
                    matches.add(match);
                }
            }
        }
        return matches;
    }

    private Integer ensureTag(String tagName) throws SQLException {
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
                try (ResultSet keys = insertStatement.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        throw new SQLException("Unable to create tag: " + tagName);
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setUserId(resultSet.getInt("user_id"));
        user.setUsername(resultSet.getString("username"));
        user.setEmail(resultSet.getString("email"));
        user.setPasswordHash(resultSet.getString("password_hash"));
        user.setBio(resultSet.getString("bio"));
        user.setFavoriteGenres(resultSet.getString("favorite_genres"));
        user.setCreatedAt(resultSet.getTimestamp("created_at"));
        return user;
    }
}
