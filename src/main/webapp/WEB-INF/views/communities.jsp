<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CRITIQ | Communities</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jspf" />
<main class="dashboard">
    <section class="sidebar card">
        <h3>Create community</h3>
        <form method="post" action="${pageContext.request.contextPath}/communities" class="form-grid">
            <input type="hidden" name="action" value="create">
            <label>Name
                <input type="text" name="name" required>
            </label>
            <label>Description
                <textarea name="description" rows="4" required></textarea>
            </label>
            <button class="button primary" type="submit">Create</button>
        </form>
    </section>
    <section class="content">
        <div class="page-title">
            <h1>Communities</h1>
            <p>Find small spaces around shared aesthetics and fandoms.</p>
        </div>
        <div class="community-grid">
            <c:forEach var="community" items="${communities}">
                <article class="card">
                    <h3>${community.name}</h3>
                    <p>${community.description}</p>
                    <p class="muted">Created by @${community.creatorName}</p>
                    <c:if test="${not community.joined}">
                        <form method="post" action="${pageContext.request.contextPath}/communities">
                            <input type="hidden" name="action" value="join">
                            <input type="hidden" name="communityId" value="${community.communityId}">
                            <button class="button secondary" type="submit">Join</button>
                        </form>
                    </c:if>
                    <c:if test="${community.joined}">
                        <form method="post" action="${pageContext.request.contextPath}/communities" class="form-grid">
                            <input type="hidden" name="action" value="post">
                            <input type="hidden" name="communityId" value="${community.communityId}">
                            <textarea name="content" rows="3" required placeholder="Share a thought with this community"></textarea>
                            <button class="button primary" type="submit">Post</button>
                        </form>
                    </c:if>
                </article>
            </c:forEach>
        </div>
        <section class="card">
            <h3>Recent community discussion</h3>
            <c:forEach var="post" items="${communityPosts}">
                <div class="mini-post">
                    <strong>${post.communityName}</strong>
                    <span>@${post.username}</span>
                    <p>${post.content}</p>
                </div>
            </c:forEach>
        </section>
    </section>
</main>
</body>
</html>
