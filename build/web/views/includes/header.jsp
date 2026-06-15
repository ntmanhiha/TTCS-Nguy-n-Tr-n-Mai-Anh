<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="isAdmin" value="${not empty sessionScope.account and sessionScope.account.admin}" />

<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle == null ? 'MShoes' : pageTitle} | MShoes</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css?v=checkout_v2">
</head>
<body>

<header class="navbar">
    <a class="brand" href="${pageContext.request.contextPath}/home">
        <span>M</span>Shoes
    </a>

    <nav class="links">
        <a href="${pageContext.request.contextPath}/home">Sản phẩm</a>

        <c:if test="${not empty sessionScope.account and not isAdmin}">
            <a href="${pageContext.request.contextPath}/orders">Đơn hàng</a>
        </c:if>

        <c:if test="${isAdmin}">
            <a href="${pageContext.request.contextPath}/admin/products">Quản trị</a>
        </c:if>
    </nav>

    <form class="search" action="${pageContext.request.contextPath}/home" method="get">
        <input name="q" value="${keyword}" placeholder="Tìm tên giày...">
        <button type="submit">Tìm</button>
    </form>

    <div class="account">
        <c:if test="${not isAdmin}">
            <a class="cart" href="${pageContext.request.contextPath}/cart">Giỏ hàng</a>
        </c:if>

        <c:choose>
            <c:when test="${empty sessionScope.account}">
                <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
            </c:when>

            <c:otherwise>
                <span>Xin chào, ${sessionScope.account.fullName}</span>
                <a href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
            </c:otherwise>
        </c:choose>
    </div>
</header>

<main>