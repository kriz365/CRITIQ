package com.critiq.service;

import com.critiq.dao.UserDao;

import java.sql.SQLException;
import java.util.List;

public class MatchingService {
    private final UserDao userDao = new UserDao();

    public void updateTasteProfile(int userId, List<String> tags) throws SQLException {
        for (String tag : tags) {
            userDao.incrementUserTagScore(userId, tag);
        }
        userDao.rebuildMatchesForUser(userId);
    }
}
