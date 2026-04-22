<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>CRITIQ | Messages</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/partials/header.jspf" />
<main class="dashboard">
    <section class="sidebar card">
        <h3>Start a chat</h3>
        <c:forEach var="user" items="${availableUsers}">
            <a class="list-link" href="${pageContext.request.contextPath}/messages?partnerId=${user.userId}">@${user.username}</a>
        </c:forEach>
        <h4>Recent chats</h4>
        <c:forEach var="partner" items="${partners}">
            <a class="list-link" href="${pageContext.request.contextPath}/messages?partnerId=${partner.userId}">@${partner.username}</a>
        </c:forEach>
    </section>
    <section class="content">
        <div class="page-title">
            <h1>Direct Messages</h1>
            <c:if test="${not empty selectedPartner}">
                <p>Chatting with @${selectedPartner.username}</p>
            </c:if>
        </div>
        <div class="card chat-box">
            <c:choose>
                <c:when test="${empty selectedPartner}">
                    <p>Select a user to start messaging.</p>
                </c:when>
                <c:otherwise>
                    <div class="chat-messages">
                        <c:forEach var="message" items="${messages}">
                            <div class="message ${message.senderId == sessionScope.currentUser.userId ? 'sent' : 'received'}">
                                <strong>${message.senderName}</strong>
                                <p>${message.messageText}</p>
                            </div>
                        </c:forEach>
                    </div>
                    <form method="post" action="${pageContext.request.contextPath}/messages" class="message-form">
                        <input type="hidden" name="receiverId" value="${selectedPartner.userId}">
                        <textarea name="messageText" rows="3" required placeholder="Send a private message"></textarea>
                        <button class="button primary" type="submit">Send</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</main>
</body>
</html>
