<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CRITIQ | Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jspf" />
<main class="center-page">
    <section class="form-card">
        <h1>Welcome back</h1>
        <p>Log in to view your feed, matches, communities, and messages.</p>
        <c:if test="${not empty error}">
            <div class="alert">${error}</div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/login" class="form-grid">
            <label>Email
                <input type="email" name="email" required>
            </label>
            <label>Password
                <input type="password" name="password" required>
            </label>
            <button class="button primary" type="submit">Log In</button>
        </form>
    </section>
</main>
</body>
</html>
