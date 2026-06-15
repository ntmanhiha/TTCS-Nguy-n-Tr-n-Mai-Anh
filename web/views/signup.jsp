<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Đăng ký"/>
<%@ include file="includes/header.jsp" %>

<section class="auth">
    <form class="auth-card" method="post" action="${pageContext.request.contextPath}/signup">
        <h1>Tạo tài khoản</h1>
        
        <c:if test="${not empty error}">
            <div class="alert error">${error}</div>
        </c:if>
        
        <label>Họ tên
            <input name="fullName" required>
        </label>
        <label>Email
            <input type="email" name="email">
        </label>
        <label>Tên đăng nhập
            <input name="username" minlength="3" required>
        </label>
        <label>Mật khẩu
            <input type="password" name="password" minlength="6" required>
        </label>
        
        <button class="primary wide">Đăng ký</button>
        <p>Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Đăng nhập</a></p>
    </form>
</section>

<%@ include file="includes/footer.jsp" %>