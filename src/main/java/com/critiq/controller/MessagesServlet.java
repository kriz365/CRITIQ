package com.critiq.controller;

import com.critiq.dao.MessageDao;
import com.critiq.dao.UserDao;
import com.critiq.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/messages")
public class MessagesServlet extends HttpServlet {
    private final MessageDao messageDao = new MessageDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        try {
            List<User> availableUsers = userDao.getAllUsersExcept(currentUser.getUserId());
            request.setAttribute("availableUsers", availableUsers);
            request.setAttribute("partners", messageDao.getConversationPartners(currentUser.getUserId()));

            String partnerIdParam = request.getParameter("partnerId");
            if (partnerIdParam != null && !partnerIdParam.isBlank()) {
                int partnerId = Integer.parseInt(partnerIdParam);
                request.setAttribute("selectedPartner", userDao.findById(partnerId));
                request.setAttribute("messages", messageDao.getConversation(currentUser.getUserId(), partnerId));
            }
            request.getRequestDispatcher("/WEB-INF/views/messages.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Unable to load messages.", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        String receiverIdParam = request.getParameter("receiverId");
        String messageText = request.getParameter("messageText");
        if (receiverIdParam == null || receiverIdParam.isBlank() || messageText == null || messageText.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/messages");
            return;
        }

        try {
            int receiverId = Integer.parseInt(receiverIdParam);
            messageDao.sendMessage(currentUser.getUserId(), receiverId, messageText);
            response.sendRedirect(request.getContextPath() + "/messages?partnerId=" + receiverId);
        } catch (SQLException exception) {
            throw new ServletException("Unable to send message.", exception);
        }
    }
}
