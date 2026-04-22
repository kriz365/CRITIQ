package com.critiq.controller;

import com.critiq.dao.CommunityDao;
import com.critiq.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/communities")
public class CommunitiesServlet extends HttpServlet {
    private final CommunityDao communityDao = new CommunityDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        try {
            request.setAttribute("communities", communityDao.getAllCommunitiesForUser(currentUser.getUserId()));
            request.setAttribute("communityPosts", communityDao.getRecentCommunityPosts());
            request.getRequestDispatcher("/WEB-INF/views/communities.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Unable to load communities.", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        String action = request.getParameter("action");
        try {
            if ("create".equals(action)) {
                communityDao.createCommunity(
                        currentUser.getUserId(),
                        request.getParameter("name"),
                        request.getParameter("description")
                );
            } else if ("join".equals(action)) {
                communityDao.joinCommunity(
                        Integer.parseInt(request.getParameter("communityId")),
                        currentUser.getUserId()
                );
            } else if ("post".equals(action)) {
                communityDao.addCommunityPost(
                        Integer.parseInt(request.getParameter("communityId")),
                        currentUser.getUserId(),
                        request.getParameter("content")
                );
            }
            response.sendRedirect(request.getContextPath() + "/communities");
        } catch (SQLException exception) {
            throw new ServletException("Unable to process community action.", exception);
        }
    }
}
