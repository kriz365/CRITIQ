package com.critiq.controller;

import com.critiq.dao.PostDao;
import com.critiq.dao.UserDao;
import com.critiq.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/feed")
public class FeedServlet extends HttpServlet {
    private final PostDao postDao = new PostDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        try {
            request.setAttribute("posts", postDao.getAllPosts());
            request.setAttribute("matches", userDao.getTopMatches(currentUser.getUserId()));
            request.getRequestDispatcher("/WEB-INF/views/feed.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Unable to load feed.", exception);
        }
    }
}
