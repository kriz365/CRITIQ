<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CRITIQ | Welcome</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jspf" />
<main class="hero">
    <section class="hero-card">
        <p class="eyebrow">Your entertainment DNA, all in one place</p>
        <h1>Track reviews across movies, books, music, and anime.</h1>
        <p>
            CRITIQ is a taste-based social review platform where your posts, tags, and genres help you
            discover people who vibe with the same stories, soundtracks, and scenes.
        </p>
        <div class="hero-actions">
            <a class="button primary" href="${pageContext.request.contextPath}/signup">Create Account</a>
            <a class="button secondary" href="${pageContext.request.contextPath}/login">Log In</a>
        </div>
    </section>
    <section class="feature-grid">
        <article class="card">
            <h3>Cross-media posts</h3>
            <p>Review books, anime, movies, and songs in one clean feed.</p>
        </article>
        <article class="card">
            <h3>Taste matching</h3>
            <p>Use genres and hashtags to automatically surface people with similar interests.</p>
        </article>
        <article class="card">
            <h3>Communities + chats</h3>
            <p>Join niche spaces and keep the discussion going with private messages.</p>
        </article>
    </section>
</main>
</body>
</html>
