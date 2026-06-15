<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="pageTitle" value="${product.name}" />
<%@ include file="includes/header.jsp" %>

<section class="detail">
    <div class="detail-image">
        <img src="${pageContext.request.contextPath}/assets/img/${product.image}"
             alt="${product.name}">
    </div>

    <div class="detail-info">
        <span class="pill">${product.categoryName}</span>

        <h1>${product.name}</h1>

        <h2>
            <fmt:formatNumber value="${product.price}" pattern="#,##0"/> đ
        </h2>

        <p class="lead">${product.title}</p>

        <h4>Mô tả</h4>
        <p>${product.description}</p>

        <h4>Kích cỡ và tồn kho</h4>
        <div class="product-stock-list">
            <c:forEach var="v" items="${productStocks}">
                <span class="product-stock-chip ${v.stock <= 0 ? 'sold-out' : ''}">
                    Size ${v.size}: còn ${v.stock}
                </span>
            </c:forEach>
        </div>

        <c:if test="${not isAdmin}">
            <c:choose>
                <c:when test="${empty productStocks}">
                    <div class="alert error">Sản phẩm chưa có size/tồn kho để bán.</div>
                </c:when>
                <c:otherwise>
                    <form class="buy-form" method="post" action="${pageContext.request.contextPath}/cart">
                        <input type="hidden" name="action" value="add">
                        <input type="hidden" name="id" value="${product.id}">

                        <label>Chọn size
                            <select name="productStockId" required>
                                <c:forEach var="v" items="${productStocks}">
                                    <option value="${v.id}" ${v.stock <= 0 ? 'disabled' : ''}>
                                        Size ${v.size} - còn ${v.stock} đôi
                                    </option>
                                </c:forEach>
                            </select>
                        </label>

                        <button class="primary wide" type="submit">
                            Thêm vào giỏ hàng
                        </button>
                    </form>
                </c:otherwise>
            </c:choose>
        </c:if>
    </div>
</section>

<section class="more">
    <h2>Sản phẩm mới</h2>

    <div class="mini-grid">
        <c:forEach var="p" items="${latest}">
            <a class="mini" href="${pageContext.request.contextPath}/product?id=${p.id}">
                <img src="${pageContext.request.contextPath}/assets/img/${p.image}"
                     alt="${p.name}">
                <div>
                    <b>${p.name}</b>
                    <p>
                        <fmt:formatNumber value="${p.price}" pattern="#,##0"/> đ
                    </p>
                </div>
            </a>
        </c:forEach>
    </div>
</section>

<%@ include file="includes/footer.jsp" %>
