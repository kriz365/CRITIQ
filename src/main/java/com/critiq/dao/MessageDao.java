package com.critiq.dao;

import com.critiq.model.Message;
import com.critiq.model.User;
import com.critiq.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MessageDao {
    public List<User> getConversationPartners(int userId) throws SQLException {
        String sql = "SELECT DISTINCT u.* FROM users u "
                + "JOIN messages m ON (u.user_id = m.sender_id OR u.user_id = m.receiver_id) "
                + "WHERE ? IN (m.sender_id, m.receiver_id) AND u.user_id <> ? ORDER BY u.username";
        List<User> users = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    User user = new User();
                    user.setUserId(resultSet.getInt("user_id"));
                    user.setUsername(resultSet.getString("username"));
                    user.setEmail(resultSet.getString("email"));
                    users.add(user);
                }
            }
        }
        return users;
    }

    public List<Message> getConversation(int userId, int otherUserId) throws SQLException {
        String sql = "SELECT m.*, sender.username AS sender_name, receiver.username AS receiver_name "
                + "FROM messages m "
                + "JOIN users sender ON sender.user_id = m.sender_id "
                + "JOIN users receiver ON receiver.user_id = m.receiver_id "
                + "WHERE (m.sender_id = ? AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = ?) "
                + "ORDER BY m.sent_at";
        List<Message> messages = new ArrayList<>();
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, otherUserId);
            statement.setInt(3, otherUserId);
            statement.setInt(4, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Message message = new Message();
                    message.setMessageId(resultSet.getInt("message_id"));
                    message.setSenderId(resultSet.getInt("sender_id"));
                    message.setReceiverId(resultSet.getInt("receiver_id"));
                    message.setSenderName(resultSet.getString("sender_name"));
                    message.setReceiverName(resultSet.getString("receiver_name"));
                    message.setMessageText(resultSet.getString("message_text"));
                    message.setSentAt(resultSet.getTimestamp("sent_at"));
                    messages.add(message);
                }
            }
        }
        return messages;
    }

    public void sendMessage(int senderId, int receiverId, String messageText) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, receiver_id, message_text, sent_at) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, senderId);
            statement.setInt(2, receiverId);
            statement.setString(3, messageText);
            statement.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            statement.executeUpdate();
        }
    }
}
