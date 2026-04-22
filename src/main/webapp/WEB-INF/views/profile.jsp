<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CRITIQ | Profile</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jspf" />
<main class="dashboard">
    <section class="sidebar card">
        <h1>@${profileUser.username}</h1>
        <p>${profileUser.bio}</p>
        <p><strong>Favorite genres:</strong> ${profileUser.favoriteGenres}</p>
    </section>
    <section class="content profile-grid">
        <article class="card">
            <h3>Taste matches</h3>
            <c:forEach var="match" items="${matches}">
                <div class="match-row">
                    <span>@${match.username}</span>
                    <span>${match.matchScore} pts</span>
                </div>
            </c:forEach>
        </article>
        <article class="card">
            <h3>Your posts</h3>
            <c:forEach var="post" items="${posts}">
                <div class="mini-post">
                    <strong>${post.mediaTitle}</strong>
                    <span>${post.mediaType} | ${post.rating}/5</span>
                    <p>${post.reviewText}</p>
                </div>
            </c:forEach>
        </article>
    </section>
</main>
</body>
</html>
