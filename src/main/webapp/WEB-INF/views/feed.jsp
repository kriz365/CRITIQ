<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CRITIQ | Feed</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jspf" />
<main class="dashboard">
    <section class="sidebar card">
        <h3>Your dashboard</h3>
        <p><strong>${sessionScope.currentUser.username}</strong></p>
        <p>${sessionScope.currentUser.favoriteGenres}</p>
        <a class="button primary full-width" href="${pageContext.request.contextPath}/posts/create">Create a review</a>
        <h4>Top matches</h4>
        <c:forEach var="match" items="${matches}">
            <div class="match-row">
                <span>@${match.username}</span>
                <span>${match.matchScore} pts</span>
            </div>
        </c:forEach>
    </section>

    <section class="content">
        <div class="page-title">
            <h1>Home Feed</h1>
            <p>See what your community is watching, reading, listening to, and binging.</p>
        </div>
        <c:choose>
            <c:when test="${empty posts}">
                <div class="card empty-state">
                    <h3>No posts yet</h3>
                    <p>Be the first to post a review and start shaping the CRITIQ feed.</p>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="post" items="${posts}">
                    <article class="card post-card">
                        <div class="post-meta">
                            <span class="pill">@${post.username}</span>
                            <span class="pill dark">${post.mediaType}</span>
                            <span class="pill">${post.genre}</span>
                            <span class="rating">${post.rating}/5</span>
                        </div>
                        <h2>${post.mediaTitle}</h2>
                        <p class="muted">Creator: ${post.creatorName}</p>
                        <p>${post.reviewText}</p>
                        <div class="tags">
                            <c:forEach var="tag" items="${post.tags}">
                                <span class="tag">#${tag}</span>
                            </c:forEach>
                        </div>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
