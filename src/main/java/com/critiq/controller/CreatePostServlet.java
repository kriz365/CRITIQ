package com.critiq.controller;

import com.critiq.dao.PostDao;
import com.critiq.model.Post;
import com.critiq.model.User;
import com.critiq.service.MatchingService;
import com.critiq.util.TagUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/posts/create")
public class CreatePostServlet extends HttpServlet {
    private final PostDao postDao = new PostDao();
    private final MatchingService matchingService = new MatchingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/create-post.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User currentUser = (User) request.getSession().getAttribute("currentUser");
        String mediaType = request.getParameter("mediaType");
        String genre = request.getParameter("genre");
        String mediaTitle = request.getParameter("mediaTitle");
        String creatorName = request.getParameter("creatorName");
        String ratingValue = request.getParameter("rating");
        String reviewText = request.getParameter("reviewText");
        String rawTags = request.getParameter("tags");

        if (mediaType == null || mediaType.isBlank() || genre == null || genre.isBlank()
                || mediaTitle == null || mediaTitle.isBlank() || ratingValue == null || reviewText == null
                || reviewText.isBlank()) {
            request.setAttribute("error", "Please complete all required post fields.");
            request.getRequestDispatcher("/WEB-INF/views/create-post.jsp").forward(request, response);
            return;
        }

        try {
            int rating = Integer.parseInt(ratingValue);
            List<String> tags = TagUtil.extractTags(rawTags, genre);

            Post post = new Post();
            post.setUserId(currentUser.getUserId());
            post.setMediaType(mediaType);
            post.setGenre(genre);
            post.setMediaTitle(mediaTitle);
            post.setCreatorName(creatorName);
            post.setRating(rating);
            post.setReviewText(reviewText);
            post.setTags(tags);
            postDao.createPost(post);

            matchingService.updateTasteProfile(currentUser.getUserId(), tags);
            response.sendRedirect(request.getContextPath() + "/feed");
        } catch (NumberFormatException exception) {
            request.setAttribute("error", "Rating must be a whole number between 1 and 5.");
            request.getRequestDispatcher("/WEB-INF/views/create-post.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Unable to create post.", exception);
        }
    }
}
