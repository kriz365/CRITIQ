<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CRITIQ | Sign Up</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jspf" />
<main class="center-page">
    <section class="form-card wide">
        <h1>Create your CRITIQ account</h1>
        <p>Build your profile, log your favorites, and meet people with matching taste.</p>
        <c:if test="${not empty error}">
            <div class="alert">${error}</div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/signup" class="form-grid two-column">
            <label>Username
                <input type="text" name="username" required>
            </label>
            <label>Email
                <input type="email" name="email" required>
            </label>
            <label>Password
                <input type="password" name="password" required>
            </label>
            <label>Favorite genres
                <input type="text" name="favoriteGenres" placeholder="Fantasy, thriller, indie pop">
            </label>
            <label class="full-width">Bio
                <textarea name="bio" rows="4" placeholder="Tell people what kind of stories or music define your taste."></textarea>
            </label>
            <button class="button primary full-width" type="submit">Sign Up</button>
        </form>
    </section>
</main>
</body>
</html>
