<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="pageTitle" value="Trang chủ" />
<%@ include file="includes/header.jsp" %>

<section class="hero">
    <div>
        <p class="eyebrow">BỘ SƯU TẬP MỚI</p>
        <h1>Giày tốt hơn.<br>Chuyển động tự tin hơn.</h1>
        <p>Khám phá những đôi giày phù hợp với phong cách và nhịp sống của bạn.</p>
        <a class="primary" href="#catalog">Mua sắm ngay</a>
    </div>

    <div class="hero-card">
        <img src="${pageContext.request.contextPath}/assets/img/Adidas Falcon Red.jpg"
             alt="Featured shoe">
    </div>
</section>

<section id="catalog" class="catalog">
    <aside class="sidebar">
        <h3>Danh mục</h3>

        <a class="${empty selectedCategory ? 'active' : ''}"
           href="${pageContext.request.contextPath}/home">
            Tất cả
        </a>

        <c:forEach var="cat" items="${categories}">
            <a class="${selectedCategory == cat.id ? 'active' : ''}"
               href="${pageContext.request.contextPath}/home?category=${cat.id}">
                ${cat.name}
            </a>
        </c:forEach>
    </aside>

    <div class="product-area">
        <div class="section-head">
            <h2>Sản phẩm</h2>
            <span>${products.size()} kết quả</span>
        </div>

        <div class="grid">
            <c:forEach var="p" items="${products}">
                <article class="card">
                    <a href="${pageContext.request.contextPath}/product?id=${p.id}">
                        <img src="${pageContext.request.contextPath}/assets/img/${p.image}"
                             alt="${p.name}">

                        <div class="meta">
                            <small>${p.categoryName}</small>
                            <h3>${p.name}</h3>
                            <p>${p.title}</p>
                            <strong>
                                <fmt:formatNumber value="${p.price}" pattern="#,##0"/> đ
                            </strong>
                        </div>
                    </a>

                    <c:if test="${not isAdmin}">
                        <a class="secondary" href="${pageContext.request.contextPath}/product?id=${p.id}">Chọn size</a>
                    </c:if>
                </article>
            </c:forEach>
        </div>

        <c:if test="${empty products}">
            <div class="empty">Không tìm thấy sản phẩm phù hợp.</div>
        </c:if>
    </div>
</section>

<%@ include file="includes/footer.jsp" %>