package com.critiq.controller;

import com.critiq.dao.UserDao;
import com.critiq.model.User;
import com.critiq.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/signup")
public class SignupServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String favoriteGenres = request.getParameter("favoriteGenres");
        String bio = request.getParameter("bio");

        if (username == null || username.isBlank() || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            request.setAttribute("error", "Username, email, and password are required.");
            request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
            return;
        }

        try {
            if (userDao.emailExists(email)) {
                request.setAttribute("error", "An account with that email already exists.");
                request.getRequestDispatcher("/WEB-INF/views/signup.jsp").forward(request, response);
                return;
            }

            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPasswordHash(PasswordUtil.hash(password));
            user.setFavoriteGenres(favoriteGenres);
            user.setBio(bio);
            userDao.createUser(user);

            User savedUser = userDao.findByEmail(email);
            HttpSession session = request.getSession();
            session.setAttribute("currentUser", savedUser);
            response.sendRedirect(request.getContextPath() + "/feed");
        } catch (SQLException exception) {
            throw new ServletException("Unable to register user.", exception);
        }
    }
}
