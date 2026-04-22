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

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();
    private final PostDao postDao = new PostDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        try {
            request.setAttribute("profileUser", userDao.findById(currentUser.getUserId()));
            request.setAttribute("posts", postDao.getPostsByUser(currentUser.getUserId()));
            request.setAttribute("matches", userDao.getTopMatches(currentUser.getUserId()));
            request.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Unable to load profile.", exception);
        }
    }
}
