<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CRITIQ | Create Post</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jspf" />
<main class="center-page">
    <section class="form-card wide">
        <h1>Create a review post</h1>
        <p>Tag your taste clearly so CRITIQ can surface better matches.</p>
        <c:if test="${not empty error}">
            <div class="alert">${error}</div>
        </c:if>
        <form method="post" action="${pageContext.request.contextPath}/posts/create" class="form-grid two-column">
            <label>Media type
                <select name="mediaType" required>
                    <option value="">Select one</option>
                    <option value="Movie">Movie</option>
                    <option value="Book">Book</option>
                    <option value="Song">Song</option>
                    <option value="Anime">Anime</option>
                </select>
            </label>
            <label>Genre
                <input type="text" name="genre" required>
            </label>
            <label>Media name
                <input type="text" name="mediaTitle" required>
            </label>
            <label>Creator
                <input type="text" name="creatorName" placeholder="Author, artist, director, studio">
            </label>
            <label>Rating out of 5
                <input type="number" name="rating" min="1" max="5" required>
            </label>
            <label>Hashtags / tags
                <input type="text" name="tags" placeholder="#fantasy #dark_academia">
            </label>
            <label class="full-width">Review
                <textarea name="reviewText" rows="6" required placeholder="What did you think and who would enjoy it?"></textarea>
            </label>
            <button class="button primary full-width" type="submit">Publish Post</button>
        </form>
    </section>
</main>
</body>
</html>
