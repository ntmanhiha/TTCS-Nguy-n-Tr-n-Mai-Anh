<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Đăng nhập"/>
<%@ include file="includes/header.jsp" %>

<section class="auth">
    <form class="auth-card" method="post" action="${pageContext.request.contextPath}/login">
        <h1>Đăng nhập</h1>
        <p>Chào mừng bạn trở lại MShoes.</p>
        
        <c:if test="${not empty error}">
            <div class="alert error">${error}</div>
        </c:if>
        <c:if test="${not empty success}">
            <div class="alert success">${success}</div>
        </c:if>
        
        <label>Tên đăng nhập
            <input name="username" required>
        </label>
        <label>Mật khẩu
            <input type="password" name="password" required>
        </label>
        
        <button class="primary wide">Đăng nhập</button>
        <p>Chưa có tài khoản? <a href="${pageContext.request.contextPath}/signup">Đăng ký</a></p>
    </form>
</section>

<%@ include file="includes/footer.jsp" %>